# System Design Specification: Enterprise Leave Management System (LMS)

This document maps the architectural blueprint, API definition, physical schema design, and modular structuring of the **Enterprise Leave Management System (LMS)** built with Java 21, Spring Boot 3.x, and Clean Architecture principles.

---

## 1. Business Requirements

*   **Automated Leave Accounting:** Eliminate error-prone manual spreadsheets by automating allocation, accruals, carry-forwards, and draw-downs of different leave types.
*   **Operational Continuity:** Enforce organizational controls to prevent concurrent leave approvals within the same department, guaranteeing minimum operational staffing levels.
*   **Regulatory & Organizational Compliance:** Audit and track all historical changes in leave balances, approvals, cancellations, and administrative adjustments to fulfill local labor laws.
*   **Accrual Rules Consistency:** Handle diverse leave policies (prorated monthly accruals, yearly allotments, carry-over caps, expiries) dynamically based on employee contract types.

---

## 2. Functional Requirements

### Employee Self-Service Module
*   View real-time leave balances across available categories (Annual, Sick, Casual, etc.).
*   Draft, submit, and cancel pending leave requests.
*   Attach optional descriptions/reasons (or medical certificates for sick leaves).
*   View historical request logs and status updates (Pending, Approved, Rejected, Cancelled).

### Manager Approval Module
*   Access a unified Dashboard presenting pending requests from subordinates.
*   Approve, reject, or request clarification with comments.
*   Access a "Team Calendar View" showing upcoming approved leaves to ensure adequate resource coverage.

### Administration Panel
*   Provision user profiles, assign roles (Admin, Manager, Employee), and construct department hierarchies.
*   Define, update, and toggle global leave policies, leave limits, and carry-over limits.
*   Manually adjust (credit/debit) individual leave balances for adjustments (audit tracked).
*   Review comprehensive system-wide audit logs showing critical adjustments.

---

## 3. Non-Functional Requirements

*   **Security (Access Control):** Strict Role-Based Access Control (RBAC). Data transfer must occur over TLS (HTTPS). Sensitive fields (passwords) must use salted hashing.
*   **Performance:** Rest API latency must be $<200\text{ms}$ for read queries and $<500\text{ms}$ for complex mutations (like date overlapping evaluations).
*   **Auditability:** Standardize non-repudiation logs. A leave balance can only be changed by:
    1. An approved leave request.
    2. An audit-logged administrator balance adjustment.
    3. An automated policy cron executor.
*   **Availability & Concurrency:** Implement locking mechanisms (optimistic or pessimistic) to handle concurrent leave requests for the same date range by the same user.
*   **Testability:** Target $\ge 85\%$ test coverage across usecases and domain components.

---

## 4. User Roles & Privileges

| Privilege | Employee | Manager | Administrator |
| :--- | :---: | :---: | :---: |
| Authenticate / View Own Balances & Requests | ✅ | ✅ | ✅ |
| Submit / Cancel Personal Leave Requests | ✅ | ✅ | ✅ |
| View Team Coverage (Subordinates / Peer Calendar) | ❌ | ✅ | ✅ |
| Approve / Reject Subordinate Requests | ❌ | ✅ | ✅ |
| Manage System Users & Department Hierarchies | ❌ | ❌ | ✅ |
| Configure Leave Policies / Types | ❌ | ❌ | ✅ |
| Overwrite Balance / Manual Adjustments | ❌ | ❌ | ✅ |
| View Global System Audit Logs | ❌ | ❌ | ✅ |

---

## 5. Module Diagram & Service Decomposition

The system is decomposed into five distinct operational boundaries:

```
+-----------------------------------------------------------------+
|                    LEAVE MANAGEMENT SYSTEM                      |
+-----------------------------------------------------------------+
        |                    |                    |
        v                    v                    v
+---------------+    +---------------+    +---------------+
|  Auth/Profile |    | Policy Engine |    | Leave Request |
|   - Roles     |    |   - Rules     |    |   - Validate  |
|   - Org Chart |    |   - Accruals  |    |   - State     |
+---------------+    +---------------+    +---------------+
        |                    |
        v                    v
+---------------+    +---------------+
| Audit Logs    |    | Notifications |
|   - Record    |    |   - Send SMTP |
|   - Track     |    |   - Async     |
+---------------+    +---------------+
```

