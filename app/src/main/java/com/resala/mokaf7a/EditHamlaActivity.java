package com.resala.mokaf7a;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.resala.mokaf7a.utils.Dates;
import com.resala.mokaf7a.utils.Numbers;
import com.resala.mokaf7a.utils.SuperDelete;
import com.resala.mokaf7a.utils.Trail;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class EditHamlaActivity extends AppCompatActivity {

    private static final String TAG = "hamalat";

    // bus times, in order: field, trail event, label (for errors)
    static final String[] TIME_FIELDS = {"bus_arrived_at", "started_at", "finished_at"};
    static final String[] TIME_EVENTS = {"bus_arrived", "started", "finished"};
    static final String[] TIME_LABELS = {"وصول الباص", "تحرك الباص", "انتهاء الحملة"};

    EditText hamlaDate_et;
    EditText hamlaRoad_et;
    EditText girlsCount_et;
    EditText boysCount_et;
    TextView hamlaTrailTV;
    final TextView[] timeTV = new TextView[3];
    final TextView[] timeTrailTV = new TextView[3];

    FirebaseDatabase database;
    DatePickerDialog picker;
    int day;
    int month;
    int year;
    DatabaseReference hamalatRef;

    String branch;
    String key;

    // values shown when the screen opened: a save writes only what this user changed
    final Map<String, Object> opened = new HashMap<>();
    // bus times picked here and not saved yet; each time is saved alone, so three people can
    // enter the three times at different moments without clearing each other's
    final Long[] pickedTime = new Long[3];
    DataSnapshot live;
    ValueEventListener liveListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_hamla);
        database = FirebaseDatabase.getInstance();
        Intent intent = getIntent();

        String boys_count = intent.getStringExtra("boys_count");
        branch = intent.getStringExtra("branch");
        String girls_count = intent.getStringExtra("girls_count");
        String road = intent.getStringExtra("road");
        String date = intent.getStringExtra("date");
        key = intent.getStringExtra("key");

        hamlaDate_et = findViewById(R.id.hamlaDate_et);
        hamlaRoad_et = findViewById(R.id.hamlaRoad_et);
        girlsCount_et = findViewById(R.id.girlsCount_et);
        boysCount_et = findViewById(R.id.boysCount_et);
        hamlaTrailTV = findViewById(R.id.hamlaTrailTV);
        timeTV[0] = findViewById(R.id.busArrived_tv);
        timeTV[1] = findViewById(R.id.started_tv);
        timeTV[2] = findViewById(R.id.finished_tv);
        timeTrailTV[0] = findViewById(R.id.busArrived_trail);
        timeTrailTV[1] = findViewById(R.id.started_trail);
        timeTrailTV[2] = findViewById(R.id.finished_trail);
        findViewById(R.id.busSection).setVisibility(View.VISIBLE);

        hamlaDate_et.setText(date);
        hamlaRoad_et.setText(road);
        girlsCount_et.setText(girls_count);
        boysCount_et.setText(boys_count);
        opened.putAll(currentValues(false));
        // the date as stored, so an old "9-12-2026" counts as changed and is saved as 2026-12-09
        opened.put("date", date == null ? "" : date.trim());

        final Calendar cldr = Calendar.getInstance(Locale.US);
        day = cldr.get(Calendar.DAY_OF_MONTH);
        month = cldr.get(Calendar.MONTH);
        year = cldr.get(Calendar.YEAR);
        hamlaDate_et.setInputType(InputType.TYPE_NULL);
        hamlaDate_et.setFocusable(false); // first tap opens the picker (a focusable field needed two taps)
        hamlaDate_et.setOnClickListener(
                v -> {
                    // date picker dialog
                    // open on the field's date if it has one, else today; save as YYYY-MM-DD (BUG-22)
                    int[] current = Dates.parse(hamlaDate_et.getText().toString());
                    picker =
                            new DatePickerDialog(
                                    EditHamlaActivity.this,
                                    (view, year, monthOfYear, dayOfMonth) -> {
                                        hamlaDate_et.setText(Dates.iso(year, monthOfYear + 1, dayOfMonth));
                                        hamlaDate_et.setError(null); // a picked date clears "مطلوب"
                                    },
                                    current != null ? current[0] : year,
                                    current != null ? current[1] - 1 : month,
                                    current != null ? current[2] : day);
                    // a campaign can't be dated in the future (BUG-25)
                    picker.getDatePicker().setMaxDate(System.currentTimeMillis());
                    picker.show();
                });

        for (int i = 0; i < 3; i++) {
            final int index = i;
            timeTV[i].setOnClickListener(v -> pickTime(index));
        }
        listenToCampaign();
        showDeleteIfSuper();
    }

    /** "مسح الحملة بالكامل": super users only, same popup as the campaign list. */
    private void showDeleteIfSuper() {
        if (key == null) return;
        Button deleteBtn = findViewById(R.id.deleteHamlaBtn);
        deleteBtn.setOnClickListener(v -> SuperDelete.hamla(this, database.getReference("hamalat").child(key),
                hamlaRoad_et.getText().toString(), hamlaDate_et.getText().toString(), this::finish));
        SuperDelete.whenSuper(() -> deleteBtn.setVisibility(View.VISIBLE));
    }

    /** Date then time, starting from the saved time or now; never in the future. */
    private void pickTime(int index) {
        Long shown = timeMillis(index);
        Calendar start = Calendar.getInstance();
        if (shown != null) start.setTimeInMillis(shown);
        DatePickerDialog datePicker = new DatePickerDialog(this, (dateView, y, m, d) ->
                new TimePickerDialog(this, (timeView, hour, minute) -> {
                    Calendar picked = Calendar.getInstance();
                    picked.set(y, m, d, hour, minute, 0);
                    picked.set(Calendar.MILLISECOND, 0);
                    if (picked.getTimeInMillis() > System.currentTimeMillis()) {
                        Toast.makeText(this, "مينفعش توقيت في المستقبل", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    pickedTime[index] = picked.getTimeInMillis();
                    showTimes();
                }, start.get(Calendar.HOUR_OF_DAY), start.get(Calendar.MINUTE),
                        DateFormat.is24HourFormat(this)).show(),
                start.get(Calendar.YEAR), start.get(Calendar.MONTH), start.get(Calendar.DAY_OF_MONTH));
        datePicker.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePicker.show();
    }

    /** The time to show/check: picked here, else saved on the server, else none. */
    private Long timeMillis(int index) {
        if (pickedTime[index] != null) return pickedTime[index];
        if (live == null) return null;
        Object saved = live.child(TIME_FIELDS[index]).getValue();
        return saved instanceof Number ? ((Number) saved).longValue() : null;
    }

    private void showTimes() {
        for (int i = 0; i < 3; i++) {
            Long time = timeMillis(i);
            timeTV[i].setText(time == null ? "اختر التوقيت" : Trail.format(time));
        }
    }

    /** Keeps the bus times and the who/when lines up to date with the server. */
    private void listenToCampaign() {
        if (key == null) return;
        hamalatRef = database.getReference("hamalat").child(key);
        liveListener = hamalatRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) return; // just deleted (or by someone else)
                live = snapshot;
                showTimes();
                String created = Trail.line(snapshot, "created");
                String updated = Trail.line(snapshot, "updated");
                StringBuilder text = new StringBuilder();
                if (created != null) text.append("اتضافت بواسطة: ").append(created);
                if (updated != null)
                    text.append(text.length() > 0 ? "\n" : "").append("آخر تعديل: ").append(updated);
                show(hamlaTrailTV, text.length() == 0 ? null : text.toString());
                for (int i = 0; i < 3; i++) {
                    String entered = Trail.line(snapshot, TIME_EVENTS[i]);
                    show(timeTrailTV[i], entered == null ? null : "سجّله: " + entered);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    private static void show(TextView line, String text) {
        line.setText(text);
        line.setVisibility(text == null ? View.GONE : View.VISIBLE);
    }

    /** Campaign fields as they would be saved; null if invalid (errors shown) when validating. */
    private Map<String, Object> currentValues(boolean validate) {
        Map<String, Object> values = new HashMap<>();
        if (validate) {
            Integer boys = Numbers.readInRange(boysCount_et, 0, 300);
            Integer girls = Numbers.readInRange(girlsCount_et, 0, 300);
            if (boys == null || girls == null) return null;
            values.put("boys_count", boys);
            values.put("girls_count", girls);
        } else {
            values.put("boys_count", Numbers.toInt(boysCount_et.getText().toString()));
            values.put("girls_count", Numbers.toInt(girlsCount_et.getText().toString()));
        }
        values.put("road", hamlaRoad_et.getText().toString().trim());
        values.put("date", Dates.toIso(hamlaDate_et.getText().toString())); // old formats become YYYY-MM-DD
        return values;
    }

    private boolean validateForm() {
        boolean valid = true;

        // whole numbers 0-300 only, Arabic digits accepted (BUG-18/19)
        if (Numbers.readInRange(boysCount_et, 0, 300) == null) valid = false;
        if (Numbers.readInRange(girlsCount_et, 0, 300) == null) valid = false;

        String road = hamlaRoad_et.getText().toString();
        if (TextUtils.isEmpty(road)) {
            hamlaRoad_et.setError("مطلوب");
            valid = false;
        } else {
            hamlaRoad_et.setError(null);
        }

        String date = hamlaDate_et.getText().toString();
        if (TextUtils.isEmpty(date)) {
            hamlaDate_et.setError("مطلوب");
            valid = false;
        } else {
            hamlaDate_et.setError(null);
        }

        // bus times in order: arrived ≤ moved ≤ finished (whoever entered each one)
        for (int a = 0; a < 3; a++)
            for (int b = a + 1; b < 3; b++) {
                Long first = timeMillis(a), later = timeMillis(b);
                if (first != null && later != null && later < first) {
                    Toast.makeText(this, TIME_LABELS[b] + " لازم يكون بعد " + TIME_LABELS[a],
                            Toast.LENGTH_LONG).show();
                    return false;
                }
            }
        return valid;
    }

    public void close(View view) {
        finish();
    }

    public void AddHamla(View view) {
        if (!validateForm()) return;
        if (key == null) return;
        if (live == null) {
            Toast.makeText(this, "لسه بنحمل الحملة، حاول تاني", Toast.LENGTH_SHORT).show();
            return;
        }
        Map<String, Object> now = currentValues(true);
        if (now == null) return;

        // only what this user changed
        Map<String, Object> changes = new HashMap<>();
        for (Map.Entry<String, Object> field : now.entrySet())
            if (!Objects.equals(field.getValue(), opened.get(field.getKey())))
                changes.put(field.getKey(), field.getValue());
        // rewriting an old date as YYYY-MM-DD alone isn't anyone's edit
        boolean formatOnly = changes.size() == 1
                && Objects.equals(changes.get("date"), Dates.toIso((String) opened.get("date")));
        if (!changes.isEmpty() && !formatOnly) Trail.stamp(changes, "updated");
        for (int i = 0; i < 3; i++) {
            if (pickedTime[i] == null) continue;
            Object saved = live.child(TIME_FIELDS[i]).getValue();
            if (saved instanceof Number && ((Number) saved).longValue() == pickedTime[i]) continue;
            changes.put(TIME_FIELDS[i], pickedTime[i]);
            Trail.stamp(changes, TIME_EVENTS[i]); // who entered this time, and when
        }
        if (changes.isEmpty()) {
            goToCases();
            return;
        }

        // one write for all changes; continue only when the server accepted it
        view.setEnabled(false);
        hamalatRef.updateChildren(changes, (error, ref) -> {
            if (error == null) {
                Toast.makeText(this, "تم تعديل الحملة بنجاح", Toast.LENGTH_SHORT).show();
                goToCases();
            } else {
                view.setEnabled(true);
                Toast.makeText(this, "لم يتم حفظ التعديل: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void goToCases() {
        Intent intent = new Intent(getApplicationContext(), AddCasesActivity.class);
        intent.putExtra("key", key);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (liveListener != null) hamalatRef.removeEventListener(liveListener);
    }
}
