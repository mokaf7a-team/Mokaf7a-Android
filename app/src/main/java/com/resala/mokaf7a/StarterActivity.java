package com.resala.mokaf7a;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.pm.PackageInfoCompat;

import static com.resala.mokaf7a.SplashActivity.myRules;

public class StarterActivity extends AppCompatActivity {

    private AlertDialog updateDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_starter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // checked every time this screen shows, so coming back from the store without
        // updating shows it again
        checkUpdate();
    }

    /**
     * Rules/last_important_update in the database is the oldest versionCode still allowed.
     * Older apps get a prompt they can't close; it stays open after "تحديث".
     */
    private void checkUpdate() {
        if (myRules == null) return; // rules not loaded (no internet): don't block the app
        long verCode;
        try {
            PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            verCode = PackageInfoCompat.getLongVersionCode(pInfo);
        } catch (PackageManager.NameNotFoundException e) {
            return;
        }
        if (verCode >= myRules.last_important_update) {
            if (updateDialog != null) updateDialog.dismiss();
            return;
        }
        if (updateDialog != null && updateDialog.isShowing()) return;
        updateDialog = new AlertDialog.Builder(this)
                .setTitle(R.string.youAreNotUpdatedTitle)
                .setMessage(R.string.youAreNotUpdatedMessage)
                .setCancelable(false)
                .setPositiveButton(R.string.update, null)
                .show();
        // set after show() so the button doesn't close the prompt
        updateDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> openStore());
    }

    private void openStore() {
        String url = myRules.playStoreUrl;
        if (url == null || url.trim().isEmpty())
            url = "https://play.google.com/store/apps/details?id=" + getPackageName();
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "افتح جوجل بلاي وحدّث التطبيق", Toast.LENGTH_LONG).show();
        }
    }

    public void goToSignup(View view) {
        startActivity(new Intent(getApplicationContext(), SignUpActivity.class));
    }

    public void goToLogin(View view) {
        startActivity(new Intent(getApplicationContext(), LoginActivity.class));
    }

    public void goToForm(View view) {
        startActivity(new Intent(getApplicationContext(), FormActivity.class));
    }
}