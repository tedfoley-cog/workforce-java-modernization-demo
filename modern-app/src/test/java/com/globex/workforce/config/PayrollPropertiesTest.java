package com.globex.workforce.config;

import com.globex.workforce.config.PayrollProperties.TaxBracket;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

class PayrollPropertiesTest {

    @Test
    void rejectsBracketsOutOfOrder() {
        var brackets = List.of(new TaxBracket(new BigDecimal("50000"), new BigDecimal("0.12")),
                new TaxBracket(new BigDecimal("10000"), new BigDecimal("0.10")));
        assertThrows(IllegalArgumentException.class, () -> new PayrollProperties(24, new BigDecimal("0.0765"),
                new BigDecimal("1.5"), brackets, new BigDecimal("0.32")));
    }
}
