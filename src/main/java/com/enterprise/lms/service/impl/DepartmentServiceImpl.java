package com.enterprise.lms.service.impl;

import com.enterprise.lms.dto.request.DepartmentRequest;
import com.enterprise.lms.dto.response.DepartmentResponse;
import com.enterprise.lms.entity.Department;
import com.enterprise.lms.exception.DepartmentNotFoundException;
import com.enterprise.lms.exception.DuplicateEmployeeException;
import com.enterprise.lms.mapper.DepartmentMapper;
import com.enterprise.lms.repository.DepartmentRepository;
import com.enterprise.lms.service.DepartmentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of DepartmentService interface.
 */
@Service
@Slf4j
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentServiceImpl(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @Override
    @Transactional
    public DepartmentResponse createDepartment(DepartmentRequest request) {
        log.info("Creating department: {}", request.getName());
        // Check uniqueness
        departmentRepository.findByName(request.getName()).ifPresent(d -> {
            throw new DuplicateEmployeeException("Department '" + request.getName() + "' already exists");
        });
        Department entity = DepartmentMapper.toEntity(request);
        Department saved = departmentRepository.save(entity);
        log.info("Department created with ID: {}", saved.getId());
        return DepartmentMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DepartmentResponse updateDepartment(UUID id, DepartmentRequest request) {
        log.info("Updating department ID: {}", id);
        Department entity = departmentRepository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException("Department not found: " + id));
        // Check name uniqueness if changed
        if (!entity.getName().equalsIgnoreCase(request.getName())) {
            departmentRepository.findByName(request.getName()).ifPresent(d -> {
                throw new DuplicateEmployeeException("Department '" + request.getName() + "' already exists");
            });
        }
        DepartmentMapper.updateEntity(entity, request);
        Department updated = departmentRepository.save(entity);
        return DepartmentMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteDepartment(UUID id) {
        log.info("Deleting department ID: {}", id);
        if (!departmentRepository.existsById(id)) {
            throw new DepartmentNotFoundException("Department not found: " + id);
        }
        departmentRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentResponse getDepartmentById(UUID id) {
        Department entity = departmentRepository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException("Department not found: " + id));
        return DepartmentMapper.toResponse(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAllDepartments() {
        return departmentRepository.findAll().stream()
                .map(DepartmentMapper::toResponse)
                .collect(Collectors.toList());
    }
}
