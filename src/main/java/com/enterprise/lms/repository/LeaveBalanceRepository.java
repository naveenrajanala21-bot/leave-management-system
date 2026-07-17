package com.enterprise.lms.repository;

import com.enterprise.lms.entity.LeaveBalance;
import com.enterprise.lms.entity.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for LeaveBalance entity execution.
 */
@Repository
public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, UUID> {
    
    /**
     * Resolves all leave balances for a specific employee.
     */
    List<LeaveBalance> findByEmployeeId(UUID employeeId);

    /**
     * Resolves precise leave reserve mapping.
     */
    Optional<LeaveBalance> findByEmployeeIdAndLeaveType(UUID employeeId, LeaveType leaveType);
}
