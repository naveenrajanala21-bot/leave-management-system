package com.enterprise.lms.controller;

import com.enterprise.lms.dto.ApiResponse;
import com.enterprise.lms.dto.request.LeaveRequest;
import com.enterprise.lms.dto.response.LeaveResponse;
import com.enterprise.lms.service.LeaveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST API Controller for Leave management functionalities.
 */
@RestController
@RequestMapping("/api/v1/leaves")
@Tag(name = "Leave API", description = "Endpoints for leave requests and approvals")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @PostMapping("/apply")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Apply for a new leave")
    public ResponseEntity<ApiResponse<LeaveResponse>> applyLeave(@Valid @RequestBody LeaveRequest request) {
        LeaveResponse response = leaveService.applyLeave(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<LeaveResponse>builder()
                .success(true)
                .message("Leave applied successfully")
                .data(response)
                .build());
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Approve a leave request")
    public ResponseEntity<ApiResponse<LeaveResponse>> approveLeave(
            @PathVariable UUID id,
            @RequestParam UUID reviewerId,
            @RequestParam(required = false, defaultValue = "Approved") String comment) {
        LeaveResponse response = leaveService.approveLeave(id, reviewerId, comment);
        return ResponseEntity.ok(ApiResponse.<LeaveResponse>builder()
                .success(true)
                .message("Leave approved successfully")
                .data(response)
                .build());
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Reject a leave request")
    public ResponseEntity<ApiResponse<LeaveResponse>> rejectLeave(
            @PathVariable UUID id,
            @RequestParam UUID reviewerId,
            @RequestParam String comment) {
        LeaveResponse response = leaveService.rejectLeave(id, reviewerId, comment);
        return ResponseEntity.ok(ApiResponse.<LeaveResponse>builder()
                .success(true)
                .message("Leave rejected successfully")
                .data(response)
                .build());
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Cancel a leave request")
    public ResponseEntity<ApiResponse<LeaveResponse>> cancelLeave(
            @PathVariable UUID id,
            @RequestParam UUID employeeId) {
        LeaveResponse response = leaveService.cancelLeave(id, employeeId);
        return ResponseEntity.ok(ApiResponse.<LeaveResponse>builder()
                .success(true)
                .message("Leave cancelled successfully")
                .data(response)
                .build());
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Get leave history for an employee")
    public ResponseEntity<ApiResponse<List<LeaveResponse>>> getLeaveHistory(@PathVariable UUID employeeId) {
        List<LeaveResponse> response = leaveService.getLeaveHistoryByEmployee(employeeId);
        return ResponseEntity.ok(ApiResponse.<List<LeaveResponse>>builder()
                .success(true)
                .message("Leave history retrieved successfully")
                .data(response)
                .build());
    }
}
