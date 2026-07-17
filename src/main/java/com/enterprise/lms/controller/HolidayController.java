package com.enterprise.lms.controller;

import com.enterprise.lms.dto.ApiResponse;
import com.enterprise.lms.entity.Holiday;
import com.enterprise.lms.service.HolidayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Controller exposing Holiday management endpoints.
 */
@RestController
@RequestMapping("/api/v1/holidays")
@Tag(name = "Holiday API", description = "Endpoints for managing system holidays")
public class HolidayController {

    private final HolidayService holidayService;

    public HolidayController(HolidayService holidayService) {
        this.holidayService = holidayService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Create a new holiday")
    public ResponseEntity<ApiResponse<Holiday>> createHoliday(
            @RequestParam String name,
            @RequestParam LocalDate date,
            @RequestParam(required = false) String description) {
        Holiday response = holidayService.createHoliday(name, date, description);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<Holiday>builder()
                .success(true)
                .message("Holiday created successfully")
                .data(response)
                .build());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER', 'EMPLOYEE')")
    @Operation(summary = "Get all holidays")
    public ResponseEntity<ApiResponse<List<Holiday>>> getAllHolidays() {
        List<Holiday> response = holidayService.getAllHolidays();
        return ResponseEntity.ok(ApiResponse.<List<Holiday>>builder()
                .success(true)
                .message("Holidays retrieved successfully")
                .data(response)
                .build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Update holiday details")
    public ResponseEntity<ApiResponse<Holiday>> updateHoliday(
            @PathVariable UUID id,
            @RequestParam String name,
            @RequestParam LocalDate date,
            @RequestParam(required = false) String description) {
        Holiday response = holidayService.updateHoliday(id, name, date, description);
        return ResponseEntity.ok(ApiResponse.<Holiday>builder()
                .success(true)
                .message("Holiday updated successfully")
                .data(response)
                .build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Delete a holiday")
    public ResponseEntity<ApiResponse<Void>> deleteHoliday(@PathVariable UUID id) {
        holidayService.deleteHoliday(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Holiday deleted successfully")
                .build());
    }
}
