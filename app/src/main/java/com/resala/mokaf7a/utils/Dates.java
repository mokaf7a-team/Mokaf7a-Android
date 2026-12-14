package com.resala.mokaf7a.utils;

import java.util.Calendar;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Dates are stored as ISO text "YYYY-MM-DD" from 2.1 on (BUG-22). Older data has "yyyy-M-d"
 * (report date), "d-M-yyyy" (campaign date, help date) and some "d/M/yyyy"; those are still read.
 */
public final class Dates {

    private static final Pattern YEAR_FIRST = Pattern.compile("^(\\d{4})[-/](\\d{1,2})[-/](\\d{1,2})$");
    private static final Pattern DAY_FIRST = Pattern.compile("^(\\d{1,2})[-/](\\d{1,2})[-/](\\d{4})$");

    private Dates() {
    }

    /** month is 1-12. */
    public static String iso(int year, int month, int day) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day);
    }

    public static String todayIso() {
        Calendar c = Calendar.getInstance(Locale.US);
        return iso(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }

    /**
     * {year, month (1-12), day} from any known stored format, or null if the text isn't a
     * valid date (then callers keep the text as it is).
     */
    public static int[] parse(String text) {
        if (text == null) return null;
        String s = Numbers.normalizeDigits(text).trim();
        int y, m, d;
        Matcher a = YEAR_FIRST.matcher(s);
        Matcher b = DAY_FIRST.matcher(s);
        if (a.matches()) {
            y = Integer.parseInt(a.group(1));
            m = Integer.parseInt(a.group(2));
            d = Integer.parseInt(a.group(3));
        } else if (b.matches()) {
            d = Integer.parseInt(b.group(1));
            m = Integer.parseInt(b.group(2));
            y = Integer.parseInt(b.group(3));
        } else {
            return null;
        }
        if (m < 1 || m > 12 || d < 1) return null;
        Calendar c = Calendar.getInstance(Locale.US);
        c.clear();
        c.set(y, m - 1, 1);
        if (d > c.getActualMaximum(Calendar.DAY_OF_MONTH)) return null;
        return new int[]{y, m, d};
    }

    /** ISO form of a stored date; text that isn't a valid date is returned unchanged. */
    public static String toIso(String text) {
        int[] p = parse(text);
        return p == null ? (text == null ? "" : text.trim()) : iso(p[0], p[1], p[2]);
    }
}
