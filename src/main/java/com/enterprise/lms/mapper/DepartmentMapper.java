package com.enterprise.lms.mapper;

import com.enterprise.lms.entity.Department;
import com.enterprise.lms.dto.request.DepartmentRequest;
import com.enterprise.lms.dto.response.DepartmentResponse;

/**
 * Utility class mapping Department data transfers.
 */
public final class DepartmentMapper {

    private DepartmentMapper() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static Department toEntity(DepartmentRequest request) {
        if (request == null) return null;
        return Department.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();
    }

    public static DepartmentResponse toResponse(Department entity) {
        if (entity == null) return null;
        return DepartmentResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public static void updateEntity(Department entity, DepartmentRequest request) {
        if (entity == null || request == null) return;
        entity.setName(request.getName());
        entity.setDescription(request.getDescription());
    }
}
