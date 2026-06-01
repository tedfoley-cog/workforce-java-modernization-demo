package com.globex.workforce.config;

import java.math.BigDecimal;

/**
 * Plain POJO wired entirely from {@code applicationContext.xml} (no annotations).
 *
 * <p>Modernization target: replace the XML bean definition with
 * {@code @ConfigurationProperties(prefix = "payroll")} bound to
 * {@code application.yml}.
 */
public class PayrollProperties {

    private String companyName;
    private String payrollAdminEmail;
    private BigDecimal overtimeMultiplier;

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getPayrollAdminEmail() {
        return payrollAdminEmail;
    }

    public void setPayrollAdminEmail(String payrollAdminEmail) {
        this.payrollAdminEmail = payrollAdminEmail;
    }

    public BigDecimal getOvertimeMultiplier() {
        return overtimeMultiplier;
    }

    public void setOvertimeMultiplier(BigDecimal overtimeMultiplier) {
        this.overtimeMultiplier = overtimeMultiplier;
    }
}
