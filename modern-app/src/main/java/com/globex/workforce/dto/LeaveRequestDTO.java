package com.globex.workforce.dto;

import com.globex.workforce.model.Department;
import com.globex.workforce.model.Employee;
import com.globex.workforce.model.EmploymentStatus;
import com.globex.workforce.model.LeaveRequest;
import com.globex.workforce.model.LeaveStatus;
import com.globex.workforce.model.LeaveType;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * API view of a leave request. The legacy controller serialized the JPA entity graph
 * directly; this record pins the same JSON contract without exposing entities.
 */
public record LeaveRequestDTO(Long id, EmployeeView employee, LeaveType leaveType, LocalDate startDate,
                              LocalDate endDate, LeaveStatus status) {

    public static LeaveRequestDTO from(LeaveRequest r) {
        return new LeaveRequestDTO(r.getId(), EmployeeView.from(r.getEmployee()), r.getLeaveType(),
                r.getStartDate(), r.getEndDate(), r.getStatus());
    }

    public record EmployeeView(Long id, String employeeNumber, String firstName, String lastName, String email,
                               LocalDate hireDate, BigDecimal annualSalary, EmploymentStatus status,
                               int accruedLeaveDays, DepartmentView department) {

        static EmployeeView from(Employee e) {
            return new EmployeeView(e.getId(), e.getEmployeeNumber(), e.getFirstName(), e.getLastName(), e.getEmail(),
                    e.getHireDate(), e.getAnnualSalary(), e.getStatus(), e.getAccruedLeaveDays(),
                    DepartmentView.from(e.getDepartment()));
        }
    }

    public record DepartmentView(Long id, String code, String name, String costCenter) {

        static DepartmentView from(Department d) {
            return d == null ? null : new DepartmentView(d.getId(), d.getCode(), d.getName(), d.getCostCenter());
        }
    }
}
