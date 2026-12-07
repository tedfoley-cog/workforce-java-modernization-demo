package com.globex.workforce.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.List;

/** Payroll rules formerly hard-coded in the legacy {@code Constants} class and {@code PayrollCalculator}. */
@Validated
@ConfigurationProperties(prefix = "workforce.payroll")
public record PayrollProperties(
        @Positive int periodsPerYear,
        @NotNull BigDecimal socialContributionRate,
        @NotNull BigDecimal overtimeMultiplier,
        @NotEmpty List<@Valid TaxBracket> incomeTaxBrackets,
        @NotNull BigDecimal topIncomeTaxRate) {

    public PayrollProperties {
        incomeTaxBrackets = List.copyOf(incomeTaxBrackets);
        for (int i = 1; i < incomeTaxBrackets.size(); i++) {
            if (incomeTaxBrackets.get(i).upTo().compareTo(incomeTaxBrackets.get(i - 1).upTo()) <= 0) {
                throw new IllegalArgumentException("workforce.payroll.income-tax-brackets must be in ascending up-to order");
            }
        }
    }

    /** A bracket applies when annualized gross is at or below {@code upTo}. */
    public record TaxBracket(@NotNull BigDecimal upTo, @NotNull BigDecimal rate) {
    }
}
