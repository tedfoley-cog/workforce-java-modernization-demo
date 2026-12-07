package com.globex.workforce.service;

import com.globex.workforce.config.LeaveProperties;
import com.globex.workforce.model.Employee;
import com.globex.workforce.repository.EmployeeRepository;
import com.globex.workforce.support.ServiceTenure;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;

@Service
public class LeaveAccrualService {

    private final EmployeeRepository employeeRepository;
    private final LeaveProperties leaveProperties;
    private final Clock clock;

    public LeaveAccrualService(EmployeeRepository employeeRepository, LeaveProperties leaveProperties, Clock clock) {
        this.employeeRepository = employeeRepository;
        this.leaveProperties = leaveProperties;
        this.clock = clock;
    }

    /**
     * Accrued vacation days earned as of the given date. No accrual during the
     * initial waiting period; thereafter days accrue pro-rata by month.
     */
    public int accruedVacationDays(Employee employee, LocalDate asOf) {
        int months = ServiceTenure.monthsOfService(employee.getHireDate(), asOf);
        if (months < leaveProperties.accrualWaitingMonths()) {
            return 0;
        }
        double perMonth = leaveProperties.annualVacationDays() / 12.0;
        return (int) Math.floor(perMonth * months);
    }

    /** Recompute and persist the accrued-leave balance for an employee; returns the new balance. */
    @Transactional
    public int refreshBalance(Long employeeId) {
        var employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId));
        employee.setAccruedLeaveDays(accruedVacationDays(employee, LocalDate.now(clock)));
        return employee.getAccruedLeaveDays();
    }
}
