package com.globex.workforce.service;

import com.globex.workforce.model.Employee;
import com.globex.workforce.model.EmploymentStatus;
import com.globex.workforce.support.ServiceTenure;
import com.globex.workforce.support.ShippedConfig;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * java.time month arithmetic vs the legacy Calendar-based DateUtils.monthsOfService, including
 * month-end hires, leap days and as-of dates before the hire date.
 */
class TenureGoldenMasterTest {

    private final LeaveAccrualService accrual =
            new LeaveAccrualService(null, ShippedConfig.leave(), Clock.systemUTC());

    @ParameterizedTest(name = "hired {0}, as of {1}")
    @CsvFileSource(resources = "/golden/tenure-golden.csv", numLinesToSkip = 1)
    void matchesLegacy(LocalDate hireDate, LocalDate asOf, int months, int accruedDays) {
        var employee = new Employee("E-T", "Test", "Tenure", "t@globex.example", hireDate,
                BigDecimal.ONE, EmploymentStatus.ACTIVE, null);
        assertAll(
                () -> assertEquals(months, ServiceTenure.monthsOfService(hireDate, asOf), "months of service"),
                () -> assertEquals(accruedDays, accrual.accruedVacationDays(employee, asOf), "accrued vacation days"));
    }
}
