package com.globex.workforce.service;

import com.globex.workforce.model.Employee;
import com.globex.workforce.model.EmploymentStatus;
import com.globex.workforce.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class EmployeeService {

    private static final Comparator<Employee> BY_LAST_NAME =
            Comparator.comparing(Employee::getLastName, String.CASE_INSENSITIVE_ORDER);

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<Employee> findAllSortedByLastName() {
        return employeeRepository.findAll().stream().sorted(BY_LAST_NAME).toList();
    }

    public List<Employee> findActive() {
        return employeeRepository.findByStatus(EmploymentStatus.ACTIVE);
    }

    public Optional<Employee> findById(Long id) {
        return employeeRepository.findById(id);
    }

    public long countActiveInDepartment(String departmentCode) {
        return employeeRepository.countByDepartmentCodeAndStatus(departmentCode, EmploymentStatus.ACTIVE);
    }
}
