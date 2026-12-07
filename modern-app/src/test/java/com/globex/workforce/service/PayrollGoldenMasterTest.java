package com.globex.workforce.service;

import com.globex.workforce.support.ShippedConfig;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Replays every row of the golden master captured from the legacy Java 8 PayrollCalculator
 * (tools/parity/capture-golden.sh) and requires a byte-identical result at every step.
 */
class PayrollGoldenMasterTest {

    private final PayrollCalculator calculator = new PayrollCalculator(ShippedConfig.payroll());

    @ParameterizedTest(name = "annual {0}")
    @CsvFileSource(resources = "/golden/payroll-golden.csv", numLinesToSkip = 1)
    void matchesLegacy(BigDecimal annual, BigDecimal gross, BigDecimal social, BigDecimal tax, BigDecimal net) {
        var modernGross = calculator.grossForPeriod(annual);
        assertAll(
                () -> assertEquals(gross, modernGross, "gross"),
                () -> assertEquals(social, calculator.socialContribution(modernGross), "social contribution"),
                () -> assertEquals(tax, calculator.incomeTax(modernGross), "income tax"),
                () -> assertEquals(net, calculator.netForPeriod(annual), "net"));
    }
}
