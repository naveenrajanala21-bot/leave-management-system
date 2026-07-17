package com.enterprise.lms.service.impl;

import com.enterprise.lms.dto.request.LoginRequest;
import com.enterprise.lms.dto.request.RegisterRequest;
import com.enterprise.lms.dto.response.LoginResponse;
import com.enterprise.lms.dto.response.RegisterResponse;
import com.enterprise.lms.entity.Department;
import com.enterprise.lms.entity.Employee;
import com.enterprise.lms.entity.Role;
import com.enterprise.lms.entity.RoleType;
import com.enterprise.lms.exception.DuplicateEmployeeException;
import com.enterprise.lms.exception.UnauthorizedException;
import com.enterprise.lms.repository.DepartmentRepository;
import com.enterprise.lms.repository.EmployeeRepository;
import com.enterprise.lms.repository.RoleRepository;
import com.enterprise.lms.security.jwt.JwtService;
import com.enterprise.lms.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of AuthService handling secure login tokens and registration validations.
 */
@Service
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmployeeRepository employeeRepository;
    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(AuthenticationManager authenticationManager,
                           JwtService jwtService,
                           EmployeeRepository employeeRepository,
                           RoleRepository roleRepository,
                           DepartmentRepository departmentRepository,
                           PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.employeeRepository = employeeRepository;
        this.roleRepository = roleRepository;
        this.departmentRepository = departmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        log.info("Authentication request for email: {}", request.getEmail());
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            UserDetails userDetails = (UserDetails) auth.getPrincipal();
            String token = jwtService.generateToken(userDetails);
            
            // Retrieve underlying entity for meta properties
            Employee employee = employeeRepository.findByEmail(request.getEmail()).orElseThrow();
            
            return LoginResponse.builder()
                    .accessToken(token)
                    .expiresIn(jwtService.getExpirationMs())
                    .email(employee.getEmail())
                    .role(employee.getRole().getRoleType().name())
                    .build();
        } catch (AuthenticationException ex) {
            log.error("Authentication failed: {}", ex.getMessage());
            throw new UnauthorizedException("Invalid email or password");
        }
    }

    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        log.info("Registration attempt for email: {}", request.getEmail());
        if (employeeRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateEmployeeException("Email already registered: " + request.getEmail());
        }
        
        // Find default EMPLOYEE role
        Role defaultRole = roleRepository.findByRoleType(RoleType.EMPLOYEE)
                .orElseGet(() -> roleRepository.save(Role.builder().roleType(RoleType.EMPLOYEE).description("Standard Employee").build()));
                
        Department department = null;
        if (request.getDepartmentId() != null) {
            department = departmentRepository.findById(request.getDepartmentId()).orElse(null);
        }

        Employee employee = Employee.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .role(defaultRole)
                .department(department)
                .status("ACTIVE")
                .build();
                
        Employee saved = employeeRepository.save(employee);
        log.info("Successfully registered user with ID: {}", saved.getId());
        
        return RegisterResponse.builder()
                .id(saved.getId())
                .email(saved.getEmail())
                .firstName(saved.getFirstName())
                .lastName(saved.getLastName())
                .role(saved.getRole().getRoleType().name())
                .status(saved.getStatus())
                .message("User registered successfully")
                .build();
    }
}
