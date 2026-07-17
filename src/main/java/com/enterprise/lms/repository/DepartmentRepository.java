package com.enterprise.lms.repository;

import com.enterprise.lms.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Department entity execution.
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, UUID> {
    
    /**
     * Resolves department match by name.
     */
    Optional<Department> findByName(String name);
}