---

## 6. Use Cases

### UC-1: Apply for Leave
*   **Actor:** Employee (includes Managers & Admins for personal leaves).
*   **Pre-conditions:** Employee profile is Active; Request date is in future; Requested leave type balance is $\ge$ requested days.
*   **Main Flow:**
    1. Employee selects leave type, start date, and end date.
    2. System calculates net work days (excluding national holidays/weekends).
    3. System check: validates whether balance is sufficient and checks for overlapping requests.
    4. If valid, changes request status to `PENDING` and decrements *reserved* balance.
    5. Dispatches asynchronous email notification to Manager.
*   **Post-conditions:** Leave request created; Personal balance locked; Notification dispatched.

### UC-2: Approve/Reject Leave Request
*   **Actor:** Manager.
*   **Pre-conditions:** Designated employee submitted a request; Request status is `PENDING`.
*   **Main Flow:**
    1. Manager reviews request details and comments.
    2. Manager submits decision (Approve/Reject) with optional reviewer comments.
    3. If Approved: Status changes to `APPROVED`, and reserve balance is committed as used.
    4. If Rejected: Status changes to `REJECTED`, and reserve balance is credited back to active balance.
    5. Dispatches asynchronous email notification to Employee.

### UC-3: Modify Leave Policy
*   **Actor:** Administrator.
*   **Pre-conditions:** Admin holds active session.
*   **Main Flow:**
    1. Admin reviews current policy definitions.
    2. Updates properties: Yearly allocation, max carry-over, or accrual rate.
    3. Saves policy.
*   **Post-conditions:** System updates policy database. New adjustments apply in subsequent accrual schedules.

---

## 7. Database Tables (PostgreSQL Schema Draft)

To support transactional integrity, auditability, and relational consistency, the following 3NF schema is designed:

### 1. `departments`
*Stores organizational business units.*
*   `id` (`UUID`, PK)
*   `name` (`VARCHAR(100)`, Unique, Not Null)
*   `description` (`TEXT`)
*   `created_at` (`TIMESTAMP`, Not Null)

### 2. `users`
*Stores user configurations, hashing keys, and organizational roles.*
*   `id` (`UUID`, PK)
*   `email` (`VARCHAR(150)`, Unique, Not Null, Index)
*   `password_hash` (`VARCHAR(255)`, Not Null)
*   `first_name` (`VARCHAR(50)`, Not Null)
*   `last_name` (`VARCHAR(50)`, Not Null)
*   `role` (`VARCHAR(20)`, Not Null) -- values: 'EMPLOYEE', 'MANAGER', 'ADMIN'
*   `manager_id` (`UUID`, FK -> `users.id`, Nullable)
*   `department_id` (`UUID`, FK -> `departments.id`, Nullable)
*   `status` (`VARCHAR(20)`, Not Null) -- values: 'ACTIVE', 'INACTIVE'
*   `created_at` (`TIMESTAMP`, Not Null)
*   `updated_at` (`TIMESTAMP`, Not Null)

### 3. `leave_policies`
*Configures dynamic rules for different leave categories.*
*   `id` (`UUID`, PK)
*   `leave_type` (`VARCHAR(30)`, Unique, Not Null) -- values: 'ANNUAL', 'SICK', 'CASUAL', 'MATERNITY'
*   `annual_allowance` (`INTEGER`, Not Null)
*   `max_carry_forward` (`INTEGER`, Not Null)
*   `requires_approval` (`BOOLEAN`, Default: true)
*   `created_at` (`TIMESTAMP`, Not Null)
*   `updated_at` (`TIMESTAMP`, Not Null)

