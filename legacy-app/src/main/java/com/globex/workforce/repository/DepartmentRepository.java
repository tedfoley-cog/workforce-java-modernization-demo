package com.globex.workforce.repository;

import com.globex.workforce.model.Department;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    Department findByCode(String code);
}
