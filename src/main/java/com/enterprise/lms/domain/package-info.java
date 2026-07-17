/**
 * Domain Layer (Enterprise Core Business Entities).
 * 
 * Under Clean Architecture, this layer contains the core domain entities, value objects,
 * domain exceptions, and domain services.
 * 
 * Rules for the Domain Layer:
 * 1. Zero dependencies on external frameworks (NO Spring, Hibernate, JPA annotations).
 * 2. It contains the fundamental business rules that are least likely to change.
 * 3. Pure Java objects (POJOs) with encapsulation.
 */
package com.enterprise.lms.domain;
