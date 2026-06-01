package com.globex.workforce.controller;

import com.globex.workforce.config.PayrollProperties;
import com.globex.workforce.model.Employee;
import com.globex.workforce.model.EmploymentStatus;
import com.globex.workforce.model.LeaveStatus;
import com.globex.workforce.repository.EmployeeRepository;
import com.globex.workforce.repository.LeaveRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.HashMap;
import java.util.Map;

/**
 * Server-rendered HR dashboard (Thymeleaf). Uses field injection, the XML-wired
 * {@link PayrollProperties} bean, and a raw {@link Map} model — all modernization
 * targets.
 */
@Controller
public class DashboardController {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private LeaveRequestRepository leaveRequestRepository;

    @Autowired
    private PayrollProperties payrollProperties;

    @GetMapping("/dashboard")
    @SuppressWarnings({"unchecked", "rawtypes"})
    public String dashboard(Model model) {
        Map stats = new HashMap();
        stats.put("totalEmployees", employeeRepository.count());
        stats.put("activeEmployees", employeeRepository.findByStatus(EmploymentStatus.ACTIVE).size());
        stats.put("onLeave", employeeRepository.findByStatus(EmploymentStatus.ON_LEAVE).size());
        stats.put("pendingLeave", leaveRequestRepository.findByStatus(LeaveStatus.PENDING).size());

        model.addAttribute("companyName", payrollProperties.getCompanyName());
        model.addAttribute("adminEmail", payrollProperties.getPayrollAdminEmail());
        model.addAttribute("stats", stats);
        model.addAttribute("employees", employeeRepository.findAll());
        return "dashboard";
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }
}
