package com.globex.workforce.repository;

import com.globex.workforce.model.Employee;
import com.globex.workforce.model.EmploymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findByStatus(EmploymentStatus status);

    long countByStatus(EmploymentStatus status);

    long countByDepartmentCodeAndStatus(String departmentCode, EmploymentStatus status);
}
