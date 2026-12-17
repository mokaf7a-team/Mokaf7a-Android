package com.resala.mokaf7a.utils;

import android.content.Context;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

/**
 * Deleting a whole record (a campaign; later a report): only super users see the button, and
 * every delete asks first with the same popup. isSuper is set by hand in the Firebase console
 * (users/{uid}/isSuper = true); the app never writes it.
 */
public final class SuperDelete {

    /** null until read; read once per login. */
    private static Boolean isSuper;

    private SuperDelete() {
    }

    /** True only once we know this user is super. */
    public static boolean isSuper() {
        return Boolean.TRUE.equals(isSuper);
    }

    /** Runs {@code onSuper} if this user is super (right away if already known, else after reading it). */
    public static void whenSuper(Runnable onSuper) {
        if (isSuper != null) {
            if (isSuper) onSuper.run();
            return;
        }
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        FirebaseDatabase.getInstance().getReference("users").child(user.getUid()).child("isSuper")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        isSuper = Boolean.TRUE.equals(snapshot.getValue());
                        if (isSuper) onSuper.run();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                });
    }

    /** Forget it on logout, so the next user is checked again. */
    public static void clear() {
        isSuper = null;
    }

    /** The campaign popup; used by the campaign list and the edit screen. */
    public static void hamla(Context context, DatabaseReference hamlaRef, String road, String date,
                             Runnable onDeleted) {
        confirm(context, "مسح الحملة بالكامل؟", label(road, date),
                "الحملة وكل حالاتها هتتمسح نهائياً، ومينفعش ترجع بعد المسح.", hamlaRef, onDeleted);
    }

    /**
     * Asks, then deletes {@code ref}. {@code context} must be an Activity (view.getContext() in
     * adapters). {@code onDeleted} runs only when the server accepted the delete.
     */
    public static void confirm(Context context, String title, String item, String effect,
                               DatabaseReference ref, Runnable onDeleted) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(item + "\n\n" + effect)
                .setPositiveButton("مسح نهائي", (d, w) -> ref.setValue(null, (error, done) -> {
                    if (error == null) {
                        Toast.makeText(context, "تم المسح", Toast.LENGTH_SHORT).show();
                        if (onDeleted != null) onDeleted.run();
                    } else if (error.getCode() == DatabaseError.PERMISSION_DENIED) {
                        Toast.makeText(context, "غير مسموح لك بالحذف، تواصل مع المسؤول (الادمن) للحذف",
                                Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(context, "لم يتم الحذف: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                }))
                .setNegativeButton("الغاء", null)
                .show();
    }

    /** "road · date"; each part kept in its own direction so 2026-12-17 isn't flipped. */
    private static String label(String... parts) {
        StringBuilder text = new StringBuilder();
        for (String part : parts) {
            String clean = Trail.text(part);
            if (clean == null) continue;
            if (text.length() > 0) text.append(" · ");
            text.append('⁨').append(clean).append('⁩');
        }
        return text.length() == 0 ? "-" : "\u200F" + text; // line starts right-to-left like the rest
    }
}
