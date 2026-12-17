package com.resala.mokaf7a;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.resala.mokaf7a.adapters.CasesAdapter;
import com.resala.mokaf7a.classes.Case;
import com.resala.mokaf7a.utils.Numbers;
import com.resala.mokaf7a.utils.HamlaTotals;
import com.resala.mokaf7a.utils.Trail;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class AddCasesActivity extends AppCompatActivity {
    String key;
    FirebaseDatabase database;
    DatabaseReference hamalatRef;
    ValueEventListener hamalatListener;

    EditText place_et;
    EditText blanketsCount_et;
    EditText clothesCount_et;
    EditText mealsCount_et;
    EditText caseName_et;

    CasesAdapter adapter;
    ArrayList<Case> casesItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_cases);
        database = FirebaseDatabase.getInstance();
        Intent intent = getIntent();
        key = intent.getStringExtra("key");
        Log.d("onCreate:", "hamla key =" + key);
        hamalatRef = database.getReference("hamalat").child(key).child("cases");
        // repair stored totals of older campaigns (they stayed 0 before 2.1)
        HamlaTotals.recompute(hamalatRef.getParent());

        place_et = findViewById(R.id.place_et);
        blanketsCount_et = findViewById(R.id.blanketsCount_et);
        clothesCount_et = findViewById(R.id.clothesCount_et);
        mealsCount_et = findViewById(R.id.mealsCount_et);
        caseName_et = findViewById(R.id.caseName_et);

        RecyclerView recyclerView = findViewById(R.id.casesRecyclerView);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
        adapter = new CasesAdapter(casesItems, getApplicationContext(), key);
        recyclerView.setAdapter(adapter);

        hamalatListener = hamalatRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                casesItems.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Case aCase = snapshot.getValue(Case.class);
                    aCase.setKey(snapshot.getKey());
                    casesItems.add(aCase);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

    }

    private boolean validateForm() {
        boolean valid = true;

        String place = place_et.getText().toString();
        if (TextUtils.isEmpty(place)) {
            place_et.setError("مطلوب");
            valid = false;
        } else {
            place_et.setError(null);
        }
        // whole numbers only, Arabic digits accepted (BUG-18/19); per-case limits from QA report
        if (Numbers.readInRange(mealsCount_et, 0, 99) == null) valid = false;
        if (Numbers.readInRange(blanketsCount_et, 0, 99) == null) valid = false;
        if (Numbers.readInRange(clothesCount_et, 0, 99) == null) valid = false;
        return valid;

    }

    public void AddCase(View view) {
        if (!validateForm()) return;

        DatabaseReference casesRef = hamalatRef.push();
        String caseLabel = place_et.getText().toString().trim();
        // fields clear right away (cases are entered quickly on the street, often with weak
        // signal; the case shows in the list from the local copy). Only a rejection is reported.
        // same fields as before (Case) plus who added it and when
        Map<String, Object> newCase = new HashMap<>();
        newCase.put("location", caseLabel);
        newCase.put("name", caseName_et.getText().toString().trim());
        newCase.put("meals", Numbers.readInRange(mealsCount_et, 0, 99));
        newCase.put("blankets", Numbers.readInRange(blanketsCount_et, 0, 99));
        newCase.put("clothes", Numbers.readInRange(clothesCount_et, 0, 99));
        Trail.stamp(newCase, "created");
        casesRef.setValue(newCase, (error, ref) -> {
            if (error != null) {
                Toast.makeText(getApplicationContext(),
                        "لم يتم حفظ الحالة (" + caseLabel + "): " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
            } else {
                HamlaTotals.recompute(ref.getParent().getParent()); // BUG-21
            }
        });

        blanketsCount_et.setText("");
        clothesCount_et.setText("");
        mealsCount_et.setText("");
        caseName_et.setText("");
        place_et.setText("");
    }

    public void close(View view) {
        finish();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (hamalatRef != null && hamalatListener != null) {
            hamalatRef.removeEventListener(hamalatListener);
        }
    }
}