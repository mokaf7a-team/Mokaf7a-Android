package com.resala.mokaf7a;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.resala.mokaf7a.utils.Session;

/**
 * Base of every screen that needs the logged-in user. If the session can't be restored (for
 * example Android killed the app and the user was logged out meanwhile), the screen is not built
 * and the app starts again from the splash, so no screen ever runs without an id and a branch.
 * Subclasses: {@code super.onCreate(savedInstanceState); if (noSession) return;}
 */
public abstract class SignedInActivity extends AppCompatActivity {

    protected boolean noSession;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (!Session.ready(this)) {
            noSession = true;
            super.onCreate(null); // null: don't restore fragments that would need the session
            startActivity(new Intent(this, SplashActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
            finish();
            return;
        }
        super.onCreate(savedInstanceState);
    }
}
