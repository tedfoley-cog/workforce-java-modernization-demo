package com.globex.workforce.dto;

import java.math.BigDecimal;

/**
 * Mutable payslip POJO. Modernization target: a {@code record}.
 */
public class PayslipDTO {

    private String employeeNumber;
    private String fullName;
    private BigDecimal grossPay;
    private BigDecimal socialContribution;
    private BigDecimal incomeTax;
    private BigDecimal netPay;

    public String getEmployeeNumber() {
        return employeeNumber;
    }

    public void setEmployeeNumber(String employeeNumber) {
        this.employeeNumber = employeeNumber;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public BigDecimal getGrossPay() {
        return grossPay;
    }

    public void setGrossPay(BigDecimal grossPay) {
        this.grossPay = grossPay;
    }

    public BigDecimal getSocialContribution() {
        return socialContribution;
    }

    public void setSocialContribution(BigDecimal socialContribution) {
        this.socialContribution = socialContribution;
    }

    public BigDecimal getIncomeTax() {
        return incomeTax;
    }

    public void setIncomeTax(BigDecimal incomeTax) {
        this.incomeTax = incomeTax;
    }

    public BigDecimal getNetPay() {
        return netPay;
    }

    public void setNetPay(BigDecimal netPay) {
        this.netPay = netPay;
    }
}
