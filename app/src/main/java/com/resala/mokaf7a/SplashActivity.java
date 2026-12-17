package com.resala.mokaf7a;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.resala.mokaf7a.classes.Rules;

import static android.content.ContentValues.TAG;

public class SplashActivity extends AppCompatActivity {
    DatabaseReference rulesRef;
    public static Rules myRules;
    FirebaseDatabase database;

    private boolean moved;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        database = FirebaseDatabase.getInstance();
        rulesRef = database.getReference("Rules");
        rulesRef.addListenerForSingleValueEvent(
                new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        myRules = dataSnapshot.getValue(Rules.class);
                        new Handler(Looper.getMainLooper()).postDelayed(() -> goOn(), 500);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.w(TAG, "Failed to read value.", error.toException());
                        goOn(); // used to hang here forever
                    }
                });
        // no internet and nothing cached: don't wait forever (the update check is skipped)
        new Handler(Looper.getMainLooper()).postDelayed(() -> goOn(), 8000);
    }

    private void goOn() {
        if (moved || isFinishing()) return;
        moved = true;
        startActivity(new Intent(getApplicationContext(), StarterActivity.class));
        finish();
    }
}
