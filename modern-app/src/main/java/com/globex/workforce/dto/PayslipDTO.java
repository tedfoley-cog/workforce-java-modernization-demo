package com.globex.workforce.dto;

import java.math.BigDecimal;

public record PayslipDTO(String employeeNumber, String fullName, BigDecimal grossPay, BigDecimal socialContribution,
                         BigDecimal incomeTax, BigDecimal netPay) {
}
