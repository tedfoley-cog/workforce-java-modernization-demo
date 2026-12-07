package com.globex.workforce.dto;

import com.globex.workforce.model.Employee;
import com.globex.workforce.model.EmploymentStatus;

import java.util.List;

public record DashboardView(String companyName, String adminEmail, Stats stats, List<RosterRow> employees) {

    public record Stats(long totalEmployees, long activeEmployees, long onLeave, long pendingLeave) {
    }

    public record RosterRow(String employeeNumber, String fullName, String department, int accruedLeaveDays,
                            EmploymentStatus status) {

        public static RosterRow from(Employee e) {
            return new RosterRow(e.getEmployeeNumber(), e.fullName(),
                    e.getDepartment() != null ? e.getDepartment().getName() : "—",
                    e.getAccruedLeaveDays(), e.getStatus());
        }
    }
}
