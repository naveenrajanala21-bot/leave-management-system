package com.enterprise.lms.mapper;

import com.enterprise.lms.entity.Leave;
import com.enterprise.lms.dto.response.LeaveResponse;

/**
 * Utility class mapping Leave data transfers.
 */
public final class LeaveMapper {

    private LeaveMapper() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static LeaveResponse toResponse(Leave entity) {
        if (entity == null) return null;
        return LeaveResponse.builder()
                .id(entity.getId())
                .employeeId(entity.getEmployee() != null ? entity.getEmployee().getId() : null)
                .employeeName(entity.getEmployee() != null ? (entity.getEmployee().getFirstName() + " " + entity.getEmployee().getLastName()) : null)
                .leaveType(entity.getLeaveType() != null ? entity.getLeaveType().name() : null)
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .totalDays(entity.getTotalDays())
                .reason(entity.getReason())
                .status(entity.getStatus() != null ? entity.getStatus().name() : null)
                .comment(entity.getComment())
                .reviewerId(entity.getReviewer() != null ? entity.getReviewer().getId() : null)
                .reviewerName(entity.getReviewer() != null ? (entity.getReviewer().getFirstName() + " " + entity.getReviewer().getLastName()) : null)
                .reviewedAt(entity.getReviewedAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
