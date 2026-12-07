package com.globex.workforce.service;

import com.globex.workforce.support.ShippedConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** JUnit 5 port of the legacy JUnit 4 PayrollCalculatorTest, plus bracket-boundary cases. */
class PayrollCalculatorTest {

    private final PayrollCalculator calculator = new PayrollCalculator(ShippedConfig.payroll());

    @Test
    void grossForPeriodSpreadsSalaryAcross24Periods() {
        assertEquals(new BigDecimal("5000.00"), calculator.grossForPeriod(new BigDecimal("120000.00")));
    }

    @Test
    void socialContributionAppliesFlatRate() {
        assertEquals(new BigDecimal("382.50"), calculator.socialContribution(new BigDecimal("5000.00")));
    }

    @Test
    void netPayIsGrossMinusContributionsAndTax() {
        assertEquals(new BigDecimal("3417.50"), calculator.netForPeriod(new BigDecimal("120000.00")));
    }

    @Test
    void lowestBracketAppliesTenPercent() {
        assertEquals(new BigDecimal("40.00"), calculator.incomeTax(new BigDecimal("400.00")));
    }

    @DisplayName("bracket ceilings are inclusive; one cent more per period moves up a bracket")
    @ParameterizedTest(name = "period gross {0} -> rate {1}")
    @CsvSource({
            "458.33, 0.10", "458.34, 0.12",
            "1863.54, 0.12", "1863.55, 0.22",
            "3973.95, 0.22", "3973.96, 0.24",
            "7587.50, 0.24", "7587.51, 0.32"})
    void bracketBoundaries(BigDecimal gross, BigDecimal rate) {
        assertEquals(gross.multiply(rate).setScale(2, RoundingMode.HALF_UP), calculator.incomeTax(gross));
    }
}
