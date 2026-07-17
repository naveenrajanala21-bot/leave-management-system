package com.enterprise.lms.dto.response;

import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Output data contract carrying Department attributes.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentResponse {
    private UUID id;
    private String name;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
