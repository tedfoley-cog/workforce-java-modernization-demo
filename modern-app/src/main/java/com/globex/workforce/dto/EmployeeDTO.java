package com.globex.workforce.dto;

import com.globex.workforce.model.Employee;

public record EmployeeDTO(Long id, String employeeNumber, String fullName, String email, String department, String status) {

    public static EmployeeDTO from(Employee e) {
        return new EmployeeDTO(
                e.getId(),
                e.getEmployeeNumber(),
                e.fullName(),
                e.getEmail(),
                e.getDepartment() != null ? e.getDepartment().getName() : null,
                e.getStatus() != null ? e.getStatus().name() : null);
    }
}
