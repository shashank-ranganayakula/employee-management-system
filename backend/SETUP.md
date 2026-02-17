# Employee Management System - Backend Setup

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12 or higher (for production)

## Quick Start (Development Mode with H2)

The easiest way to get started is using the development profile with H2 in-memory database:

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

The application will start on `http://localhost:8080` with:
- H2 Console: http://localhost:8080/h2-console
- Swagger UI: http://localhost:8080/swagger

### H2 Console Access
- JDBC URL: `jdbc:h2:mem:employeedb`
- Username: `sa`
- Password: (leave empty)

## Production Setup with PostgreSQL

### 1. Install and Configure PostgreSQL

Install PostgreSQL if not already installed, then create the database:

```sql
CREATE DATABASE employeedb;
```

### 2. Update Credentials (if needed)

Edit `src/main/resources/application-prod.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/employeedb
spring.datasource.username=postgres
spring.datasource.password=your_password
```

### 3. Run with Production Profile

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

## Building the Application

```bash
cd backend
mvn clean install
```

## Running Tests

```bash
mvn test
```

## Profiles

The application supports two profiles:

- `dev` - Uses H2 in-memory database, enables H2 console
- `prod` - Uses PostgreSQL database

## API Documentation

Once running, access Swagger UI at:
- http://localhost:8080/swagger

## Authentication

### Default Admin User
- Username: `admin`
- Password: `admin`

### Login Process

1. POST to `/auth/login` with credentials:
```json
{
  "username": "admin",
  "password": "admin"
}
```

2. Use the returned JWT token in the Authorization header:
```
Authorization: Bearer <your-token>
```

## Available Endpoints

### Authentication
- `POST /auth/login` - Login and get JWT token

### Employees (Requires Authentication)
- `GET /api/employees` - List all employees (USER/ADMIN)
- `GET /api/employees/{id}` - Get employee by ID (USER/ADMIN)
- `POST /api/employees` - Create employee (ADMIN only)
- `PUT /api/employees/{id}` - Update employee (ADMIN only)
- `DELETE /api/employees/{id}` - Delete employee (ADMIN only)

### Departments (Requires Authentication)
- `GET /api/departments` - List all departments (USER/ADMIN)
- `GET /api/departments/{id}` - Get department by ID (USER/ADMIN)
- `POST /api/departments` - Create department (ADMIN only)
- `PUT /api/departments/{id}` - Update department (ADMIN only)
- `DELETE /api/departments/{id}` - Delete department (ADMIN only)

## Database Schema

### Normalized Schema
- **users**: User authentication and authorization
- **departments**: Department information
- **employees**: Employee information with foreign key to departments

### Relationships
- Employee → Department (Many-to-One)
- Department → Employees (One-to-Many)

## Features Implemented

✅ JPA with Hibernate
✅ Normalized database schema
✅ PostgreSQL database support (production)
✅ H2 database support (development)
✅ JWT authentication
✅ Role-based authorization (USER, ADMIN)
✅ RESTful CRUD APIs
✅ Swagger/OpenAPI documentation
✅ Proper entity relationships
✅ Input validation
✅ Security configuration
✅ Profile-based configuration

## Testing CRUD Operations

### 1. Login and Get Token
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin"}'
```

Save the token from the response.

### 2. Create Department
```bash
curl -X POST http://localhost:8080/api/departments \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Marketing","description":"Marketing and communications"}'
```

### 3. Create Employee
```bash
curl -X POST http://localhost:8080/api/employees \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice Brown","email":"alice@example.com","department":{"id":1}}'
```

### 4. Get All Employees
```bash
curl http://localhost:8080/api/employees \
  -H "Authorization: Bearer <token>"
```

### 5. Update Employee
```bash
curl -X PUT http://localhost:8080/api/employees/1 \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"John Updated","email":"john.updated@example.com","department":{"id":2}}'
```

### 6. Delete Employee
```bash
curl -X DELETE http://localhost:8080/api/employees/1 \
  -H "Authorization: Bearer <token>"
```

## Troubleshooting

### PostgreSQL Connection Issues

If you see "Connection refused" errors:
1. Ensure PostgreSQL is installed and running
2. Check PostgreSQL is listening on port 5432
3. Verify database credentials in application-prod.properties
4. Alternatively, use development profile with H2: `mvn spring-boot:run -Dspring-boot.run.profiles=dev`

### Port Already in Use

If port 8080 is already in use, add to application.properties:
```properties
server.port=8081
```

