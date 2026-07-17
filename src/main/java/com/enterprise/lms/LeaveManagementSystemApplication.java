package com.enterprise.lms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Enterprise Leave Management System.
 * 
 * The @SpringBootApplication annotation enables:
 * 1. Component Scanning (@ComponentScan): Automatically scans all sub-packages of 'com.enterprise.lms' for Spring-managed Components (Controllers, Services, Repositories, etc.).
 * 2. Auto-Configuration (@EnableAutoConfiguration): Instructs Spring Boot to automatically configure beans based on dependencies present in the classpath (pom.xml).
 * 3. Configuration Class (@Configuration): Marks this class as a source of bean definitions.
 */
@SpringBootApplication
public class LeaveManagementSystemApplication {

    public static void main(String[] args) {
        // Launches the spring container and spins up our Tomcat embedded server
        SpringApplication.run(LeaveManagementSystemApplication.class, args);
    }
}
