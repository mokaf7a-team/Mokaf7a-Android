package com.resala.mokaf7a;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import com.resala.mokaf7a.utils.Numbers;

import com.resala.mokaf7a.utils.Dates;
import com.resala.mokaf7a.utils.Dropdown;
import com.resala.mokaf7a.utils.Trail;

import androidx.annotation.NonNull;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import static com.resala.mokaf7a.LoginActivity.branches;
import static com.resala.mokaf7a.LoginActivity.isMrkzy;
import static com.resala.mokaf7a.fragments.ShowDataFragment.t3amolTypes;

public class ReportDetails extends AppCompatActivity {
    FirebaseDatabase database;
    EditText reportDescription_et;
    EditText reporterFirstFeedback_et;
    EditText reporterFoodNum_et;
    EditText reporterClothesNum_et;
    EditText reporterBlanketsNum_et;
    EditText reporterFeedbackDate_et;
    EditText reporterCasesNum_et;
    EditText reporterFeedbackDetails_et;
    AutoCompleteTextView reporterFeedbackType_et;
    EditText reporterPhoneTV;

    TextView reporterPlaceTV;
    TextView reporterGenderTV;
    TextView reporterSeenTV;
    TextView reporterAddressTV;
    TextView reporterNameTV;
    TextView reporterDateTV;
    TextView reporterId;
    TextView contactTrailTV;
    TextView feedbackTrailTV;
    TextView transferTrailTV;

    /* **********added version 3**********************/
    EditText reporterAreaTV;
    EditText caseName_et;
    AutoCompleteTextView reporterBranch_et;
    /* ************************************************/

    String key;
    DatabaseReference reportsRef;
    int day;
    int month;
    int year;
    DatePickerDialog picker;

    // values shown when the screen opened: a save writes only what this user changed, so it
    // can't overwrite someone else's newer edit with an old value
    final Map<String, String> opened = new HashMap<>();
    DataSnapshot live; // latest server copy, for the trail lines and "created" checks
    ValueEventListener liveListener;

