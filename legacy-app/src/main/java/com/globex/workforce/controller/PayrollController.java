package com.globex.workforce.controller;

import com.globex.workforce.dto.PayslipDTO;
import com.globex.workforce.model.Employee;
import com.globex.workforce.repository.EmployeeRepository;
import com.globex.workforce.service.PayrollCalculator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/payroll")
public class PayrollController {

    @Autowired
    private PayrollCalculator payrollCalculator;

    @Autowired
    private EmployeeRepository employeeRepository;

    @GetMapping("/payslip/{employeeId}")
    public ResponseEntity<PayslipDTO> payslip(@PathVariable Long employeeId) {
        Employee e = employeeRepository.findById(employeeId).orElse(null);
        if (e == null) {
            return ResponseEntity.notFound().build();
        }

        BigDecimal salary = e.getAnnualSalary();
        BigDecimal gross = payrollCalculator.grossForPeriod(salary);

        PayslipDTO slip = new PayslipDTO();
        slip.setEmployeeNumber(e.getEmployeeNumber());
        slip.setFullName(e.getFirstName() + " " + e.getLastName());
        slip.setGrossPay(gross);
        slip.setSocialContribution(payrollCalculator.socialContribution(gross));
        slip.setIncomeTax(payrollCalculator.incomeTax(gross));
        slip.setNetPay(payrollCalculator.netForPeriod(salary));
        return ResponseEntity.ok(slip);
    }
}
