package com.globex.workforce.controller;

import com.globex.workforce.dto.LeaveRequestDTO;
import com.globex.workforce.service.LeaveAccrualService;
import com.globex.workforce.service.LeaveService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/leave")
public class LeaveController {

    private final LeaveService leaveService;
    private final LeaveAccrualService leaveAccrualService;

    public LeaveController(LeaveService leaveService, LeaveAccrualService leaveAccrualService) {
        this.leaveService = leaveService;
        this.leaveAccrualService = leaveAccrualService;
    }

    @GetMapping("/pending")
    public List<LeaveRequestDTO> pending() {
        return leaveService.pending();
    }

    @GetMapping("/balance/{employeeId}")
    public int balance(@PathVariable Long employeeId) {
        return leaveAccrualService.refreshBalance(employeeId);
    }
}
