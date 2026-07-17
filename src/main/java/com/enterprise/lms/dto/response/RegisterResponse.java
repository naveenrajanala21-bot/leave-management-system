package com.enterprise.lms.dto.response;

import lombok.*;
import java.util.UUID;

/**
 * Output data contract returned upon registration.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterResponse {
    private UUID id;
    private String email;
    private String firstName;
    private String lastName;
    private String role;
    private String status;
    private String message;
}
