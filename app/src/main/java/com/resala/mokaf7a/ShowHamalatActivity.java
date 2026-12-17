package com.resala.mokaf7a;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.resala.mokaf7a.adapters.HamalatAdapter;
import com.resala.mokaf7a.utils.SuperDelete;
import com.resala.mokaf7a.classes.Hamla;
import com.resala.mokaf7a.utils.Numbers;

import java.util.ArrayList;

import static com.resala.mokaf7a.LoginActivity.branches;
import static com.resala.mokaf7a.LoginActivity.isMrkzy;
import static com.resala.mokaf7a.LoginActivity.userBranch;

public class ShowHamalatActivity extends AppCompatActivity {
    FirebaseDatabase database;
    DatabaseReference hamalatRef;
    ValueEventListener hamalatListener;

    HamalatAdapter adapter;
    ArrayList<Hamla> hamalatItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_show_hamalat);
        database = FirebaseDatabase.getInstance();
        hamalatRef = database.getReference("hamalat");

        RecyclerView recyclerView = findViewById(R.id.hamalatRecyclerView);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
        adapter = new HamalatAdapter(hamalatItems, getApplicationContext());
        recyclerView.setAdapter(adapter);
        SuperDelete.whenSuper(adapter::notifyDataSetChanged); // shows the delete buttons

        hamalatListener = hamalatRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                hamalatItems.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Hamla hamla = snapshot.getValue(Hamla.class);
                    if (hamla != null && hamla.branch != null) {
                        if (hamla.branch.equals(branches[9]) || isMrkzy || hamla.branch.equals(userBranch)) {
                            hamla.setKey(snapshot.getKey());
                            // totals from the cases inside this same snapshot (BUG-07): no extra
                            // async read, so no late or duplicate rows
                            int allMeals = 0;
                            int allClothes = 0;
                            int allBlankets = 0;
                            int allCases = 0;
                            for (DataSnapshot caseSnap : snapshot.child("cases").getChildren()) {
                                allBlankets += Numbers.toInt(caseSnap.child("blankets").getValue());
                                allClothes += Numbers.toInt(caseSnap.child("clothes").getValue());
                                allMeals += Numbers.toInt(caseSnap.child("meals").getValue());
                                allCases++;
                            }
                            hamla.setAllBlankets(allBlankets);
                            hamla.setAllCases(allCases);
                            hamla.setAllClothes(allClothes);
                            hamla.setAllMeals(allMeals);
                            hamalatItems.add(hamla);
                        }
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (hamalatRef != null && hamalatListener != null) {
            hamalatRef.removeEventListener(hamalatListener);
        }
    }
}