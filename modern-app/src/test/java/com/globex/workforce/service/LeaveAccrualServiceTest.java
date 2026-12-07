package com.globex.workforce.service;

import com.globex.workforce.config.LeaveProperties;
import com.globex.workforce.model.Employee;
import com.globex.workforce.model.EmploymentStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LeaveAccrualServiceTest {

    /** 26 / 12.0 * 54 is 116.999... in floating point; the allowance must not lose a day. */
    @Test
    void wholeDayAccrualIsExactForNonDivisibleAllowances() {
        var service = new LeaveAccrualService(null, new LeaveProperties(26, 3), Clock.systemUTC());
        var hired = LocalDate.of(2020, 1, 1);
        var employee = new Employee("E-X", "Ada", "Exact", "ada@globex.example", hired,
                BigDecimal.ONE, EmploymentStatus.ACTIVE, null);
        assertEquals(117, service.accruedVacationDays(employee, hired.plusMonths(54)));
    }
}
