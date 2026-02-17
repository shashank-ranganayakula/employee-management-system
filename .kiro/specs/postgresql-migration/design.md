# Design Document: PostgreSQL Migration

## Overview

This design outlines the migration strategy from H2 in-memory database to PostgreSQL for the employee management system. The migration involves updating Maven dependencies, modifying configuration files, and ensuring all JPA entities and operations work seamlessly with PostgreSQL. The design maintains backward compatibility with existing REST APIs and JWT authentication while enabling production-ready data persistence.

## Architecture

### Current Architecture
- Spring Boot 3.2.2 application with Spring Data JPA
- H2 in-memory database (jdbc:h2:mem:employeedb)
- JPA entities: Employee and User
- JWT-based authentication using Spring Security
- RESTful API endpoints for employee management

### Target Architecture
- Same Spring Boot application structure
- PostgreSQL database (persistent storage)
- Unchanged JPA entities (database-agnostic)
- Same JWT authentication mechanism
- Same REST API endpoints
- Enhanced configuration for production deployment

### Migration Strategy
The migration follows a configuration-based approach:
1. Add PostgreSQL driver dependency
2. Update datasource configuration
3. Adjust JPA/Hibernate settings for PostgreSQL
4. Test all existing functionality
5. Verify data persistence across restarts

## Components and Interfaces

### 1. Maven Dependencies (pom.xml)

**Changes Required:**
- Add PostgreSQL JDBC driver dependency
- Keep H2 dependency with test scope (for testing purposes)

```xml
<!-- PostgreSQL Database -->
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>

<!-- H2 Database - for testing only -->
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>test</scope>
</dependency>
```

### 2. Application Configuration (application.properties)

**PostgreSQL Configuration:**
```properties
# PostgreSQL Database configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/employeedb
spring.datasource.driverClassName=org.postgresql.Driver
spring.datasource.username=postgres
spring.datasource.password=postgres

# JPA / Hibernate for PostgreSQL
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.properties.hibernate.format_sql=true

# Disable H2 console
spring.h2.console.enabled=false

# Data initialization
spring.sql.init.mode=never
```

**Configuration Properties Explained:**
- `spring.datasource.url`: PostgreSQL connection string (localhost:5432 for local development)
- `spring.datasource.driverClassName`: PostgreSQL JDBC driver
- `spring.jpa.hibernate.ddl-auto=update`: Automatically update schema (safe for development, use validate/none in production)
- `spring.jpa.properties.hibernate.dialect`: PostgreSQL-specific SQL dialect
- `spring.sql.init.mode=never`: Disable automatic data.sql execution (use Flyway/Liquibase for production)

### 3. JPA Entities

**No Changes Required:**
The existing Employee and User entities are database-agnostic and will work with PostgreSQL without modification. JPA annotations (@Entity, @Id, @GeneratedValue, etc.) are portable across databases.

**Employee Entity:**
- Uses @GeneratedValue for auto-increment IDs (works with PostgreSQL sequences)
- Standard JPA annotations are compatible

**User Entity:**
- Uses @GeneratedValue for auto-increment IDs
- Password hashing and JWT logic remain unchanged
- UserDetails implementation is database-agnostic

### 4. Repository Layer

**No Changes Required:**
Spring Data JPA repositories (EmployeeRepository, UserRepository) are database-agnostic. The same repository interfaces work with both H2 and PostgreSQL.

### 5. Service and Controller Layers

**No Changes Required:**
Business logic and REST controllers remain unchanged. The migration is transparent to application layers above the data access layer.

## Data Models

### Employee Table (PostgreSQL)
```sql
CREATE TABLE employee (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    department VARCHAR(255),
    salary DECIMAL(10, 2)
);
```

### User Table (PostgreSQL)
```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL
);
```

