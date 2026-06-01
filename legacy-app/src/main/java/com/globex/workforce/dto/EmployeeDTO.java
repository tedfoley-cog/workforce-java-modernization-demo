package com.globex.workforce.dto;

import com.globex.workforce.model.Employee;

/**
 * Mutable data-transfer POJO with hand-written getters/setters.
 * Modernization target: a {@code record}.
 */
public class EmployeeDTO {

    private Long id;
    private String employeeNumber;
    private String fullName;
    private String email;
    private String department;
    private String status;

    public static EmployeeDTO from(Employee e) {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setId(e.getId());
        dto.setEmployeeNumber(e.getEmployeeNumber());
        dto.setFullName(e.getFirstName() + " " + e.getLastName());
        dto.setEmail(e.getEmail());
        dto.setDepartment(e.getDepartment() != null ? e.getDepartment().getName() : null);
        dto.setStatus(e.getStatus() != null ? e.getStatus().name() : null);
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
