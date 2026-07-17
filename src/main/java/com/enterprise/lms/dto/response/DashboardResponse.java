package com.enterprise.lms.dto.response;

import lombok.*;

/**
 * Carries metric counts for the administrative dashboard overview.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {
    private long totalEmployees;
    private long totalDepartments;
    private long pendingLeaves;
    private long activeEmployees;
}
