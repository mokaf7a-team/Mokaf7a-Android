package com.resala.mokaf7a.utils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

/**
 * Who changed what, and when, saved next to the data itself.
 * <p>
 * Every field is named trail_&lt;event&gt;_by (name · email) and trail_&lt;event&gt;_at (server time
 * in ms). The prefix keeps them after "state" in alphabetical order: the web's Excel export reads
 * report fields by position, so a new field sorting earlier would shift its columns.
 */
public final class Trail {

    public static final String PREFIX = "trail_";

    private static String who;

    private Trail() {
    }

    /** Loads the user's name once, so {@link #who()} can show "name · email". Call after login. */
    public static void loadWho() {
        who = null; // never keep a previous user's name
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        FirebaseDatabase.getInstance().getReference("users").child(user.getUid()).child("name")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Object name = snapshot.getValue();
                        String email = user.getEmail() == null ? "" : user.getEmail();
                        who = name instanceof String && !((String) name).trim().isEmpty()
                                ? ((String) name).trim() + " · " + email
                                : email;
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                });
    }

    /** Forget the logged-in user's name. Call on logout. */
    public static void clearWho() {
        who = null;
    }

    /** "name · email", or just the email when there's no name (all users before 2.1). */
    public static String who() {
        if (who != null) return who;
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && user.getEmail() != null) return user.getEmail();
        return "غير معروف"; // not logged in (shouldn't happen: only logged-in screens stamp)
    }

    /** Adds trail_&lt;event&gt;_by and trail_&lt;event&gt;_at (server time) to a write. */
    public static void stamp(Map<String, Object> changes, String event) {
        changes.put(PREFIX + event + "_by", who());
        changes.put(PREFIX + event + "_at", ServerValue.TIMESTAMP);
    }

    /**
     * For a group of fields kept as created (first write) + updated (last write): stamps
     * "&lt;group&gt;_updated" every time and "&lt;group&gt;_created" only if it was never set.
     */
    public static void stampGroup(Map<String, Object> changes, @Nullable DataSnapshot live, String group) {
        if (live == null || !live.hasChild(PREFIX + group + "_created_at"))
            stamp(changes, group + "_created");
        stamp(changes, group + "_updated");
    }

    /** "name · email · 2026-12-17 20:15", or null if the event was never recorded. */
    @Nullable
    public static String line(DataSnapshot data, String event) {
        Object by = data.child(PREFIX + event + "_by").getValue();
        Object at = data.child(PREFIX + event + "_at").getValue();
        if (by == null && at == null) return null;
        String text = by == null ? "" : by.toString();
        if (at instanceof Number) text += (text.isEmpty() ? "" : " · ") + format(((Number) at).longValue());
        return text;
    }

    /** "name · email · 2026-12-17 20:15" from the two stored values, or null if both are missing. */
    @Nullable
    public static String line(@Nullable Object by, @Nullable Object at) {
        String who = text(by);
        Long when = millis(at);
        if (who == null && when == null) return null;
        String line = who == null ? "" : who;
        if (when != null) line += (line.isEmpty() ? "" : " · ") + format(when);
        return line;
    }

    /** A stored text value, or null if missing/empty (never crashes on another type). */
    @Nullable
    public static String text(@Nullable Object value) {
        if (value == null) return null;
        String text = value.toString().trim();
        return text.isEmpty() ? null : text;
    }

    /** A stored time in ms, or null if missing or not a number. */
    @Nullable
    public static Long millis(@Nullable Object value) {
        return value instanceof Number ? ((Number) value).longValue() : null;
    }

    /** Time as shown in the app: 2026-12-17 20:15 (phone's time zone). */
    public static String format(long millis) {
        return new SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US).format(new Date(millis));
    }
}
