package com.resala.mokaf7a.utils;

import android.content.Context;

import androidx.appcompat.app.AlertDialog;

/** Asks before a delete, so one tap can't remove a case or campaign by mistake. */
public final class Confirm {

    private Confirm() {
    }

    /** {@code context} must be an Activity (use view.getContext() inside adapters). */
    public static void delete(Context context, String question, Runnable onConfirmed) {
        new AlertDialog.Builder(context)
                .setMessage(question)
                .setPositiveButton("حذف", (d, w) -> onConfirmed.run())
                .setNegativeButton("الغاء", null)
                .show();
    }
}
