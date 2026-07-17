package com.enterprise.lms.dto.response;

import lombok.*;

/**
 * Output data contract returned upon user authentication.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String accessToken;
    @Builder.Default
    private String tokenType = "Bearer";
    private long expiresIn;
    private String email;
    private String role;
}
