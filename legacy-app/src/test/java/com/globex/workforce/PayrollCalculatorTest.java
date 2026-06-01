package com.globex.workforce;

import com.globex.workforce.service.PayrollCalculator;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;

/**
 * Legacy JUnit 4 unit test (org.junit.Test / org.junit.Assert).
 * Modernization target: JUnit 5 (org.junit.jupiter.api.Test / Assertions).
 */
public class PayrollCalculatorTest {

    private PayrollCalculator calculator;

    @Before
    public void setUp() {
        calculator = new PayrollCalculator();
    }

    @Test
    public void grossForPeriodSpreadsSalaryAcross24Periods() {
        BigDecimal gross = calculator.grossForPeriod(new BigDecimal("120000.00"));
        Assert.assertEquals(new BigDecimal("5000.00"), gross);
    }

    @Test
    public void socialContributionAppliesFlatRate() {
        BigDecimal social = calculator.socialContribution(new BigDecimal("5000.00"));
        // 5000 * 0.0765 = 382.50
        Assert.assertEquals(new BigDecimal("382.50"), social);
    }

    @Test
    public void netPayIsGrossMinusContributionsAndTax() {
        BigDecimal net = calculator.netForPeriod(new BigDecimal("120000.00"));
        // gross 5000.00 ; social 382.50 ; annualized 120000 -> 24% bracket -> tax 1200.00
        Assert.assertEquals(new BigDecimal("3417.50"), net);
    }

    @Test
    public void lowestBracketAppliesTenPercent() {
        // annual 9600 -> 10% bracket ; gross 400.00 -> tax 40.00
        BigDecimal tax = calculator.incomeTax(new BigDecimal("400.00"));
        Assert.assertEquals(new BigDecimal("40.00"), tax);
    }
}
