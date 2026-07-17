package com.enterprise.lms.service;

import com.enterprise.lms.dto.request.DepartmentRequest;
import com.enterprise.lms.dto.response.DepartmentResponse;

import java.util.List;
import java.util.UUID;

/**
 * Service interface implementing Department CRUD layers.
 */
public interface DepartmentService {

    DepartmentResponse createDepartment(DepartmentRequest request);

    DepartmentResponse updateDepartment(UUID id, DepartmentRequest request);

    void deleteDepartment(UUID id);

    DepartmentResponse getDepartmentById(UUID id);

    List<DepartmentResponse> getAllDepartments();
}