### 4. `leave_balances`
*Houses the allocation balances per employee.*
*   `id` (`UUID`, PK)
*   `user_id` (`UUID`, FK -> `users.id`, Base index)
*   `leave_policy_id` (`UUID`, FK -> `leave_policies.id`)
*   `allocated_days` (`NUMERIC(5,2)`, Not Null) -- Accrued + Initial allocation
*   `used_days` (`NUMERIC(5,2)`, Not Null, Default: 0)
*   `pending_days` (`NUMERIC(5,2)`, Not Null, Default: 0) -- Locked in pending requests
*   *Unique Constraint:* `(user_id, leave_policy_id)` to prevent dual ledger rows.
*   `updated_at` (`TIMESTAMP`, Not Null)

### 5. `leave_requests`
*Saves transaction detail parameters of leave events.*
*   `id` (`UUID`, PK)
*   `user_id` (`UUID`, FK -> `users.id`, Index)
*   `leave_policy_id` (`UUID`, FK -> `leave_policies.id`)
*   `start_date` (`DATE`, Not Null)
*   `end_date` (`DATE`, Not Null)
*   `total_days` (`NUMERIC(5,2)`, Not Null)
*   `reason` (`TEXT`)
*   `status` (`VARCHAR(20)`, Not Null) -- values: 'PENDING', 'APPROVED', 'REJECTED', 'CANCELLED'
*   `comment` (`TEXT`)
*   `reviewer_id` (`UUID`, FK -> `users.id`, Nullable)
*   `reviewed_at` (`TIMESTAMP`, Nullable)
*   `created_at` (`TIMESTAMP`, Not Null)
*   `updated_at` (`TIMESTAMP`, Not Null)

### 6. `audit_logs`
*Immunizable log system documenting ledger mutations.*
*   `id` (`UUID`, PK)
*   `action_type` (`VARCHAR(50)`, Not Null) -- 'BALANCE_CREDIT', 'BALANCE_DEBIT', 'POLICY_UPDATE', 'LEAVE_OVERRIDE'
*   `performed_by` (`UUID`, FK -> `users.id`)
*   `target_user` (`UUID`, FK -> `users.id`, Nullable)
*   `description` (`TEXT`, Not Null)
*   `ip_address` (`VARCHAR(45)`)
*   `created_at` (`TIMESTAMP`, Not Null)

---

## 8. ER Diagram (ASCII Format)

```
+------------------+          +------------------+
|   departments    |          |   leave_policies |
+------------------+          +------------------+
| PK  id (UUID)    |<-----+   | PK  id (UUID)    |<---------+
|     name         |      |   |     leave_type   |          |
|     description  |      |   |     allowance    |          |
+------------------+      |   +------------------+          |
                          |                                 |
                          |                                 |
+------------------+      |                                 |
|      users       |      |                                 |
+------------------+      |                                 |
| PK  id (UUID)    |      |                                 |
| FK  dept_id (UUID)------+                                 |
| FK  mgr_id (UUID) -+                                      |
|     email        | | (Self-Ref:                           |
|     pass_hash    | |  1 Manager -> * Employees)           |
|     role         | |                                      |
|     status       |<+                                      |
+------------------+                                        |
    |          |                                            |
    | 1        | 1                                          |
    |          +--------------------------+                 |
    |                                     |                 |
    v *                                   v *               |
+------------------+          +------------------+          |
|  leave_balances  |          |  leave_requests  |          |
+------------------+          +------------------+          |
| PK  id (UUID)    |          | PK  id (UUID)    |          |
| FK  user_id(UUID)|          | FK  user_id(UUID)|          |
| FK  policy_id(UUID)-------->| FK  policy_id(UUID)---------+
|     allocated    |          | FK  rev_id(UUID) | (Reviews relationship)
|     used         |          |     start_date   |
|     pending      |          |     end_date     |
+------------------+          |     status       |
                              +------------------+
                                       |
                                       v * (Tracked by)
                              +------------------+
                              |    audit_logs    |
                              +------------------+
                              | PK  id (UUID)    |
                              |     action_type  |
                              | FK  perf_by(UUID)|
                              |     description  |
                              +------------------+
```

---

## 9. API List (REST Endpoints Contract)

### Authentication & Profiles
*   `POST /api/v1/auth/login` -> Authenticates credentials, returns JWT. (Public)
*   `POST /api/v1/auth/register` -> Registry entry (Admin setup). (Admin)
*   `GET /api/v1/users/me` -> Fetch logged-in user profile, role, configuration. (Authenticated)
*   `GET /api/v1/users/subordinates` -> Fetch subordinates information. (Manager/Admin)

