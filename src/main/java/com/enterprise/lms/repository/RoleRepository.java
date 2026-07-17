package com.enterprise.lms.repository;

import com.enterprise.lms.entity.Role;
import com.enterprise.lms.entity.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Role entity database execution.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {
    
    /**
     * Resolves role match by type.
     *
     * @param roleType string identity representing the target role type
     * @return Optional wrapper of matched entity
     */
    Optional<Role> findByRoleType(RoleType roleType);
}
