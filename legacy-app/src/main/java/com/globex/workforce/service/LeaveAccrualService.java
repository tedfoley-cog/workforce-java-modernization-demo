package com.globex.workforce.service;

import com.globex.workforce.model.Employee;
import com.globex.workforce.repository.EmployeeRepository;
import com.globex.workforce.util.Constants;
import com.globex.workforce.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * Computes vacation accrual based on months of service.
 *
 * <p>Uses field injection ({@code @Autowired} on a private field) and
 * {@link java.util.Date} / Calendar arithmetic — both modernization targets
 * (constructor injection + {@code java.time}).
 */
@Service
public class LeaveAccrualService {

    @Autowired
    private EmployeeRepository employeeRepository;

    /**
     * Accrued vacation days earned as of the given date. No accrual during the
     * initial waiting period; thereafter days accrue pro-rata by month.
     */
    public int accruedVacationDays(Employee employee, Date asOf) {
        int months = DateUtils.monthsOfService(employee.getHireDate(), asOf);
        if (months < Constants.ACCRUAL_WAITING_MONTHS) {
            return 0;
        }
        double perMonth = Constants.ANNUAL_VACATION_DAYS / 12.0;
        return (int) Math.floor(perMonth * months);
    }

    /** Recompute and persist the accrued-leave balance for an employee. */
    public Employee refreshBalance(Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId).orElse(null);
        if (employee == null) {
            return null;
        }
        int earned = accruedVacationDays(employee, new Date());
        employee.setAccruedLeaveDays(earned);
        return employeeRepository.save(employee);
    }
}
