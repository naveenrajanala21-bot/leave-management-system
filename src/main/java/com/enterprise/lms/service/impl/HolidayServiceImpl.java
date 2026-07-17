package com.enterprise.lms.service.impl;

import com.enterprise.lms.entity.Holiday;
import com.enterprise.lms.exception.DepartmentNotFoundException;
import com.enterprise.lms.exception.DuplicateEmployeeException;
import com.enterprise.lms.repository.HolidayRepository;
import com.enterprise.lms.service.HolidayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Implementation of HolidayService interface.
 */
@Service
@Slf4j
public class HolidayServiceImpl implements HolidayService {

    private final HolidayRepository holidayRepository;

    public HolidayServiceImpl(HolidayRepository holidayRepository) {
        this.holidayRepository = holidayRepository;
    }

    @Override
    @Transactional
    public Holiday createHoliday(String name, LocalDate date, String description) {
        log.info("Creating holiday: {} on {}", name, date);
        holidayRepository.findByDate(date).ifPresent(h -> {
            throw new DuplicateEmployeeException("Holiday already exists on: " + date);
        });
        Holiday holiday = Holiday.builder().name(name).date(date).description(description).build();
        return holidayRepository.save(holiday);
    }

    @Override
    @Transactional
    public Holiday updateHoliday(UUID id, String name, LocalDate date, String description) {
        Holiday holiday = holidayRepository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException("Holiday not found: " + id));
        holiday.setName(name);
        holiday.setDate(date);
        holiday.setDescription(description);
        return holidayRepository.save(holiday);
    }

    @Override
    @Transactional
    public void deleteHoliday(UUID id) {
        if (!holidayRepository.existsById(id)) {
            throw new DepartmentNotFoundException("Holiday not found: " + id);
        }
        holidayRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Holiday> getAllHolidays() {
        return holidayRepository.findAll();
    }
}
