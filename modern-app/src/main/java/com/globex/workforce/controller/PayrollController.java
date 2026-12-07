package com.globex.workforce.controller;

import com.globex.workforce.dto.PayslipDTO;
import com.globex.workforce.service.PayrollService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payroll")
public class PayrollController {

    private final PayrollService payrollService;

    public PayrollController(PayrollService payrollService) {
        this.payrollService = payrollService;
    }

    @GetMapping("/payslip/{employeeId}")
    public ResponseEntity<PayslipDTO> payslip(@PathVariable Long employeeId) {
        return ResponseEntity.of(payrollService.payslipFor(employeeId));
    }
}
