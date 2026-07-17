package com.enterprise.lms.service.impl;

import com.enterprise.lms.dto.request.EmployeeRequest;
import com.enterprise.lms.dto.response.EmployeeResponse;
import com.enterprise.lms.entity.Department;
import com.enterprise.lms.entity.Employee;
import com.enterprise.lms.entity.Role;
import com.enterprise.lms.exception.*;
import com.enterprise.lms.mapper.EmployeeMapper;
import com.enterprise.lms.repository.DepartmentRepository;
import com.enterprise.lms.repository.EmployeeRepository;
import com.enterprise.lms.repository.RoleRepository;
import com.enterprise.lms.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Implementation of EmployeeService with pagination, search, and BCrypt encoding.
 */
@Service
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository,
                               RoleRepository roleRepository,
                               DepartmentRepository departmentRepository,
                               PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.roleRepository = roleRepository;
        this.departmentRepository = departmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        log.info("Creating employee with email: {}", request.getEmail());
        // Unique email check
        employeeRepository.findByEmail(request.getEmail()).ifPresent(e -> {
            throw new DuplicateEmployeeException("Email already registered: " + request.getEmail());
        });
        // Resolve dependencies
        Role role = roleRepository.findById(request.getRoleId())
                .orElseThrow(() -> new RoleNotFoundException("Role not found: " + request.getRoleId()));
        Department department = resolveDepartment(request.getDepartmentId());
        Employee manager = resolveManager(request.getManagerId());
        // Build entity
        Employee entity = EmployeeMapper.toEntity(request, role, department, manager);
        entity.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        Employee saved = employeeRepository.save(entity);
        log.info("Employee created with ID: {}", saved.getId());
        return EmployeeMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public EmployeeResponse updateEmployee(UUID id, EmployeeRequest request) {
        log.info("Updating employee ID: {}", id);
        Employee entity = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found: " + id));
        // Check email uniqueness on change
        if (!entity.getEmail().equalsIgnoreCase(request.getEmail())) {
            employeeRepository.findByEmail(request.getEmail()).ifPresent(e -> {
                throw new DuplicateEmployeeException("Email already in use: " + request.getEmail());
            });
        }
        Role role = roleRepository.findById(request.getRoleId())
                .orElseThrow(() -> new RoleNotFoundException("Role not found: " + request.getRoleId()));
        Department department = resolveDepartment(request.getDepartmentId());
        Employee manager = resolveManager(request.getManagerId());
        // Prevent self-reporting
        if (request.getManagerId() != null && request.getManagerId().equals(id)) {
            throw new InvalidLeaveException("Employee cannot report to themselves");
        }
        EmployeeMapper.updateEntity(entity, request, role, department, manager);
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            entity.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }
        Employee updated = employeeRepository.save(entity);
        return EmployeeMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteEmployee(UUID id) {
        log.info("Deleting employee ID: {}", id);
        if (!employeeRepository.existsById(id)) {
            throw new EmployeeNotFoundException("Employee not found: " + id);
        }
        employeeRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(UUID id) {
        Employee entity = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found: " + id));
        return EmployeeMapper.toResponse(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getAllEmployees(int page, int size, String sortBy, String sortDir, String search) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Employee> employeePage;
        if (search != null && !search.isBlank()) {
            // Manual search + page wrapping
            var results = employeeRepository.searchEmployees(search);
            int start = (int) pageable.getOffset();
            int end = Math.min(start + pageable.getPageSize(), results.size());
            var subList = (start > results.size()) ? java.util.List.<Employee>of() : results.subList(start, end);
            employeePage = new PageImpl<>(subList, pageable, results.size());
        } else {
            employeePage = employeeRepository.findAll(pageable);
        }
        return employeePage.map(EmployeeMapper::toResponse);
    }

    private Department resolveDepartment(UUID departmentId) {
        if (departmentId == null) return null;
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new DepartmentNotFoundException("Department not found: " + departmentId));
    }

    private Employee resolveManager(UUID managerId) {
        if (managerId == null) return null;
        return employeeRepository.findById(managerId)
                .orElseThrow(() -> new EmployeeNotFoundException("Manager not found: " + managerId));
    }
}
