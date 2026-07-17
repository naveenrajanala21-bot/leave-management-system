package com.enterprise.lms.service;

import com.enterprise.lms.dto.request.EmployeeRequest;
import com.enterprise.lms.dto.response.EmployeeResponse;
import org.springframework.data.domain.Page;

import java.util.UUID;

/**
 * Technical service interface managing employee profiles and search indices.
 */
public interface EmployeeService {

    EmployeeResponse createEmployee(EmployeeRequest request);

    EmployeeResponse updateEmployee(UUID id, EmployeeRequest request);

    void deleteEmployee(UUID id);

    EmployeeResponse getEmployeeById(UUID id);

    Page<EmployeeResponse> getAllEmployees(int page, int size, String sortBy, String sortDir, String search);
}
