package com.enterprise.lms.service.impl;

import com.enterprise.lms.dto.request.LeaveRequest;
import com.enterprise.lms.dto.response.LeaveResponse;
import com.enterprise.lms.entity.*;
import com.enterprise.lms.exception.*;
import com.enterprise.lms.mapper.LeaveMapper;
import com.enterprise.lms.repository.*;
import com.enterprise.lms.service.LeaveService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of LeaveService with workday calculation and overlap prevention.
 */
@Service
@Slf4j
public class LeaveServiceImpl implements LeaveService {

    private final LeaveRepository leaveRepository;
    private final EmployeeRepository employeeRepository;
    private final HolidayRepository holidayRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;

    public LeaveServiceImpl(LeaveRepository leaveRepository,
                            EmployeeRepository employeeRepository,
                            HolidayRepository holidayRepository,
                            LeaveBalanceRepository leaveBalanceRepository) {
        this.leaveRepository = leaveRepository;
        this.employeeRepository = employeeRepository;
        this.holidayRepository = holidayRepository;
        this.leaveBalanceRepository = leaveBalanceRepository;
    }

    @Override
    @Transactional
    public LeaveResponse applyLeave(LeaveRequest request) {
        log.info("Applying leave for employee: {}", request.getEmployeeId());
        // Validate dates
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new InvalidLeaveException("End date must be after or equal to start date");
        }
        // Resolve employee
        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found: " + request.getEmployeeId()));
        // Check overlapping leaves
        List<Leave> overlapping = leaveRepository.findOverlappingLeaves(
                request.getEmployeeId(), request.getStartDate(), request.getEndDate());
        if (!overlapping.isEmpty()) {
            throw new InvalidLeaveException("Overlapping leave request exists for the given dates");
        }
        // Calculate working days
        double totalDays = calculateWorkDays(request.getStartDate(), request.getEndDate());
        if (totalDays <= 0) {
            throw new InvalidLeaveException("No working days in the selected period");
        }
        // Verify balance (skip for LOSS_OF_PAY)
        if (request.getLeaveType() != LeaveType.LOSS_OF_PAY) {
            LeaveBalance balance = leaveBalanceRepository
                    .findByEmployeeIdAndLeaveType(request.getEmployeeId(), request.getLeaveType())
                    .orElseThrow(() -> new InvalidLeaveException("No leave balance found for type: " + request.getLeaveType()));
            if (balance.getAvailableDays() < totalDays) {
                throw new InvalidLeaveException("Insufficient leave balance. Available: " + balance.getAvailableDays());
            }
        }
        // Build and save
        Leave leave = Leave.builder()
                .employee(employee)
                .leaveType(request.getLeaveType())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .totalDays(totalDays)
                .reason(request.getReason())
                .status(LeaveStatus.PENDING)
                .build();
        Leave saved = leaveRepository.save(leave);
        log.info("Leave applied with ID: {}", saved.getId());
        return LeaveMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public LeaveResponse approveLeave(UUID id, UUID reviewerId, String comment) {
        log.info("Approving leave ID: {}", id);
        Leave leave = findPendingLeave(id);
        Employee reviewer = employeeRepository.findById(reviewerId)
                .orElseThrow(() -> new EmployeeNotFoundException("Reviewer not found: " + reviewerId));
        leave.setStatus(LeaveStatus.APPROVED);
        leave.setReviewer(reviewer);
        leave.setComment(comment);
        leave.setReviewedAt(LocalDateTime.now());
        // Deduct balance
        if (leave.getLeaveType() != LeaveType.LOSS_OF_PAY) {
            LeaveBalance balance = leaveBalanceRepository
                    .findByEmployeeIdAndLeaveType(leave.getEmployee().getId(), leave.getLeaveType())
                    .orElse(null);
            if (balance != null) {
                balance.setUsedDays(balance.getUsedDays() + leave.getTotalDays());
                leaveBalanceRepository.save(balance);
            }
        }
        Leave updated = leaveRepository.save(leave);
        return LeaveMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public LeaveResponse rejectLeave(UUID id, UUID reviewerId, String comment) {
        log.info("Rejecting leave ID: {}", id);
        Leave leave = findPendingLeave(id);
        Employee reviewer = employeeRepository.findById(reviewerId)
                .orElseThrow(() -> new EmployeeNotFoundException("Reviewer not found: " + reviewerId));
        leave.setStatus(LeaveStatus.REJECTED);
        leave.setReviewer(reviewer);
        leave.setComment(comment);
        leave.setReviewedAt(LocalDateTime.now());
        Leave updated = leaveRepository.save(leave);
        return LeaveMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public LeaveResponse cancelLeave(UUID id, UUID employeeId) {
        log.info("Cancelling leave ID: {}", id);
        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new LeaveNotFoundException("Leave not found: " + id));
        if (!leave.getEmployee().getId().equals(employeeId)) {
            throw new InvalidLeaveException("Only the applicant can cancel their own leave");
        }
        if (leave.getStatus() == LeaveStatus.CANCELLED) {
            throw new InvalidLeaveException("Leave is already cancelled");
        }
        // If approved, restore balance
        if (leave.getStatus() == LeaveStatus.APPROVED && leave.getLeaveType() != LeaveType.LOSS_OF_PAY) {
            LeaveBalance balance = leaveBalanceRepository
                    .findByEmployeeIdAndLeaveType(employeeId, leave.getLeaveType()).orElse(null);
            if (balance != null) {
                balance.setUsedDays(balance.getUsedDays() - leave.getTotalDays());
                leaveBalanceRepository.save(balance);
            }
        }
        leave.setStatus(LeaveStatus.CANCELLED);
        Leave updated = leaveRepository.save(leave);
        return LeaveMapper.toResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaveResponse> getLeaveHistoryByEmployee(UUID employeeId) {
        if (!employeeRepository.existsById(employeeId)) {
            throw new EmployeeNotFoundException("Employee not found: " + employeeId);
        }
        return leaveRepository.findByEmployeeId(employeeId).stream()
                .map(LeaveMapper::toResponse)
                .collect(Collectors.toList());
    }

    private Leave findPendingLeave(UUID id) {
        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new LeaveNotFoundException("Leave not found: " + id));
        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new InvalidLeaveException("Only PENDING leaves can be actioned. Current: " + leave.getStatus());
        }
        return leave;
    }

    private double calculateWorkDays(LocalDate start, LocalDate end) {
        Set<LocalDate> holidays = holidayRepository.findByDateBetween(start, end).stream()
                .map(Holiday::getDate).collect(Collectors.toSet());
        double count = 0;
        LocalDate current = start;
        while (!current.isAfter(end)) {
            DayOfWeek dow = current.getDayOfWeek();
            if (dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY && !holidays.contains(current)) {
                count++;
            }
            current = current.plusDays(1);
        }
        return count;
    }
}
