package com.globex.workforce.support;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * {@code java.time} replacement for the legacy {@code DateUtils} Calendar arithmetic.
 * {@link ChronoUnit#MONTHS} counts whole months the same way the legacy code did
 * (a month is only complete once the hire day-of-month is reached).
 */
public final class ServiceTenure {

    private ServiceTenure() {
    }

    public static int monthsOfService(LocalDate hireDate, LocalDate asOf) {
        return (int) Math.max(0, ChronoUnit.MONTHS.between(hireDate, asOf));
    }
}