### Leave Configuration (Admin Operations)
*   `GET /api/v1/policies` -> List active leave policy configurations. (Authenticated)
*   `POST /api/v1/policies` -> Create new leave policy type. (Admin)
*   `PUT /api/v1/policies/{id}` -> Edit limit parameters. (Admin)

### Personal Leave Balances & Requests (Employee Operations)
*   `GET /api/v1/leaves/balances` -> Fetch list of personal balances. (Authenticated)
*   `GET /api/v1/leaves/requests` -> Pages of personal leave requests. (Authenticated)
*   `POST /api/v1/leaves/requests` -> Submit new leave request. (Authenticated)
*   `POST /api/v1/leaves/requests/{id}/cancel` -> Cancel user's pending request. (Authenticated)

### Manager Actions
*   `GET /api/v1/manager/requests` -> View pending leave requests from team. (Manager)
*   `POST /api/v1/manager/requests/{id}/approve` -> Approve request. (Manager)
*   `POST /api/v1/manager/requests/{id}/reject` -> Reject request. (Manager)
*   `GET /api/v1/manager/calendar` -> Fetch dashboard calendar of team leaves. (Manager)

### System Adjustments (Admin Only)
*   `POST /api/v1/admin/balances/adjust` -> Override individual leave ledger. (Admin)
*   `GET /api/v1/admin/audit-logs` -> Query action entries. (Admin)

---

## 10. Clean Architecture Package & Module Structure

```
com.enterprise.lms
 │
 ├── domain                     <-- Enterprise Business Core
 │    ├── model                 <-- Pure Domain Entities (User, LeaveRequest, Policy)
 │    └── exception             <-- Domain Specific Exceptions (InsufficientBalanceException)
 │
 ├── usecase                    <-- Application Services & Port Abstractions
 │    ├── port                  <-- Hexagonal Ports
 │    │    ├── in               <-- Inbound Ports (Interfaces called by Web Adapters)
 │    │    └── out              <-- Outbound Ports/SPIs (Interfaces implemented by Infra Adapters)
 │    ├── dto                   <-- Input/Output Data Transfer Objects
 │    └── service               <-- Implementation of Inbound Ports (Contains business orchestrations)
 │
 └── infrastructure             <-- Concrete Technical Details (Frameworks, Drivers)
      ├── web                   <-- REST Controllers & Global Web Configuration
      ├── persistence           <-- Relational DB Entities, Repositories, DB Adapters
      ├── security              <-- Auth Controllers, Filter Chains, JWT Utilities
      └── config                <-- Spring-level Dependency Declarations (@Configuration)
```

---

## 11. Request & Execution Flow Details

For a user requesting a leave (`POST /api/v1/leaves/requests`), data circulates across boundaries:

```
[Client App]
   │
   │  HTTPS POST Payload (JSON DTO)
   ▼
[Web Controller Adapter] (infrastructure.web)
   │  - Unpacks HTTP request parameters
   │  - Runs validation checks (@Valid, @NotNull annotations)
   │  - Maps Web DTO to UseCase Request Model DTO
   ▼
[Inbound Port Interface] (usecase.port.in.ApplyLeaveUseCase)
   │  - Contract defining usecase entrance boundaries
   ▼
[Service Logic Layer] (usecase.service.ApplyLeaveService)
   │  - Coordinates enterprise rules
   │  - Loads records via Outbound Port interfaces (e.g., LoadUserPort, LoadLeaveBalancePort)
   │  - Checks overlapping dates and policy limits
   │  - Executes domain math updates on Domain Entities (domain.model.LeaveRequest)
   │  - Persists domain state changes calling Outbound Ports (e.g., SaveLeaveRequestPort)
   ▼
[Outbound Port Implements] (usecase.port.out.SaveLeaveRequestPort)
   │  - Implemented by Database Persistence Adapter
   ▼
[Persistence Adapter] (infrastructure.persistence)
   │  - Maps clean Domain Entity objects to relational JPA @Entity representation
   ▼
[JPA Repository / DB] (infrastructure.persistence.JpaLeaveRequestRepository -> PostgreSQL)
```

