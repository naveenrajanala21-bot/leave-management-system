package com.enterprise.lms.service;

import com.enterprise.lms.entity.Holiday;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Service managing holiday records in the system.
 */
public interface HolidayService {

    Holiday createHoliday(String name, LocalDate date, String description);

    Holiday updateHoliday(UUID id, String name, LocalDate date, String description);

    void deleteHoliday(UUID id);

    List<Holiday> getAllHolidays();
}
