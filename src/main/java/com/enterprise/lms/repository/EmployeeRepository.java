package com.enterprise.lms.repository;

import com.enterprise.lms.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Employee entity execution.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID> {
    
    /**
     * Resolves employee profiles matching exact email values.
     */
    Optional<Employee> findByEmail(String email);

    /**
     * Resolves reporting lines matching a given manager ID.
     */
    List<Employee> findByManagerId(UUID managerId);

    /**
     * Query to search employees with search parameter matching email, first name, or last name.
     */
    @Query("SELECT e FROM Employee e WHERE " +
           "LOWER(e.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(e.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(e.lastName) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Employee> searchEmployees(@Param("search") String search);
}
