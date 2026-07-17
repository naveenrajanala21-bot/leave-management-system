package com.enterprise.lms.repository;

import com.enterprise.lms.entity.Leave;
import com.enterprise.lms.entity.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Repository interface for Leave entity execution.
 */
@Repository
public interface LeaveRepository extends JpaRepository<Leave, UUID> {
    
    /**
     * Resolves leave history for a specific employee.
     */
    List<Leave> findByEmployeeId(UUID employeeId);

    /**
     * Resolves leaves matching status.
     */
    List<Leave> findByStatus(LeaveStatus status);

    /**
     * Finds overlapping leaves for validation.
     */
    @Query("SELECT l FROM Leave l WHERE l.employee.id = :employeeId " +
           "AND l.status != 'CANCELLED' AND l.status != 'REJECTED' " +
           "AND (:startDate <= l.endDate AND :endDate >= l.startDate)")
    List<Leave> findOverlappingLeaves(
            @Param("employeeId") UUID employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
