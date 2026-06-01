package com.globex.workforce.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * Date helpers built on the legacy {@link java.util.Calendar} /
 * {@link java.text.SimpleDateFormat} APIs.
 *
 * <p>Every method here is a modernization target: {@code java.time} (LocalDate,
 * Period, DateTimeFormatter) replaces the mutable, non-thread-safe Calendar and
 * SimpleDateFormat machinery.
 */
public final class DateUtils {

    private DateUtils() {
    }

    /** Inclusive whole-day count between two dates using Calendar arithmetic. */
    public static int daysBetweenInclusive(Date start, Date end) {
        Calendar c1 = Calendar.getInstance();
        c1.setTime(start);
        Calendar c2 = Calendar.getInstance();
        c2.setTime(end);
        long millis = c2.getTimeInMillis() - c1.getTimeInMillis();
        return (int) (millis / (1000L * 60 * 60 * 24)) + 1;
    }

    /** Whole months of service between the hire date and the reference date. */
    public static int monthsOfService(Date hireDate, Date asOf) {
        Calendar hire = Calendar.getInstance();
        hire.setTime(hireDate);
        Calendar now = Calendar.getInstance();
        now.setTime(asOf);

        int months = (now.get(Calendar.YEAR) - hire.get(Calendar.YEAR)) * 12;
        months += now.get(Calendar.MONTH) - hire.get(Calendar.MONTH);
        if (now.get(Calendar.DAY_OF_MONTH) < hire.get(Calendar.DAY_OF_MONTH)) {
            months--;
        }
        return Math.max(0, months);
    }

    /** Parse an ISO-style yyyy-MM-dd string into a Date. */
    public static Date parseIsoDate(String value) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        try {
            return sdf.parse(value);
        } catch (ParseException e) {
            throw new IllegalArgumentException("Invalid date: " + value, e);
        }
    }

    /** Format a Date as yyyy-MM-dd. */
    public static String formatIsoDate(Date date) {
        return new SimpleDateFormat("yyyy-MM-dd").format(date);
    }
}
