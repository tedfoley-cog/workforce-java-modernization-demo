package com.globex.workforce.controller;

import com.globex.workforce.model.LeaveRequest;
import com.globex.workforce.model.LeaveStatus;
import com.globex.workforce.repository.LeaveRequestRepository;
import com.globex.workforce.service.LeaveAccrualService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/leave")
public class LeaveController {

    @Autowired
    private LeaveRequestRepository leaveRequestRepository;

    @Autowired
    private LeaveAccrualService leaveAccrualService;

    @GetMapping("/pending")
    public List<LeaveRequest> pending() {
        return leaveRequestRepository.findByStatus(LeaveStatus.PENDING);
    }

    @GetMapping("/balance/{employeeId}")
    public int balance(@PathVariable Long employeeId) {
        return leaveAccrualService.refreshBalance(employeeId).getAccruedLeaveDays();
    }
}
