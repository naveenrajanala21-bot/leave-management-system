package com.enterprise.lms;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Baseline test to verify that the Application Context starts up successfully.
 * 
 * The @SpringBootTest annotation tells Spring Boot to search for the main configuration class (@SpringBootApplication)
 * and use it to start the Spring Application Context for unit and integration tests.
 */
@SpringBootTest
class LeaveManagementSystemApplicationTests {

    @Test
    void contextLoads() {
        // Assertions are checked implicitly - if the context fails to start, this test will fail.
    }
}
