package com.globex.workforce.service;

import com.globex.workforce.config.PayrollProperties;
import com.globex.workforce.config.PayrollProperties.TaxBracket;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Gross-to-net payroll math for a single pay period, driven by {@link PayrollProperties}. */
@Service
public class PayrollCalculator {

    private final PayrollProperties payroll;

    public PayrollCalculator(PayrollProperties payroll) {
        this.payroll = payroll;
    }

    public BigDecimal grossForPeriod(BigDecimal annualSalary) {
        return annualSalary.divide(BigDecimal.valueOf(payroll.periodsPerYear()), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal socialContribution(BigDecimal gross) {
        return gross.multiply(payroll.socialContributionRate()).setScale(2, RoundingMode.HALF_UP);
    }

    /** Rate of the first bracket whose ceiling covers annualized gross, applied to the whole period gross. */
    public BigDecimal incomeTax(BigDecimal gross) {
        var annualized = gross.multiply(BigDecimal.valueOf(payroll.periodsPerYear()));
        var rate = payroll.incomeTaxBrackets().stream()
                .filter(bracket -> annualized.compareTo(bracket.upTo()) <= 0)
                .map(TaxBracket::rate)
                .findFirst()
                .orElse(payroll.topIncomeTaxRate());
        return gross.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal netForPeriod(BigDecimal annualSalary) {
        var gross = grossForPeriod(annualSalary);
        return gross.subtract(socialContribution(gross)).subtract(incomeTax(gross))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
