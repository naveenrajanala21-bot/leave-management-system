/**
 * Infrastructure Layer (Frameworks, Drivers, and Adapters).
 * 
 * Under Clean Architecture, this layer contains all the system adapters, configurations, and concrete tools:
 * 
 * 1. Web / Delivery: REST controllers, global exception handlers, Spring Web annotations.
 * 2. Persistence: JPA @Entity representations, Spring Data JPA Repositories, Database connection adapters.
 * 3. Security: JWT filter chains, OAuth2 configs, user details implementations.
 * 4. Config: Spring configurations (@Configuration beans, OpenAPI configs, Redis configs).
 * 
 * Rules:
 * - This layer contains all external framework code (Spring, JPA, Hibernate).
 * - Code in this layer implements Output Ports (SPIs) defined in the UseCase layer or calls Input Ports.
 */
package com.enterprise.lms.infrastructure;
