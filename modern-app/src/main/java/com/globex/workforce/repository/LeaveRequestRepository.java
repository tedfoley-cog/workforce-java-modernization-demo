package com.globex.workforce.repository;

import com.globex.workforce.model.LeaveRequest;
import com.globex.workforce.model.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByStatusOrderById(LeaveStatus status);

    long countByStatus(LeaveStatus status);

    List<LeaveRequest> findByEmployeeId(Long employeeId);
}
