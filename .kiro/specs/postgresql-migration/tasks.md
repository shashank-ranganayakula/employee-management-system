# Implementation Plan: PostgreSQL Migration

## Overview

This implementation plan guides the migration from H2 in-memory database to PostgreSQL for the employee management system. The approach is incremental: first update dependencies and configuration, then verify all functionality works with PostgreSQL, and finally add comprehensive tests to ensure correctness.

## Tasks

- [ ] 1. Update Maven dependencies for PostgreSQL
  - Add PostgreSQL JDBC driver dependency to pom.xml
  - Change H2 dependency scope to 'test' to keep it available for testing
  - Verify the project builds successfully with new dependencies
  - _Requirements: 1.1, 1.2, 1.3_

- [ ] 2. Configure PostgreSQL datasource in application.properties
  - Update spring.datasource.url to PostgreSQL connection string (jdbc:postgresql://localhost:5432/employeedb)
  - Update spring.datasource.driverClassName to org.postgresql.Driver
  - Set spring.datasource.username and password for PostgreSQL
  - Configure Hibernate dialect for PostgreSQL (org.hibernate.dialect.PostgreSQLDialect)
  - Change spring.jpa.hibernate.ddl-auto to 'update' for automatic schema management
  - Disable H2 console (spring.h2.console.enabled=false)
  - Set spring.sql.init.mode to 'never' to disable automatic data.sql execution
  - _Requirements: 2.1, 2.2, 2.3, 2.4, 3.1_

- [ ] 3. Verify application startup with PostgreSQL
  - Start PostgreSQL database (locally or via Docker)
  - Start the Spring Boot application
  - Verify successful database connection in application logs
  - Verify Employee and User tables are created in PostgreSQL
  - Check that all columns and constraints match JPA entity definitions
  - _Requirements: 2.5, 3.2, 3.3, 3.4, 3.5_

- [ ] 4. Test Employee CRUD operations with PostgreSQL
  - [ ] 4.1 Test creating employees via POST endpoint
    - Send POST requests with various employee data
    - Verify employees are persisted to PostgreSQL
    - Verify created employees can be retrieved via GET
    - _Requirements: 4.3_
  
  - [ ] 4.2 Test retrieving all employees via GET endpoint
    - Create multiple employees
    - Verify GET /employees returns all created employees
    - _Requirements: 4.1_
  
  - [ ] 4.3 Test retrieving employee by ID via GET endpoint
    - Create an employee and note its ID
    - Verify GET /employees/{id} returns the correct employee
    - Test with non-existent ID and verify 404 error response
    - _Requirements: 4.2, 4.6_
  
  - [ ] 4.4 Test updating employees via PUT endpoint
    - Create an employee
    - Send PUT request with updated data
    - Verify changes are persisted in PostgreSQL
    - Verify GET returns updated values
    - _Requirements: 4.4_
  
  - [ ] 4.5 Test deleting employees via DELETE endpoint
    - Create an employee
    - Send DELETE request
    - Verify employee is removed from PostgreSQL
    - Verify subsequent GET returns 404
    - _Requirements: 4.5_

- [ ] 5. Test JWT authentication with PostgreSQL
  - [ ] 5.1 Test user authentication against PostgreSQL
    - Create a user in PostgreSQL (via data initialization or API)
    - Send authentication request with valid credentials
    - Verify JWT token is generated
    - _Requirements: 5.1, 5.2_
  
  - [ ] 5.2 Test authenticated requests with JWT
    - Obtain a valid JWT token
    - Make authenticated requests to protected endpoints
    - Verify requests are authorized and processed
    - _Requirements: 5.3_
  
  - [ ] 5.3 Test user persistence in PostgreSQL
    - Create users via the system
    - Verify users are persisted to PostgreSQL
    - Verify users can authenticate after creation
    - _Requirements: 5.4_

- [ ] 6. Test data persistence across application restarts
  - Create several employee records
  - Create user records
  - Stop the Spring Boot application
  - Restart the application
  - Verify all employee records are still present and retrievable
  - Verify all user records are still present and can authenticate
  - Verify all field values are preserved correctly
  - _Requirements: 6.2, 6.4, 6.5_

- [ ] 7. Checkpoint - Ensure all manual tests pass
  - Ensure all tests pass, ask the user if questions arise.

- [ ]* 8. Add property-based tests for Employee CRUD operations
  - [ ]* 8.1 Write property test for employee retrieval completeness
    - **Property 1: Employee Retrieval Completeness**
    - **Validates: Requirements 4.1**
    - Use jqwik to generate random sets of employees
    - Persist employees to test database
    - Verify GET all returns all persisted employees
    - Tag: **Feature: postgresql-migration, Property 1: Employee Retrieval Completeness**
  
  - [ ]* 8.2 Write property test for employee retrieval by ID
    - **Property 2: Employee Retrieval by ID Correctness**
    - **Validates: Requirements 4.2**
    - Generate random employee data
    - Persist and retrieve by ID
    - Verify all fields match
    - Tag: **Feature: postgresql-migration, Property 2: Employee Retrieval by ID Correctness**
  
  - [ ]* 8.3 Write property test for employee creation round-trip
    - **Property 3: Employee Creation Round-Trip**
    - **Validates: Requirements 4.3**
    - Generate random employee data
    - POST to create, then GET to retrieve
    - Verify all fields are preserved
    - Tag: **Feature: postgresql-migration, Property 3: Employee Creation Round-Trip**
  
  - [ ]* 8.4 Write property test for employee update persistence
    - **Property 4: Employee Update Persistence**
    - **Validates: Requirements 4.4**
    - Generate random employee and random updates
    - Create, update via PUT, then retrieve
    - Verify updated values are persisted
    - Tag: **Feature: postgresql-migration, Property 4: Employee Update Persistence**
  
  - [ ]* 8.5 Write property test for employee deletion
    - **Property 5: Employee Deletion Completeness**
    - **Validates: Requirements 4.5**
    - Generate random employee
    - Create, delete, then verify GET returns 404
    - Tag: **Feature: postgresql-migration, Property 5: Employee Deletion Completeness**
  
  - [ ]* 8.6 Write property test for non-existent employee errors
    - **Property 6: Non-Existent Employee Error Handling**
    - **Validates: Requirements 4.6**
    - Generate random non-existent IDs
    - Verify GET, PUT, DELETE return 404
    - Tag: **Feature: postgresql-migration, Property 6: Non-Existent Employee Error Handling**

- [ ]* 9. Add property-based tests for JWT authentication
  - [ ]* 9.1 Write property test for user authentication
    - **Property 7: User Authentication Against PostgreSQL**
    - **Validates: Requirements 5.1**
    - Generate random user credentials
    - Test authentication with valid and invalid credentials
    - Verify only valid credentials succeed
    - Tag: **Feature: postgresql-migration, Property 7: User Authentication Against PostgreSQL**
  
  - [ ]* 9.2 Write property test for JWT generation
    - **Property 8: JWT Generation for Valid Credentials**
    - **Validates: Requirements 5.2**
    - Generate random valid user credentials
    - Verify JWT token is generated for all valid authentications
    - Tag: **Feature: postgresql-migration, Property 8: JWT Generation for Valid Credentials**
  
  - [ ]* 9.3 Write property test for JWT authorization
    - **Property 9: JWT Authorization**
    - **Validates: Requirements 5.3**
    - Generate valid JWT tokens
    - Verify all requests with valid tokens are authorized
    - Tag: **Feature: postgresql-migration, Property 9: JWT Authorization**
  
  - [ ]* 9.4 Write property test for user persistence
    - **Property 10: User Persistence Round-Trip**
    - **Validates: Requirements 5.4**
    - Generate random user data
    - Create user, then authenticate
    - Verify user is retrievable and can authenticate
    - Tag: **Feature: postgresql-migration, Property 10: User Persistence Round-Trip**

- [ ]* 10. Add integration test for data persistence across restarts
  - **Property 11: Data Persistence Across Application Restarts**
  - **Validates: Requirements 6.2, 6.4**
  - Use Testcontainers to manage PostgreSQL lifecycle
  - Create employees and users
  - Restart application context
  - Verify all data is still present and correct
  - Tag: **Feature: postgresql-migration, Property 11: Data Persistence Across Application Restarts**

- [ ]* 11. Add unit tests for error handling
  - Test database connection failure scenarios
  - Test invalid configuration scenarios
  - Test constraint violation handling
  - Verify appropriate error messages are returned
  - _Requirements: 2.6_

- [ ] 12. Final checkpoint - Ensure all tests pass
  - Run all unit tests
  - Run all property-based tests (minimum 100 iterations each)
  - Run all integration tests
  - Verify application works end-to-end with PostgreSQL
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster migration
- Property-based tests use jqwik library with minimum 100 iterations per test
- Use Testcontainers for PostgreSQL integration testing
- Manual testing (tasks 3-6) validates core functionality before adding automated tests
- Each property test references a specific correctness property from the design document
- For production deployment, consider using Flyway or Liquibase for schema versioning
- Remember to externalize database credentials for production environments
