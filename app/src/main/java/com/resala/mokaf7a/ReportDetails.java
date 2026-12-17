package com.resala.mokaf7a;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.TextView;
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

import static com.resala.mokaf7a.LoginActivity.branches;
import static com.resala.mokaf7a.LoginActivity.isMrkzy;
import static com.resala.mokaf7a.fragments.ShowDataFragment.t3amolTypes;

public class ReportDetails extends AppCompatActivity {
    FirebaseDatabase database;
    EditText reportDescription_et;
    EditText reporterFirstFeedback_et;
    EditText reporterSecondFeedbackTV;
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
        String second_feedbackText = intent.getStringExtra("second_feedback");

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
        reporterSecondFeedbackTV = findViewById(R.id.reporterSecondFeedbackTV);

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
        // short reference = end of the report key, same as shown to the reporter after sending
        if (key != null && key.length() >= 6)
            reporterId.setText(idText + "  (" + key.substring(key.length() - 6) + ")");
        else
            reporterId.setText(idText);
        reporterFirstFeedback_et.setText(first_feedbackText);
        reporterSecondFeedbackTV.setText(second_feedbackText);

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
        ArrayAdapter<String> adapter = new ArrayAdapter<>
                (this, android.R.layout.simple_list_item_1, branches);
        reporterBranch_et.setAdapter(adapter);
        ArrayAdapter<String> adapter2 = new ArrayAdapter<>
                (this, android.R.layout.simple_list_item_1, t3amolTypes);
        reporterFeedbackType_et.setAdapter(adapter2);
        /* ************************************************/

        reportsRef = database.getReference("reports");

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
        // counts stay text (the web expects text) but only digits, with Arabic digits converted
        String caseNum = Numbers.readOptionalCount(reporterCasesNum_et);
        String blankets = Numbers.readOptionalCount(reporterBlanketsNum_et);
        String meals = Numbers.readOptionalCount(reporterFoodNum_et);
        String clothes = Numbers.readOptionalCount(reporterClothesNum_et);
        if (caseNum == null || blankets == null || meals == null || clothes == null) return;

        Map<String, Object> changes = new HashMap<>();
        changes.put("first_feedback", reporterFirstFeedback_et.getText().toString().trim());
        changes.put("second_feedback", reporterSecondFeedbackTV.getText().toString().trim());
        changes.put("feed_back", reporterFeedbackDetails_et.getText().toString().trim());
        changes.put("help_date", Dates.toIso(reporterFeedbackDate_et.getText().toString()));
        changes.put("feed_back_type", reporterFeedbackType_et.getText().toString().trim());
        changes.put("case_num", caseNum);
        changes.put("blankets", blankets);
        changes.put("meals", meals);
        changes.put("clothes_num", clothes);
        changes.put("notes", reportDescription_et.getText().toString().trim());

        /* **********added version 3**********************/
        changes.put("case_name", caseName_et.getText().toString().trim());
        if (isMrkzy) {
            changes.put("branch", reporterBranch_et.getText().toString().trim());
            changes.put("area", reporterAreaTV.getText().toString().trim());
        }
        /* ************************************************/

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

    public void close(View view) {
        finish();
    }
}