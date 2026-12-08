package com.resala.mokaf7a;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;

import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Apps targeting Android 15+ are always drawn edge-to-edge (behind the status and navigation
 * bars). The layouts in this app were designed for the old behaviour, so this class pads every
 * activity's content by the system bar / cutout / keyboard insets and paints the status bar area
 * with colorPrimaryDark, giving the same look as before on all Android versions.
 */
public class MokafhaApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        registerActivityLifecycleCallbacks(new EdgeToEdgeInsetsCallbacks());
    }

    private static final class EdgeToEdgeInsetsCallbacks implements ActivityLifecycleCallbacks {

        @Override
        public void onActivityStarted(@NonNull Activity activity) {
            View content = activity.findViewById(android.R.id.content);
            if (content == null || content.getTag(R.id.edge_to_edge_applied) != null) {
                return;
            }
            content.setTag(R.id.edge_to_edge_applied, Boolean.TRUE);

            if (activity instanceof ComponentActivity) {
                EdgeToEdge.enable(
                        (ComponentActivity) activity,
                        SystemBarStyle.dark(Color.TRANSPARENT),
                        SystemBarStyle.dark(Color.TRANSPARENT));
            }

            // Colored band behind the status bar (replaces the old colorPrimaryDark status bar).
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
            View statusBarScrim = new View(activity);
            statusBarScrim.setBackgroundColor(
                    ContextCompat.getColor(activity, R.color.colorPrimaryDark));
            decor.addView(
                    statusBarScrim,
                    new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, 0, Gravity.TOP));

            // Black band behind the navigation bar so its (white) buttons stay visible.
            View navBarScrim = new View(activity);
            navBarScrim.setBackgroundColor(Color.BLACK);
            decor.addView(
                    navBarScrim,
                    new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, 0, Gravity.BOTTOM));

            ViewCompat.setOnApplyWindowInsetsListener(
                    content,
                    (v, windowInsets) -> {
                        Insets bars =
                                windowInsets.getInsets(
                                        WindowInsetsCompat.Type.systemBars()
                                                | WindowInsetsCompat.Type.displayCutout());
                        Insets ime = windowInsets.getInsets(WindowInsetsCompat.Type.ime());
                        v.setPadding(
                                bars.left, bars.top, bars.right, Math.max(bars.bottom, ime.bottom));

                        ViewGroup.LayoutParams lp = statusBarScrim.getLayoutParams();
                        if (lp.height != bars.top) {
                            lp.height = bars.top;
                            statusBarScrim.setLayoutParams(lp);
                        }
                        ViewGroup.LayoutParams navLp = navBarScrim.getLayoutParams();
                        if (navLp.height != bars.bottom) {
                            navLp.height = bars.bottom;
                            navBarScrim.setLayoutParams(navLp);
                        }
                        return WindowInsetsCompat.CONSUMED;
                    });
            ViewCompat.requestApplyInsets(content);
        }

        @Override
        public void onActivityCreated(@NonNull Activity a, @Nullable Bundle b) {}

        @Override
        public void onActivityResumed(@NonNull Activity a) {}

        /**
         * Close the keyboard when leaving a screen. Otherwise, after typing (e.g. login) and
         * moving to the next screen, Android 16 keeps an invisible keyboard "open" and the
         * first back press is spent closing it.
         */
        @Override
        public void onActivityPaused(@NonNull Activity a) {
            View decor = a.getWindow().peekDecorView();
            if (decor == null) {
                return;
            }
            InputMethodManager imm =
                    (InputMethodManager) a.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(decor.getWindowToken(), 0);
            }
        }

        @Override
        public void onActivityStopped(@NonNull Activity a) {}

        @Override
        public void onActivitySaveInstanceState(@NonNull Activity a, @NonNull Bundle b) {}

        @Override
        public void onActivityDestroyed(@NonNull Activity a) {}
    }
}
