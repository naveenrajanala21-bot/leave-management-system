package com.enterprise.lms.repository;

import com.enterprise.lms.entity.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Holiday entity execution.
 */
@Repository
public interface HolidayRepository extends JpaRepository<Holiday, UUID> {
    
    /**
     * Resolves holiday details matching a precise date value.
     */
    Optional<Holiday> findByDate(LocalDate date);

    /**
     * Resolves all holidays configured within a specific range.
     */
    List<Holiday> findByDateBetween(LocalDate start, LocalDate end);
}
