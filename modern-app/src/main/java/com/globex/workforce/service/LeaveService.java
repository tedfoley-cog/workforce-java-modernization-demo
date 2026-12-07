package com.globex.workforce.service;

import com.globex.workforce.dto.LeaveRequestDTO;
import com.globex.workforce.model.LeaveStatus;
import com.globex.workforce.repository.LeaveRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;

    public LeaveService(LeaveRequestRepository leaveRequestRepository) {
        this.leaveRequestRepository = leaveRequestRepository;
    }

    public List<LeaveRequestDTO> pending() {
        return leaveRequestRepository.findByStatusOrderById(LeaveStatus.PENDING).stream()
                .map(LeaveRequestDTO::from)
                .toList();
    }
}