---

## 12. Exception Handling Strategy

### 1. Separation of Concerns
*   **Domain & Use Cases:** Throw custom unchecked business exceptions (e.g., `InsufficientBalanceException`, `LeaveOverlappingException`, `EntityNotFoundException`) representing violations of domain invariants. These extensions are pure Java and not decorated with Spring framework attributes.
*   **Infrastructure:** Catch frameworks or low-level failures (e.g., Spring Security's `BadCredentialsException`, validation `MethodArgumentNotValidException`, SQL integrity constraints).

### 2. Standardized Global Exception Handling
*   An infrastructure controller advice Class annotated with `@RestControllerAdvice` intercepts all exceptions.
*   Converts exception types into standard **RFC 7807 (Problem Details)** JSON formats.

#### RFC 7807 Error Payload Structure:
```json
{
  "type": "https://api.lms.com/errors/insufficient-balance",
  "title": "Insufficient Leave Balance",
  "status": 422,
  "detail": "Requested 5 days of Annual leave, but remaining balance is only 3 days.",
  "timestamp": "2026-07-17T10:14:35Z",
  "errorCode": "LMS-BAL-004",
  "invalidParams": [
    {
      "name": "requestedDays",
      "reason": "Exceeds remaining allowance of 3."
    }
  ]
}
```

---

## 13. Logging Strategy

*   **Technology Stack:** SLF4J (Simple Logging Facade for Java) backed by Logback (packaged natively inside Spring Boot starter libraries).
*   **Audit vs Diagnostic Logging:**
    *   *Diagnostic Log (File/Console):* Standard debugging tracks for engineers.
        *   `INFO`: High-level lifecycle indicators (e.g., System startup complete, policy altered by user [uuid]).
        *   `WARN`: Non-fatal issues (e.g., Input validation failures, rejected logins).
        *   `ERROR`: System level failures (e.g., Email server connection lost, DB access failures).
    *   *Transactional Audit Database Log:* Immutable records stored in database `audit_logs` table (refer to schema) containing structural columns tracking identity actions.
*   **Correlator Pattern (MDC):** Employs Mapped Diagnostic Context (MDC) filter to generate a unique `trace_id` for every incoming HTTP request. This ID is prefixed on console/file log lines, allowing tracing of a single request thread across multiple layers.

---

## 14. Validation Strategy

Validation operates as a dual-filter:

### 1. Syntactic Validation (Web Controller Boundary)
*   **Objective:** Eliminate structurally malformed requests immediately before running business code.
*   **Implementation:** Use standard JSR-380 validation annotations directly on incoming Request DTOs:
    *   `@NotBlank` on string reason or comments fields.
    *   `@NotNull` on target identifiers or date fields.
    *   `@FutureOrPresent` on leave date periods.
    *   `@Email` on registry profiles.
*   Triggered in REST Controller parameters via `@Valid` modifier.

### 2. Semantic & Logical Validation (Business Core / Service Layer)
*   **Objective:** Enforce logic laws and system states.
*   **Implementation:** Executed inside the domain service using pure Java constructs. Examples:
    *   Validating that `startDate` precedes or equals `endDate`.
    *   Querying persistence adaptors to verify the user has no pre-existing `APPROVED` or `PENDING` request on overlap windows.
    *   Evaluating mathematical bounds against live allocations blockages.

---

## 15. Security Architecture (High Level)

A stateless security paradigm with Spring Security 6 and JSON Web Tokens (JWT):

```
[Request] ---> [CorsFilter] ---> [JwtAuthenticationFilter] ---> [MethodSecurity] ---> [Controller]
                     |                      |                         |
                     v                      v                         v
               Allows Origin          Parses Header,           Validates Role
               Allowed Params          Loads Context            (ROLE_MANAGER)
```

1.  **Transport Security:** HTTPS transport channels encrypt traffic over TLS.
2.  **Stateless Session Protocol:** Disable server-side session allocation states (`SessionCreationPolicy.STATELESS`).
3.  **Token Processing Context:**
    *   A custom security component (`JwtAuthenticationFilter`) registers in Spring Security's filter chain.
    *   Inspects HTTP `Authorization` request headers. Unpacks Bearer token format.
    *   Validates JWT signature configuration key and validates expiry limits.
    *   Extracts User claims, registers an active `UsernamePasswordAuthenticationToken` referencing identity authorities (e.g., `ROLE_EMPLOYEE`, `ROLE_MANAGER`, `ROLE_ADMIN`) into Spring's thread-local `SecurityContext`.
4.  **Authorization Safeguards:**
    *   Restricts URL endpoints globally matching patterns inside security configurations (e.g., `/api/v1/admin/**` mapped to `hasRole('ADMIN')`).
    *   Utilizes Method Annotation Security (`@PreAuthorize("hasRole('MANAGER')")`) inside the controller or port boundaries to safeguard fine-grained resource processes.

---

## 16. Detailed Code File Mappings in Clean Architecture

The following directories represent the targets we will progressively generate inside our project:

```
c:\Users\ADMIN\Desktop\projects\leave-management-system
├── docs/
│   └── system_design_specification.md                        <-- Document file
│
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/enterprise/lms/
    │   │       │
    │   │       ├── domain/                                    <-- No external frameworks
    │   │       │   ├── model/
    │   │       │   │   ├── User.java
    │   │       │   │   ├── LeaveRequest.java
    │   │       │   │   ├── LeaveBalance.java
    │   │       │   │   └── LeavePolicy.java
    │   │       │   └── exception/
    │   │       │       ├── DomainException.java
    │   │       │       ├── InsufficientBalanceException.java
    │   │       │       └── OverlappingLeaveException.java
    │   │       │
    │   │       ├── usecase/                                   <-- Input/Output boundaries
    │   │       │   ├── port/
    │   │       │   │   ├── in/
    │   │       │   │   │   ├── ApplyLeaveUseCase.java
    │   │       │   │   │   └── ReviewLeaveUseCase.java
    │   │       │   │   └── out/
    │   │       │   │       ├── LoadUserPort.java
    │   │       │   │       ├── SaveLeaveRequestPort.java
    │   │       │   │       └── LoadLeaveBalancePort.java
    │   │       │   ├── dto/
    │   │       │   │   ├── ApplyLeaveRequest.java
    │   │       │   │   ├── LeaveRequestResponse.java
    │   │       │   │   └── ReviewLeaveRequest.java
    │   │       │   └── service/
    │   │       │       ├── ApplyLeaveService.java
    │   │       │       └── ReviewLeaveService.java
    │   │       │
    │   │       └── infrastructure/                            <-- Technical targets
    │   │           ├── web/
    │   │           │   ├── controller/
    │   │           │   │   └── LeaveController.java
    │   │           │   ├── dto/
    │   │           │   └── exception/
    │   │           │       └── GlobalExceptionHandler.java
    │   │           ├── persistence/
    │   │           │   ├── entity/
    │   │           │   │   ├── UserJpaEntity.java
    │   │           │   │   └── LeaveRequestJpaEntity.java
    │   │           │   ├── repository/
    │   │           │   │   ├── JpaUserRepository.java
    │   │           │   │   └── JpaLeaveRequestRepository.java
    │   │           │   └── adapter/
    │   │           │       └── LeavePersistenceAdapter.java
    │   │           ├── security/
    │   │           │   ├── config/
    │   │           │   │   └── SecurityConfig.java
    │   │           │   ├── filter/
    │   │           │   │   └── JwtAuthenticationFilter.java
    │   │           │   └── util/
    │   │           │       └── JwtTokenUtil.java
    │   │           └── config/
    │   │               └── BeanConfiguration.java
    │   │
    │   └── resources/
    │       ├── application.properties
    │       └── db/
    │           └── migration/ (Optional for Liquibase/Flyway later)
    │
    └── test/
        └── java/
            └── com/enterprise/lms/
                ├── domain/                                    <-- Domain Invariants Unit tests
                ├── usecase/                                   <-- Core Mock-assisted Service tests
                └── infrastructure/                            <-- Controller Slice and SQL integration tests
```
