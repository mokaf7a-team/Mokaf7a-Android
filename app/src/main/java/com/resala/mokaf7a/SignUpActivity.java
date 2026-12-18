package com.resala.mokaf7a;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;
import com.resala.mokaf7a.utils.Session;

import java.util.HashMap;
import java.util.Map;

import static com.resala.mokaf7a.LoginActivity.branches;

public class SignUpActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;
    EditText name_et;
    EditText email_et;
    EditText password_et;
    FirebaseDatabase database;
    Spinner spin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);
        mAuth = FirebaseAuth.getInstance();
        name_et = findViewById(R.id.editTextName);
        email_et = findViewById(R.id.editTextTextEmail);
        password_et = findViewById(R.id.editTextPassword);
        spin = findViewById(R.id.branchSpinner);
        database = FirebaseDatabase.getInstance();

        ArrayAdapter<String> aa = new ArrayAdapter<>(this, R.layout.spinner_item, branches);
        aa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        // Setting the ArrayAdapter data on the Spinner
        spin.setAdapter(aa);
    }

    private void createAccount(String email, String password) {
        if (!validateForm()) return;
        mAuth
                .createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(
                        this,
                        task -> {
                            if (task.isSuccessful()) {
                                // Sign in success, update UI with the signed-in user's information
                                FirebaseUser user = mAuth.getCurrentUser();
                                updateUI(user);
                            } else {
                                // If sign in fails, display a message to the user.
                                //                  task.getException().printStackTrace();
                                Toast.makeText(
                                        getApplicationContext(),
                                        "Authentication failed ,maybe used email or weak password ",
                                        Toast.LENGTH_SHORT)
                                        .show();
                                updateUI(null);
                            }
                        });
    }

    private void updateUI(FirebaseUser user) {
        if (user == null) return;
        String branch = spin.getSelectedItem().toString();
        String name = name_et.getText().toString().trim();
        // branch, email and (from 2.1) name; isSuper is never written by the app
        Map<String, Object> newUser = new HashMap<>();
        newUser.put("branch", branch);
        newUser.put("email", email_et.getText().toString().trim());
        newUser.put("name", name);
        // open the app only after the record is saved: an account without a branch can't work
        database.getReference("users").child(user.getUid()).setValue(newUser)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Session.start(this, user, branch, name);
                        Toast.makeText(this, "Account created Successfully..", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(getApplicationContext(), MainActivity.class));
                        finish();
                        return;
                    }
                    // remove the half-made account so the same email can sign up again
                    String why = task.getException() == null ? "" : task.getException().getMessage();
                    user.delete().addOnCompleteListener(d -> mAuth.signOut());
                    Toast.makeText(this, "لم يتم إنشاء الحساب، حاول تاني: " + why, Toast.LENGTH_LONG).show();
                });
    }

    private boolean validateForm() {
        boolean valid = true;

        String name = name_et.getText().toString().trim();
        if (name.length() < 2) {
            name_et.setError(name.isEmpty() ? "مطلوب" : "الاسم قصير");
            valid = false;
        } else {
            name_et.setError(null);
        }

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

    public void newAccClick(View view) {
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
        createAccount(email_et.getText().toString(), password_et.getText().toString());

    }

    public void goToLogin(View view) {
        startActivity(new Intent(getApplicationContext(), LoginActivity.class));
        finish();
    }
}