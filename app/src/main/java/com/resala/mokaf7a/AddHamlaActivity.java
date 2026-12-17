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
import com.resala.mokaf7a.utils.Trail;

import java.util.HashMap;
import java.util.Map;

import java.util.Calendar;
import java.util.Locale;

import static com.resala.mokaf7a.LoginActivity.userBranch;

public class AddHamlaActivity extends AppCompatActivity {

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_hamla);
        database = FirebaseDatabase.getInstance();

        hamlaDate_et = findViewById(R.id.hamlaDate_et);
        hamlaRoad_et = findViewById(R.id.hamlaRoad_et);
        girlsCount_et = findViewById(R.id.girlsCount_et);
        boysCount_et = findViewById(R.id.boysCount_et);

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
                                    AddHamlaActivity.this,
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
        if (userBranch == null) {
            Toast.makeText(this, "لسه بنحمل بيانات الفرع، حاول تاني", Toast.LENGTH_SHORT).show();
            return;
        }
        hamalatRef = database.getReference("hamalat").push();
        view.setEnabled(false);
        // same fields as before (Hamla) plus who added it and when
        Map<String, Object> hamla = new HashMap<>();
        hamla.put("branch", userBranch);
        hamla.put("boys_count", Numbers.readInRange(boysCount_et, 0, 300));
        hamla.put("girls_count", Numbers.readInRange(girlsCount_et, 0, 300));
        hamla.put("road", hamlaRoad_et.getText().toString().trim());
        hamla.put("date", hamlaDate_et.getText().toString().trim());
        hamla.put("allCases", 0);
        hamla.put("allMeals", 0);
        hamla.put("allBlankets", 0);
        hamla.put("allClothes", 0);
        Trail.stamp(hamla, "created");
        hamalatRef.setValue(hamla, (error, ref) -> {
            if (error == null) {
                Toast.makeText(this, "تم تسجيل الحملة بنجاح", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(getApplicationContext(), AddCasesActivity.class);
                intent.putExtra("key", ref.getKey());
                startActivity(intent);
                finish();
            } else {
                view.setEnabled(true);
                Toast.makeText(this, "لم يتم تسجيل الحملة: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}