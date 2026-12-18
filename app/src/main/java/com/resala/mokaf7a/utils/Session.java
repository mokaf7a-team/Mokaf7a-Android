package com.resala.mokaf7a.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import static com.resala.mokaf7a.LoginActivity.branches;

/**
 * The logged-in user's id, branch and name: the basis of every read and write.
 * <p>
 * Loaded from users/{uid} at login and kept in memory and in a private prefs file
 * (shared_prefs/session.xml), so it comes back at once when Android restarts the app after
 * killing it in the background, even offline. A user counts as logged in only with a branch from
 * the app's list; there is no default branch (a missing branch used to become مركزي).
 */
public final class Session {

    public interface Result {
        /** @param error null on success, else an Arabic message for the user */
        void done(@Nullable String error);
    }

    public static final String NO_BRANCH = "حسابك مالوش فرع مسجل، تواصل مع المسؤول";
    private static final String PREFS = "session";

    private static String uid;
    private static String branch;
    private static String name;
    private static String email;

    private Session() {
    }

    public static String uid() {
        return uid;
    }

    public static String branch() {
        return branch;
    }

    public static boolean isMrkzy() {
        return branches[9].equals(branch);
    }

    /** "name · email", or just the email (users who signed up before 2.1 have no name). */
    @Nullable
    public static String who() {
        if (uid == null) return null;
        String mail = email == null ? "" : email;
        return name == null || name.isEmpty() ? mail : name + " · " + mail;
    }

    /** The branch exactly as in the app's list, or null if it isn't one of them. */
    @Nullable
    public static String validBranch(@Nullable Object value) {
        if (!(value instanceof String)) return null;
        String b = ((String) value).trim();
        for (String known : branches) if (known.equals(b)) return known;
        return null;
    }

    /**
     * True if the session is usable for the user logged in to Firebase right now: from memory,
     * else from the prefs file. Never reads the network.
     */
    public static boolean ready(Context context) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            clear(context);
            return false;
        }
        if (user.getUid().equals(uid) && branch != null) return true;
        SharedPreferences prefs = prefs(context);
        String savedBranch = validBranch(prefs.getString("branch", null));
        if (user.getUid().equals(prefs.getString("uid", null)) && savedBranch != null) {
            set(context, user, savedBranch, prefs.getString("name", null));
            return true;
        }
        return false;
    }

    /** Reads users/{uid}. Without a valid branch the session is cleared and an error returned. */
    public static void load(Context context, Result result) {
        Context app = context.getApplicationContext();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            clear(app);
            result.done("سجل دخول تاني");
            return;
        }
        FirebaseDatabase.getInstance().getReference("users").child(user.getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        FirebaseUser now = FirebaseAuth.getInstance().getCurrentUser();
                        if (now == null || !now.getUid().equals(user.getUid())) {
                            result.done("سجل دخول تاني"); // logged out meanwhile
                            return;
                        }
                        String b = validBranch(snapshot.child("branch").getValue());
                        if (b == null) {
                            clear(app);
                            result.done(NO_BRANCH);
                            return;
                        }
                        Object n = snapshot.child("name").getValue();
                        set(app, user, b, n instanceof String ? (String) n : null);
                        result.done(null);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        result.done("مقدرناش نحمل بيانات حسابك: " + error.getMessage());
                    }
                });
    }

    /** Right after sign-up, from the values just saved. */
    public static void start(Context context, FirebaseUser user, String branch, String name) {
        set(context.getApplicationContext(), user, validBranch(branch), name);
    }

    /** Logout: forget everything, in memory and on the phone. */
    public static void clear(Context context) {
        uid = null;
        branch = null;
        name = null;
        email = null;
        prefs(context).edit().clear().apply();
    }

    private static void set(Context context, FirebaseUser user, String b, @Nullable String n) {
        if (b == null) {
            clear(context);
            return;
        }
        uid = user.getUid();
        branch = b;
        name = n == null ? null : n.trim();
        email = user.getEmail();
        prefs(context).edit()
                .putString("uid", uid)
                .putString("branch", branch)
                .putString("name", name)
                .apply();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
