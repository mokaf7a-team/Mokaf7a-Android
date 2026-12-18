package com.resala.mokaf7a;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.resala.mokaf7a.adapters.SectionsPagerAdapter;
import com.resala.mokaf7a.utils.Session;
import com.resala.mokaf7a.utils.SuperDelete;

public class MainActivity extends SignedInActivity {
    private FirebaseAuth mAuth;
    Button logOut_btn;
    public TabLayout.Tab tab0;
    public TabLayout.Tab tab1;
    public TabLayout.Tab tab2;
    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {});

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (noSession) return;
        setContentView(R.layout.activity_main);
        mAuth = FirebaseAuth.getInstance();
        recheckBranch();
        SectionsPagerAdapter sectionsPagerAdapter =
                new SectionsPagerAdapter(this, getSupportFragmentManager());
        ViewPager viewPager = findViewById(R.id.view_pager);
        viewPager.setAdapter(sectionsPagerAdapter);
        TabLayout tabs = findViewById(R.id.tabs);
        logOut_btn = findViewById(R.id.logOutBtn);
        tabs.setupWithViewPager(viewPager);
        tab0 = tabs.getTabAt(0);
        tab1 = tabs.getTabAt(1);
        tab2 = tabs.getTabAt(2);

        assert tab0 != null;
        tab0.setCustomView(R.layout.tab_item);
        TextView textTab0 = tab0.getCustomView().findViewById(R.id.text1);
        textTab0.setText(getString(R.string.tab_text_1));
        ImageView imageViewTab0 = tab0.getCustomView().findViewById(R.id.icon);
        imageViewTab0.setImageResource(R.drawable.trend);

        assert tab1 != null;
        tab1.setCustomView(R.layout.tab_item);
        TextView textTab1 = tab1.getCustomView().findViewById(R.id.text1);
        textTab1.setText(getString(R.string.tab_text_2));
        ImageView imageViewTab1 = tab1.getCustomView().findViewById(R.id.icon);
        imageViewTab1.setImageResource(R.drawable.list);

        assert tab2 != null;
        tab2.setCustomView(R.layout.tab_item);
        TextView textTab2 = tab2.getCustomView().findViewById(R.id.text1);
        textTab2.setText(getString(R.string.tab_text_3));
        ImageView imageViewTab2 = tab2.getCustomView().findViewById(R.id.icon);
        imageViewTab2.setImageResource(R.drawable.bus);

        // onBackPressed() is no longer called on Android 16+, so block back via the dispatcher.
        getOnBackPressedDispatcher()
                .addCallback(
                        this,
                        new OnBackPressedCallback(true) {
                            @Override
                            public void handleOnBackPressed() {
                                Toast.makeText(
                                                MainActivity.this,
                                                "can't go back .. you can log out only",
                                                Toast.LENGTH_SHORT)
                                        .show();
                            }
                        });

        // Android 13+ needs runtime permission to show push notifications.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    /**
     * The session may come from the phone (saved at an earlier login), so read the user again:
     * a branch changed in the console applies now, and a removed branch logs the user out.
     */
    private void recheckBranch() {
        String before = Session.branch();
        Session.load(this, error -> {
            if (isFinishing() || isDestroyed()) return;
            if (error == null) {
                if (!Session.branch().equals(before)) recreate();
            } else if (Session.NO_BRANCH.equals(error)) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                logOut(null);
            }
            // no internet or no permission: keep the saved session
        });
    }

    public void logOut(View view) {
        Session.clear(this);
        SuperDelete.clear();
        mAuth.signOut();
        startActivity(new Intent(this, StarterActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        finish();
    }
}
