package com.globex.workforce.service;

import com.globex.workforce.dto.PayslipDTO;
import com.globex.workforce.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class PayrollService {

    private final EmployeeRepository employeeRepository;
    private final PayrollCalculator calculator;

    public PayrollService(EmployeeRepository employeeRepository, PayrollCalculator calculator) {
        this.employeeRepository = employeeRepository;
        this.calculator = calculator;
    }

    public Optional<PayslipDTO> payslipFor(Long employeeId) {
        return employeeRepository.findById(employeeId).map(e -> {
            var salary = e.getAnnualSalary();
            var gross = calculator.grossForPeriod(salary);
            return new PayslipDTO(e.getEmployeeNumber(), e.fullName(), gross,
                    calculator.socialContribution(gross), calculator.incomeTax(gross), calculator.netForPeriod(salary));
        });
    }
}
