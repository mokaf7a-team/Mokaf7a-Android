package com.resala.mokaf7a.utils;

import android.widget.EditText;

/**
 * Safe number handling. Values in the database were typed by people (Android, web grid), so a
 * count can be a number, a numeric string, an empty string, text like "5 بطاطين", or missing.
 */
public final class Numbers {

    private Numbers() {
    }

    /** Converts Arabic-Indic (٠-٩) and Persian (۰-۹) digits to 0-9. */
    public static String normalizeDigits(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '٠' && c <= '٩') c = (char) ('0' + (c - '٠'));
            else if (c >= '۰' && c <= '۹') c = (char) ('0' + (c - '۰'));
            sb.append(c);
        }
        return sb.toString();
    }

    /** Any stored value to a count: numbers as-is, digit strings parsed, anything else 0. */
    public static int toInt(Object value) {
        if (value == null) return 0;
        if (value instanceof Number) return ((Number) value).intValue();
        String s = normalizeDigits(value.toString()).trim();
        if (!s.matches("\\d{1,9}")) return 0;
        return Integer.parseInt(s);
    }

    /** A stored value as text for an edit field: null shows as empty, not "null". */
    public static String toText(Object value) {
        return value == null ? "" : value.toString();
    }

    /**
     * Reads a whole number in [min, max] from a field, or sets an error on it and returns null.
     * Accepts Arabic digits.
     */
    public static Integer readInRange(EditText et, int min, int max) {
        String s = normalizeDigits(et.getText().toString()).trim();
        if (s.isEmpty()) {
            et.setError("مطلوب");
            return null;
        }
        if (!s.matches("\\d{1,9}")) {
            et.setError("ارقام فقط");
            return null;
        }
        int v = Integer.parseInt(s);
        if (v < min || v > max) {
            et.setError("من " + min + " الى " + max);
            return null;
        }
        et.setError(null);
        return v;
    }

    /**
     * Optional count kept as text (report fields are strings for the web): empty stays empty,
     * otherwise digits only, returned with 0-9 digits. Sets an error and returns null if invalid.
     */
    public static String readOptionalCount(EditText et) {
        String s = normalizeDigits(et.getText().toString()).trim();
        if (s.isEmpty() || s.matches("\\d{1,9}")) {
            et.setError(null);
            return s;
        }
        et.setError("ارقام فقط");
        return null;
    }
}
