package com.globex.workforce.service;

import com.globex.workforce.util.Constants;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Gross-to-net payroll math for a single semi-monthly pay period.
 *
 * <p>The progressive income-tax brackets are expressed as a long {@code if/else}
 * chain over hard-coded thresholds — a textbook modernization target (switch
 * expression + externalized configuration). The arithmetic itself is correct and
 * has no seeded bugs; this demo is about idiom and stack modernization, not bug
 * hunting.
 */
@Service
public class PayrollCalculator {

    /** Per-period gross = annual salary spread across the configured number of periods. */
    public BigDecimal grossForPeriod(BigDecimal annualSalary) {
        return annualSalary
                .divide(BigDecimal.valueOf(Constants.PAY_PERIODS_PER_YEAR), 2, RoundingMode.HALF_UP);
    }

    /** Flat social contribution withheld from gross. */
    public BigDecimal socialContribution(BigDecimal gross) {
        return gross.multiply(Constants.SOCIAL_CONTRIBUTION_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Progressive income tax on per-period gross, expressed as a legacy if/else chain
     * over annualized thresholds.
     */
    public BigDecimal incomeTax(BigDecimal gross) {
        BigDecimal annualized = gross.multiply(BigDecimal.valueOf(Constants.PAY_PERIODS_PER_YEAR));
        double a = annualized.doubleValue();

        double rate;
        if (a <= 11000.0) {
            rate = 0.10;
        } else if (a <= 44725.0) {
            rate = 0.12;
        } else if (a <= 95375.0) {
            rate = 0.22;
        } else if (a <= 182100.0) {
            rate = 0.24;
        } else {
            rate = 0.32;
        }

        return gross.multiply(BigDecimal.valueOf(rate)).setScale(2, RoundingMode.HALF_UP);
    }

    /** Net pay for the period = gross - social contribution - income tax. */
    public BigDecimal netForPeriod(BigDecimal annualSalary) {
        BigDecimal gross = grossForPeriod(annualSalary);
        return gross.subtract(socialContribution(gross)).subtract(incomeTax(gross))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
