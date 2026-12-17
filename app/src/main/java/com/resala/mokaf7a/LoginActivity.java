package com.resala.mokaf7a;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import static android.content.ContentValues.TAG;

public class LoginActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;
    public static String userId;
    public static String userBranch;
    public static int branchOrder;
    public static boolean isMrkzy;
    public static String[] branches = {
            "المهندسين",
            "المعادي",
            "فيصل",
            "مدينة_نصر",
            "مصر_الجديدة",
            "اكتوبر",
            "حلوان",
            "اسكندرية",
            "المقطم",
            "مركزي",
            "محافظات"
    };
    Button login_btn;
    EditText email_et;
    EditText password_et;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        mAuth = FirebaseAuth.getInstance();
        email_et = findViewById(R.id.editTextTextEmailAddress);
        password_et = findViewById(R.id.editTextTextPassword);
        login_btn = findViewById(R.id.login_btn);
        FirebaseUser currentUser = mAuth.getCurrentUser();
        updateUI(currentUser);
    }

    private void updateUI(FirebaseUser user) {
        if (user != null) {
            // Signed in
            userId = user.getUid();
            if (userId != null) {
                Toast.makeText(this, "اهلا ييك", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(getApplicationContext(), MainActivity.class));
                finish();
                return;
            }
        }
        Toast.makeText(this, "حاول مرة اخري", Toast.LENGTH_SHORT).show();
    }

    private void signIn(String email, String password) {
        if (!validateForm()) {
            return;
        }
        mAuth
                .signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(
                        this,
                        task -> {
                            if (task.isSuccessful()) {
                                // Sign in success, update UI with the signed-in user's information
                                FirebaseUser user = mAuth.getCurrentUser();
                                updateUI(user);
                            } else {
                                // If sign in fails, display a message to the user.
                                updateUI(null);
                            }
                        });
    }

    private boolean validateForm() {
        boolean valid = true;

        String email = email_et.getText().toString();
        if (TextUtils.isEmpty(email)) {
            email_et.setError("مطلوب");
            valid = false;
        } else {
            email_et.setError(null);
        }

        String password = password_et.getText().toString();
        if (TextUtils.isEmpty(password)) {
            password_et.setError("مطلوب");
            valid = false;
        } else {
            password_et.setError(null);
        }

        return valid;
    }

    public void loginClick(View view) {
        ConnectivityManager connectivityManager =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        if (connectivityManager != null) {
            if (connectivityManager.getActiveNetworkInfo() == null
                    || !connectivityManager.getActiveNetworkInfo().isConnected()) {
                //          Toast.makeText(getApplicationContext(), "No Internet",
                // Toast.LENGTH_SHORT).show();
                Snackbar.make(view, "No Internet", Snackbar.LENGTH_LONG).setAction("Action", null).show();
                return;
            }
        }
        signIn(email_et.getText().toString().trim(), password_et.getText().toString());
    }

    public void resetPassword(View view) {
        String email = email_et.getText().toString();
        if (TextUtils.isEmpty(email)) {
            email_et.setError("must enter a valid email");
            return;
        }
        mAuth
                .sendPasswordResetEmail(email_et.getText().toString())
                .addOnCompleteListener(
                        task -> {
                            if (task.isSuccessful()) {
                                Toast.makeText(
                                        getApplicationContext(),
                                        "check your email for reset password link",
                                        Toast.LENGTH_LONG)
                                        .show();
                                Log.d(TAG, "Email sent.");
                            } else {
                                Toast.makeText(
                                        getApplicationContext(), "couldn't reset password", Toast.LENGTH_SHORT)
                                        .show();
                            }
                        });
    }

    public void goToSignup(View view) {
        startActivity(new Intent(getApplicationContext(), SignUpActivity.class));
        finish();
    }
}
