package com.globex.workforce.controller;

import com.globex.workforce.dto.EmployeeDTO;
import com.globex.workforce.model.Employee;
import com.globex.workforce.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @GetMapping
    public List<EmployeeDTO> list() {
        List<EmployeeDTO> result = new ArrayList<EmployeeDTO>();
        for (Employee e : employeeService.findAllSortedByLastName()) {
            result.add(EmployeeDTO.from(e));
        }
        return result;
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDTO> get(@PathVariable Long id) {
        Employee e = employeeService.findById(id);
        if (e == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(EmployeeDTO.from(e));
    }
}