    // fields of each trail group
    static final String[] CONTACT = {"first_feedback"};
    static final String[] FEEDBACK = {"feed_back_type", "feed_back", "help_date", "case_num",
            "blankets", "meals", "clothes_num", "case_name"};

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_details);
        database = FirebaseDatabase.getInstance();
        Intent intent = getIntent();
        String nameText = intent.getStringExtra("name");
        String phoneText = intent.getStringExtra("phone");
        String addressText = intent.getStringExtra("address");
        String genderText = intent.getStringExtra("gender");
        String seenText = intent.getStringExtra("seen");
        String dateText = intent.getStringExtra("date");
        String stateText = intent.getStringExtra("state");
        String notesText = intent.getStringExtra("notes");
        String idText = intent.getStringExtra("id");
        String first_feedbackText = intent.getStringExtra("first_feedback");

        String blankets = intent.getStringExtra("blankets");
        String case_num = intent.getStringExtra("case_num");
        String clothes_num = intent.getStringExtra("clothes_num");
        String meals = intent.getStringExtra("meals");
        String help_date = intent.getStringExtra("help_date");
        String feed_back_type = intent.getStringExtra("feed_back_type");
        String feed_back = intent.getStringExtra("feed_back");

        /* **********added version 3**********************/
        String branchText = intent.getStringExtra("branch");
        String areaText = intent.getStringExtra("area");
        String case_nameText = intent.getStringExtra("case_name");
        reporterAreaTV = findViewById(R.id.reporterAreaTV);
        reporterBranch_et = findViewById(R.id.reporterBranch_et);
        caseName_et = findViewById(R.id.caseName_et);
        /* ************************************************/

        reporterDateTV = findViewById(R.id.reporterDateTV);
        reporterNameTV = findViewById(R.id.reporterNameTV);
        reporterPhoneTV = findViewById(R.id.reporterPhoneTV);
        reporterAddressTV = findViewById(R.id.reporterAddressTV);
        reporterSeenTV = findViewById(R.id.reporterSeenTV);
        reporterGenderTV = findViewById(R.id.reporterGenderTV);
        reporterPlaceTV = findViewById(R.id.reporterPlaceTV);
        reportDescription_et = findViewById(R.id.reportDescription_et);
        reporterId = findViewById(R.id.reporterId);
        reporterFirstFeedback_et = findViewById(R.id.reporterFirstFeedback_et);
        contactTrailTV = findViewById(R.id.contactTrailTV);
        feedbackTrailTV = findViewById(R.id.feedbackTrailTV);
        transferTrailTV = findViewById(R.id.transferTrailTV);

        reporterFeedbackType_et = findViewById(R.id.reporterFeedbackType_et);
        reporterFeedbackDetails_et = findViewById(R.id.reporterFeedbackDetails_et);
        reporterCasesNum_et = findViewById(R.id.reporterCasesNum_et);
        reporterFeedbackDate_et = findViewById(R.id.reporterFeedbackDate_et);
        reporterBlanketsNum_et = findViewById(R.id.reporterBlanketsNum_et);
        reporterClothesNum_et = findViewById(R.id.reporterClothesNum_et);
        reporterFoodNum_et = findViewById(R.id.reporterFoodNum_et);

        reporterDateTV.setText(dateText);
        reporterNameTV.setText(nameText);
        reporterPhoneTV.setText(phoneText);
        reporterAddressTV.setText(addressText);
        reporterSeenTV.setText(seenText);
        reporterGenderTV.setText(genderText);
        reporterPlaceTV.setText(stateText);
        reportDescription_et.setText(notesText);
        key = intent.getStringExtra("key");
        reporterId.setText(idText);
        reporterFirstFeedback_et.setText(first_feedbackText);

        reporterFeedbackType_et.setText(feed_back_type);
        reporterFeedbackDetails_et.setText(feed_back);
        reporterCasesNum_et.setText(case_num);
        reporterFeedbackDate_et.setText(help_date);
        reporterBlanketsNum_et.setText(blankets);
        reporterClothesNum_et.setText(clothes_num);
        reporterFoodNum_et.setText(meals);

        /* **********added version 3**********************/
        caseName_et.setText(case_nameText);
        reporterBranch_et.setText(branchText);
        reporterAreaTV.setText(areaText);
        // fixed lists instead of free text; only central users may move a report to another branch
        Dropdown.fixedList(reporterBranch_et, reportBranches(), isMrkzy);
        Dropdown.fixedList(reporterFeedbackType_et, feedbackTypes(), true);
        /* ************************************************/

        reportsRef = database.getReference("reports");

        for (Map.Entry<String, String> field : currentValues(false).entrySet())
            opened.put(field.getKey(), field.getValue());
        // the help date as stored, so an old "16-12-2026" is saved as 2026-12-16
        opened.put("help_date", help_date == null ? "" : help_date.trim());
        listenToTrail();

        final Calendar cldr = Calendar.getInstance(Locale.US);
        day = cldr.get(Calendar.DAY_OF_MONTH);
        month = cldr.get(Calendar.MONTH);
        year = cldr.get(Calendar.YEAR);
        reporterFeedbackDate_et.setInputType(InputType.TYPE_NULL);
        reporterFeedbackDate_et.setFocusable(false); // first tap opens the picker (a focusable field needed two taps)
        reporterFeedbackDate_et.setOnClickListener(
                v -> {
                    // date picker dialog
                    // open on the field's date if it has one, else today; save as YYYY-MM-DD (BUG-22)
                    int[] current = Dates.parse(reporterFeedbackDate_et.getText().toString());
                    picker =
                            new DatePickerDialog(
                                    ReportDetails.this,
                                    (view, year, monthOfYear, dayOfMonth) -> {
                                        reporterFeedbackDate_et.setText(Dates.iso(year, monthOfYear + 1, dayOfMonth));
                                        reporterFeedbackDate_et.setError(null); // a picked date clears "مطلوب"
                                    },
                                    current != null ? current[0] : year,
                                    current != null ? current[1] - 1 : month,
                                    current != null ? current[2] : day);
                    // help date can't be in the future (BUG-25)
                    picker.getDatePicker().setMaxDate(System.currentTimeMillis());
                    picker.show();
                });
    }

    public void editReport(View view) {
        if (key == null) {
            Toast.makeText(this, "البلاغ ده ملوش مفتاح، مش هينفع يتعدل", Toast.LENGTH_LONG).show();
            return;
        }
        if (live == null) {
            Toast.makeText(this, "لسه بنحمل البلاغ، حاول تاني", Toast.LENGTH_SHORT).show();
            return;
        }
        Map<String, String> now = currentValues(true);
        if (now == null) return; // a count field shows its error

        // only the fields this user changed
        Map<String, Object> changes = new HashMap<>();
        for (Map.Entry<String, String> field : now.entrySet())
            if (!Objects.equals(field.getValue(), opened.get(field.getKey())))
                changes.put(field.getKey(), field.getValue());
        if (changes.isEmpty()) {
            Toast.makeText(this, "مفيش تعديل", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // who and when, per group: created = first write, updated = last write.
        // Rewriting an old help date as YYYY-MM-DD alone isn't anyone's feedback.
        Map<String, Object> edited = new HashMap<>(changes);
        if (Objects.equals(edited.get("help_date"), Dates.toIso(opened.get("help_date"))))
            edited.remove("help_date");
        if (anyChanged(edited, CONTACT)) Trail.stampGroup(changes, live, "contact");
        if (anyChanged(edited, FEEDBACK)) Trail.stampGroup(changes, live, "feedback");
        if (changes.containsKey("branch")) { // moved to another branch: keep only the last move
            Object from = live.child("branch").getValue();
            changes.put(Trail.PREFIX + "transferred_from", from == null ? "" : from.toString());
            Trail.stamp(changes, "transferred");
        }

        // one write for all fields; confirm only when the server accepted it
        view.setEnabled(false);
        reportsRef.child(key).updateChildren(changes, (error, ref) -> {
            if (error == null) {
                Toast.makeText(this, "تم تعديل البلاغ", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                view.setEnabled(true);
                Toast.makeText(this, "لم يتم حفظ التعديل: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Editable values as they would be saved. With validate, null if a count is invalid (its error
     * is shown); without, counts are only normalized (used for the values shown on opening).
     */
    private Map<String, String> currentValues(boolean validate) {
        // counts stay text (the web expects text) but only digits, with Arabic digits converted
        String caseNum = count(reporterCasesNum_et, validate);
        String blankets = count(reporterBlanketsNum_et, validate);
        String meals = count(reporterFoodNum_et, validate);
        String clothes = count(reporterClothesNum_et, validate);
        if (caseNum == null || blankets == null || meals == null || clothes == null) return null;

        Map<String, String> values = new HashMap<>();
        values.put("first_feedback", text(reporterFirstFeedback_et));
        values.put("feed_back", text(reporterFeedbackDetails_et));
        values.put("help_date", Dates.toIso(reporterFeedbackDate_et.getText().toString()));
        values.put("feed_back_type", text(reporterFeedbackType_et));
        values.put("case_num", caseNum);
        values.put("blankets", blankets);
        values.put("meals", meals);
        values.put("clothes_num", clothes);
        values.put("notes", text(reportDescription_et));
        values.put("case_name", text(caseName_et));
        if (isMrkzy) {
            values.put("branch", text(reporterBranch_et));
            values.put("area", text(reporterAreaTV));
        }
        return values;
    }

    private static String count(EditText field, boolean validate) {
        return validate ? Numbers.readOptionalCount(field)
                : Numbers.normalizeDigits(field.getText().toString()).trim();
    }

    private static String text(TextView field) {
        return field.getText().toString().trim();
    }

    private static boolean anyChanged(Map<String, Object> changes, String[] group) {
        for (String field : group) if (changes.containsKey(field)) return true;
        return false;
    }

    /** Branches a report can belong to: all except مركزي. */
    static String[] reportBranches() {
        String[] list = new String[branches.length - 1];
        int n = 0;
        for (String branch : branches) if (!branch.equals(branches[9])) list[n++] = branch;
        return list;
    }

    /** The app's feedback types, without the filter-only "الكل" and "تعامل اخر". */
    static String[] feedbackTypes() {
        String[] list = new String[t3amolTypes.length - 2];
        System.arraycopy(t3amolTypes, 1, list, 0, list.length);
        return list;
    }

    /** Read-only lines showing who did what and when, kept live from the server. */
    private void listenToTrail() {
        if (key == null) return;
        liveListener = reportsRef.child(key).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                live = snapshot;
                show(contactTrailTV, group(snapshot, "contact"));
                show(feedbackTrailTV, group(snapshot, "feedback"));
                String moved = Trail.line(snapshot, "transferred");
                Object from = snapshot.child(Trail.PREFIX + "transferred_from").getValue();
                show(transferTrailTV, moved == null ? null
                        : "اتحول من " + (from == null ? "" : from) + " بواسطة " + moved);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    private static String group(DataSnapshot data, String group) {
        String created = Trail.line(data, group + "_created");
        String updated = Trail.line(data, group + "_updated");
        if (created == null && updated == null) return null;
        StringBuilder text = new StringBuilder();
        if (created != null) text.append("سجّله: ").append(created);
        if (updated != null && !updated.equals(created))
            text.append(text.length() > 0 ? "\n" : "").append("آخر تعديل: ").append(updated);
        return text.toString();
    }

    private static void show(TextView line, String text) {
        line.setText(text);
        line.setVisibility(text == null ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (liveListener != null) reportsRef.child(key).removeEventListener(liveListener);
    }

    public void close(View view) {
        finish();
    }
}