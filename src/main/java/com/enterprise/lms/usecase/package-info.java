/**
 * UseCase / Application Layer (Core Business Rules).
 * 
 * Under Clean Architecture, this layer contains the application-specific business rules.
 * It coordinates the flow of data to and from the domain entities.
 * 
 * It defines:
 * 1. Input Ports (Inbound Interfaces): Interfaces called by REST Controllers (e.g., LeaveRequestUseCase).
 * 2. Output Ports (Outbound Interfaces/SPIs): Interfaces called by the application to access databases
 *    or external systems (e.g., LeaveRepositoryPort, NotificationPort).
 * 3. Request/Response DTOs: Models used to pass data in and out of the use cases.
 * 
 * Rules for this layer:
 * - It must not depend on database technologies, UI frameworks, or delivery mechanisms directly.
 * - It only depends on the Domain layer.
 */
package com.enterprise.lms.usecase;
