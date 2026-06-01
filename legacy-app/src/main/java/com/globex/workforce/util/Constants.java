package com.globex.workforce.util;

import java.math.BigDecimal;

/**
 * Hard-coded business constants. Modernization target: externalize to
 * {@code @ConfigurationProperties} / application config instead of compiled-in values.
 */
public final class Constants {

    private Constants() {
    }

    /** Number of payroll periods per year (semi-monthly). */
    public static final int PAY_PERIODS_PER_YEAR = 24;

    /** Standard annual vacation accrual, in days, for full-time staff. */
    public static final int ANNUAL_VACATION_DAYS = 20;

    /** Months of service required before vacation begins to accrue. */
    public static final int ACCRUAL_WAITING_MONTHS = 3;

    /** Flat employee social-contribution rate applied to gross pay. */
    public static final BigDecimal SOCIAL_CONTRIBUTION_RATE = new BigDecimal("0.0765");

    public static final String PAYROLL_STATUS_DRAFT = "DRAFT";
    public static final String PAYROLL_STATUS_FINALIZED = "FINALIZED";
}
