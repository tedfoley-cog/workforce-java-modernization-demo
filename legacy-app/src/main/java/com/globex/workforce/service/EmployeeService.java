package com.globex.workforce.service;

import com.globex.workforce.model.Employee;
import com.globex.workforce.model.EmploymentStatus;
import com.globex.workforce.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Read/query operations over employees.
 *
 * <p>Demonstrates several legacy idioms targeted by the modernization: field
 * injection, an anonymous {@link Comparator} inner class (vs. a lambda /
 * {@code Comparator.comparing}), and a verbose imperative filter loop (vs. the
 * Streams API).
 */
@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    public List<Employee> findAllSortedByLastName() {
        List<Employee> employees = employeeRepository.findAll();
        Collections.sort(employees, new Comparator<Employee>() {
            @Override
            public int compare(Employee a, Employee b) {
                return a.getLastName().compareToIgnoreCase(b.getLastName());
            }
        });
        return employees;
    }

    public List<Employee> findActive() {
        return employeeRepository.findByStatus(EmploymentStatus.ACTIVE);
    }

    public Employee findById(Long id) {
        return employeeRepository.findById(id).orElse(null);
    }

    /** Count of active employees in a department, computed with a classic loop. */
    public int countActiveInDepartment(String departmentCode) {
        int count = 0;
        for (Employee e : employeeRepository.findByDepartmentCode(departmentCode)) {
            if (e.getStatus() == EmploymentStatus.ACTIVE) {
                count++;
            }
        }
        return count;
    }
}
