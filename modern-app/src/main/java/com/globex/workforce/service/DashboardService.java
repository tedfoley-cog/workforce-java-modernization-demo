package com.globex.workforce.service;

import com.globex.workforce.config.CompanyProperties;
import com.globex.workforce.dto.DashboardView;
import com.globex.workforce.dto.DashboardView.RosterRow;
import com.globex.workforce.dto.DashboardView.Stats;
import com.globex.workforce.model.EmploymentStatus;
import com.globex.workforce.model.LeaveStatus;
import com.globex.workforce.repository.EmployeeRepository;
import com.globex.workforce.repository.LeaveRequestRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final EmployeeRepository employeeRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final CompanyProperties company;

    public DashboardService(EmployeeRepository employeeRepository, LeaveRequestRepository leaveRequestRepository,
                            CompanyProperties company) {
        this.employeeRepository = employeeRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.company = company;
    }

    public DashboardView dashboard() {
        var stats = new Stats(
                employeeRepository.count(),
                employeeRepository.countByStatus(EmploymentStatus.ACTIVE),
                employeeRepository.countByStatus(EmploymentStatus.ON_LEAVE),
                leaveRequestRepository.countByStatus(LeaveStatus.PENDING));
        var roster = employeeRepository.findAll(Sort.by("id")).stream().map(RosterRow::from).toList();
        return new DashboardView(company.name(), company.payrollAdminEmail(), stats, roster);
    }
}
