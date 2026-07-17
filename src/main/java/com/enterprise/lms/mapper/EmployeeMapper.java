package com.enterprise.lms.mapper;

import com.enterprise.lms.entity.Department;
import com.enterprise.lms.entity.Employee;
import com.enterprise.lms.entity.Role;
import com.enterprise.lms.dto.request.EmployeeRequest;
import com.enterprise.lms.dto.response.EmployeeResponse;

/**
 * Utility class mapping Employee data transfers.
 */
public final class EmployeeMapper {

    private EmployeeMapper() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static Employee toEntity(EmployeeRequest request, Role role, Department department, Employee manager) {
        if (request == null) return null;
        return Employee.builder()
                .email(request.getEmail())
                .passwordHash(request.getPassword())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .role(role)
                .department(department)
                .manager(manager)
                .status(request.getStatus())
                .build();
    }

    public static EmployeeResponse toResponse(Employee entity) {
        if (entity == null) return null;
        return EmployeeResponse.builder()
                .id(entity.getId())
                .email(entity.getEmail())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .role(entity.getRole() != null ? entity.getRole().getRoleType().name() : null)
                .departmentId(entity.getDepartment() != null ? entity.getDepartment().getId() : null)
                .departmentName(entity.getDepartment() != null ? entity.getDepartment().getName() : null)
                .managerId(entity.getManager() != null ? entity.getManager().getId() : null)
                .managerName(entity.getManager() != null ? (entity.getManager().getFirstName() + " " + entity.getManager().getLastName()) : null)
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public static void updateEntity(Employee entity, EmployeeRequest request, Role role, Department department, Employee manager) {
        if (entity == null || request == null) return;
        entity.setEmail(request.getEmail());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            entity.setPasswordHash(request.getPassword());
        }
        entity.setFirstName(request.getFirstName());
        entity.setLastName(request.getLastName());
        entity.setRole(role);
        entity.setDepartment(department);
        entity.setManager(manager);
        entity.setStatus(request.getStatus());
    }
}