**Notes:**
- PostgreSQL uses BIGSERIAL for auto-increment (equivalent to H2's IDENTITY)
- VARCHAR lengths are preserved from JPA annotations
- Constraints (UNIQUE, NOT NULL) are maintained

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*


### Property 1: Employee Retrieval Completeness
*For any* set of employees persisted in PostgreSQL, a GET all employees request should return all persisted employee records.
**Validates: Requirements 4.1**

### Property 2: Employee Retrieval by ID Correctness
*For any* employee ID that exists in PostgreSQL, a GET request for that ID should return the employee with matching ID and all correct field values.
**Validates: Requirements 4.2**

### Property 3: Employee Creation Round-Trip
*For any* valid employee data submitted via POST, the employee should be persisted to PostgreSQL and immediately retrievable via GET with all field values preserved.
**Validates: Requirements 4.3**

### Property 4: Employee Update Persistence
*For any* existing employee and any valid update data submitted via PUT, the updated values should be persisted to PostgreSQL and reflected in subsequent GET requests.
**Validates: Requirements 4.4**

### Property 5: Employee Deletion Completeness
*For any* existing employee ID, a DELETE request should remove the employee from PostgreSQL such that subsequent GET requests for that ID return an error.
**Validates: Requirements 4.5**

### Property 6: Non-Existent Employee Error Handling
*For any* employee ID that does not exist in PostgreSQL, GET, PUT, and DELETE requests should return appropriate error responses (404 Not Found).
**Validates: Requirements 4.6**

### Property 7: User Authentication Against PostgreSQL
*For any* user credentials, authentication should verify the credentials against User_Entity records stored in PostgreSQL and return success only for valid username/password combinations.
**Validates: Requirements 5.1**

### Property 8: JWT Generation for Valid Credentials
*For any* valid user credentials authenticated against PostgreSQL, the system should generate a valid JWT token that can be used for subsequent authenticated requests.
**Validates: Requirements 5.2**

### Property 9: JWT Authorization
*For any* valid JWT token generated by the system, requests including that token should be authorized and processed successfully.
**Validates: Requirements 5.3**

### Property 10: User Persistence Round-Trip
*For any* user created in the system, the user should be persisted to PostgreSQL and retrievable for authentication after creation.
**Validates: Requirements 5.4**

### Property 11: Data Persistence Across Application Restarts
*For any* employee or user records created before an application restart, all records should be retrievable after the application restarts with all field values preserved.
**Validates: Requirements 6.2, 6.4**

## Error Handling

### Database Connection Errors
- **Startup Failure**: If PostgreSQL is unavailable at startup, the application should fail fast with a clear error message indicating database connection failure
- **Connection String Errors**: Invalid connection strings should result in descriptive error messages
- **Authentication Errors**: Invalid PostgreSQL credentials should result in clear authentication failure messages

### Runtime Errors
- **Connection Loss**: If PostgreSQL connection is lost during runtime, operations should fail gracefully with appropriate error responses
- **Transaction Failures**: Failed transactions should roll back and return error responses to clients
- **Constraint Violations**: Database constraint violations (unique, not null, etc.) should be caught and returned as meaningful error messages

### Migration-Specific Errors
- **Schema Mismatch**: If existing PostgreSQL schema doesn't match JPA entities, Hibernate should either update it (ddl-auto=update) or fail with clear error (ddl-auto=validate)
- **Data Type Incompatibilities**: Any data type mismatches between H2 and PostgreSQL should be identified during testing

## Testing Strategy

### Unit Testing Approach
Unit tests will verify specific scenarios and edge cases:
- Configuration validation (PostgreSQL properties are set correctly)
- Schema creation on first startup
- Seed data initialization (if enabled)
- Error handling for missing database
- Specific CRUD operation examples

### Property-Based Testing Approach
Property-based tests will verify universal correctness properties using a property-based testing library (e.g., jqwik for Java):
- Each property test will run a minimum of 100 iterations with randomized inputs
- Tests will generate random employee and user data to verify CRUD operations
- Tests will verify data persistence and retrieval across various data sets
- Each test will be tagged with: **Feature: postgresql-migration, Property N: [property text]**

### Integration Testing
- Full application startup with PostgreSQL
- End-to-end API testing for all employee endpoints
- JWT authentication flow testing
- Application restart testing to verify data persistence

### Test Configuration
- Use Testcontainers to spin up PostgreSQL instances for integration tests
- Keep H2 dependency with test scope for fast unit tests where appropriate
- Use separate test application.properties with test database configuration

### Testing Library Selection
- **jqwik**: Property-based testing library for Java/JUnit 5
- **Testcontainers**: For PostgreSQL integration testing
- **Spring Boot Test**: For application context and REST API testing
- **JUnit 5**: Test framework

## Implementation Notes

### Development Environment Setup
1. Install PostgreSQL locally or use Docker:
   ```bash
   docker run --name postgres-dev -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=employeedb -p 5432:5432 -d postgres:15
   ```

2. Verify PostgreSQL is running:
   ```bash
   psql -h localhost -U postgres -d employeedb
   ```

### Production Considerations
- Use `spring.jpa.hibernate.ddl-auto=validate` or `none` in production
- Implement database migration tools (Flyway or Liquibase) for schema versioning
- Externalize database credentials using environment variables or secrets management
- Use connection pooling (HikariCP is included by default in Spring Boot)
- Configure appropriate connection pool sizes for production load
- Enable SSL for PostgreSQL connections in production

### Rollback Strategy
If issues arise during migration:
1. Revert pom.xml changes (remove PostgreSQL, restore H2 scope)
2. Revert application.properties to H2 configuration
3. Rebuild and restart application
4. All code remains unchanged (database-agnostic)
