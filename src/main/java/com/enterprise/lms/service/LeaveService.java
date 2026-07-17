package com.enterprise.lms.service;

import com.enterprise.lms.dto.request.LeaveRequest;
import com.enterprise.lms.dto.response.LeaveResponse;
import java.util.List;
import java.util.UUID;

/**
 * Service managing leave request states and operations.
 */
public interface LeaveService {

    LeaveResponse applyLeave(LeaveRequest request);

    LeaveResponse approveLeave(UUID id, UUID reviewerId, String comment);

    LeaveResponse rejectLeave(UUID id, UUID reviewerId, String comment);

    LeaveResponse cancelLeave(UUID id, UUID employeeId);

    List<LeaveResponse> getLeaveHistoryByEmployee(UUID employeeId);
}
