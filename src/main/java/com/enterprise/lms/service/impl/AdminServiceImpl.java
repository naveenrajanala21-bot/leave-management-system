package com.enterprise.lms.service.impl;

import com.enterprise.lms.dto.response.DashboardResponse;
import com.enterprise.lms.entity.LeaveStatus;
import com.enterprise.lms.repository.DepartmentRepository;
import com.enterprise.lms.repository.EmployeeRepository;
import com.enterprise.lms.repository.LeaveRepository;
import com.enterprise.lms.service.AdminService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of AdminService providing dashboard statistics.
 */
@Service
@Slf4j
public class AdminServiceImpl implements AdminService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final LeaveRepository leaveRepository;

    public AdminServiceImpl(EmployeeRepository employeeRepository,
                            DepartmentRepository departmentRepository,
                            LeaveRepository leaveRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.leaveRepository = leaveRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse getDashboardStats() {
        log.info("Fetching dashboard statistics");
        return DashboardResponse.builder()
                .totalEmployees(employeeRepository.count())
                .totalDepartments(departmentRepository.count())
                .pendingLeaves(leaveRepository.findByStatus(LeaveStatus.PENDING).size())
                .activeEmployees(employeeRepository.count())
                .build();
    }
}
