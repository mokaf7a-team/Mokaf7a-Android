package com.resala.mokaf7a.utils;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;

/**
 * Keeps a campaign's stored totals (allCases, allMeals, allBlankets, allClothes) equal to its
 * cases (BUG-21). Runs as a transaction on the server's copy, so two phones adding cases at the
 * same time can't leave wrong totals (BUG-07). Writes nothing when the totals are already right.
 */
public final class HamlaTotals {

    private static final String TAG = "HamlaTotals";

    private HamlaTotals() {
    }

    public static void recompute(DatabaseReference hamlaRef) {
        hamlaRef.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData data) {
                // First run may see no local copy yet: returning it as is makes Firebase retry
                // with the server's data (and changes nothing if the campaign doesn't exist).
                if (data.getValue() == null) return Transaction.success(data);

                int cases = 0, meals = 0, blankets = 0, clothes = 0;
                for (MutableData c : data.child("cases").getChildren()) {
                    cases++;
                    meals += Numbers.toInt(c.child("meals").getValue());
                    blankets += Numbers.toInt(c.child("blankets").getValue());
                    clothes += Numbers.toInt(c.child("clothes").getValue());
                }
                if (same(data, "allCases", cases) && same(data, "allMeals", meals)
                        && same(data, "allBlankets", blankets) && same(data, "allClothes", clothes)) {
                    return Transaction.abort(); // already right: no write
                }
                data.child("allCases").setValue(cases);
                data.child("allMeals").setValue(meals);
                data.child("allBlankets").setValue(blankets);
                data.child("allClothes").setValue(clothes);
                return Transaction.success(data);
            }

            @Override
            public void onComplete(@Nullable DatabaseError error, boolean committed,
                                   @Nullable DataSnapshot snapshot) {
                if (error != null) Log.w(TAG, "totals not updated: " + error.getMessage());
            }
        });
    }

    private static boolean same(MutableData data, String field, int value) {
        Object stored = data.child(field).getValue();
        return stored instanceof Number && ((Number) stored).intValue() == value;
    }
}
