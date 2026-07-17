package com.enterprise.lms.dto.response;

import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Output data contract carrying employee fields.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeResponse {
    private UUID id;
    private String email;
    private String firstName;
    private String lastName;
    private String role;
    private UUID departmentId;
    private String departmentName;
    private UUID managerId;
    private String managerName;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
