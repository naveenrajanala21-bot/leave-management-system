package com.enterprise.lms.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

/**
 * System level authorizations mapping to roles.
 */
@Entity
@Table(name = "roles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "role_type", nullable = false, unique = true, length = 50)
    private RoleType roleType;

    @Column(length = 250)
    private String description;
}
