package com.resala.mokaf7a;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import com.resala.mokaf7a.utils.Numbers;

import com.resala.mokaf7a.utils.Dates;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class EditHamlaActivity extends AppCompatActivity {

    private static final String TAG = "hamalat";
    EditText hamlaDate_et;
    EditText hamlaRoad_et;
    EditText girlsCount_et;
    EditText boysCount_et;

    FirebaseDatabase database;
    DatePickerDialog picker;
    int day;
    int month;
    int year;
    DatabaseReference hamalatRef;

    String branch;
    String key;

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

        hamlaDate_et.setText(date);
        hamlaRoad_et.setText(road);
        girlsCount_et.setText(girls_count);
        boysCount_et.setText(boys_count);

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
        return valid;
    }

    public void close(View view) {
        finish();
    }

    public void AddHamla(View view) {
        if (!validateForm()) return;
        hamalatRef = database.getReference("hamalat").child(key);

        // one write for all fields; continue only when the server accepted it
        Map<String, Object> changes = new HashMap<>();
        if (branch != null) changes.put("branch", branch); // a null value would delete the field
        changes.put("boys_count", Numbers.readInRange(boysCount_et, 0, 300));
        changes.put("girls_count", Numbers.readInRange(girlsCount_et, 0, 300));
        changes.put("road", hamlaRoad_et.getText().toString().trim());
        changes.put("date", Dates.toIso(hamlaDate_et.getText().toString())); // old formats become YYYY-MM-DD
        view.setEnabled(false);
        hamalatRef.updateChildren(changes, (error, ref) -> {
            if (error == null) {
                Toast.makeText(this, "تم تعديل الحملة بنجاح", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(getApplicationContext(), AddCasesActivity.class);
                intent.putExtra("key", key);
                startActivity(intent);
                finish();
            } else {
                view.setEnabled(true);
                Toast.makeText(this, "لم يتم حفظ التعديل: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}