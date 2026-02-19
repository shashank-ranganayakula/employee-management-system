# Employee Management System

A full-stack employee management application with authentication, audit logging, and role-based access control.

## 📋 Features

- **User Management** - Create, read, update, and delete user accounts
- **Employee Directory** - Manage employee information and profiles
- **Department Management** - Organize employees by departments
- **Authentication** - JWT-based authentication with secure login/register
- **Audit Logging** - Track all user actions and system changes
- **Swagger Documentation** - Interactive API documentation
- **Responsive UI** - Modern React-based user interface with TypeScript

## 🏗️ Architecture

This is a monorepo containing:

```
employee-mgmt/
├── backend/          # Spring Boot REST API (Java 17)
└── frontend-app/     # React TypeScript Frontend (Vite)
```

## 🔧 Tech Stack

### Backend
- **Framework**: Spring Boot 3.2.2
- **Language**: Java 17
- **Database**: SQL Server / H2 (development)
- **Authentication**: JWT (JSON Web Tokens)
- **ORM**: JPA/Hibernate
- **Documentation**: Swagger/OpenAPI
- **Build Tool**: Maven

### Frontend
- **Framework**: React 18.2
- **Language**: TypeScript 5.3
- **Build Tool**: Vite 5.0
- **HTTP Client**: Axios
- **Routing**: React Router 6.20
- **Styling**: CSS

## 📦 Prerequisites

- Java 17 or higher
- Node.js 18+ and npm/yarn
- SQL Server 2019+ or H2 Database (included for development)
- Maven 3.6+ (included with wrapper)

## 🚀 Getting Started

### Backend Setup

1. Navigate to the backend directory:
```bash
cd backend
```

2. Configure the database connection in `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=employee_db
spring.datasource.username=sa
spring.datasource.password=your_password
```

3. Update the JWT secret in `application.properties` (⚠️ Important for production):
```properties
app.jwt.secret=your-very-long-256bit-secret-key
app.jwt.expiration-ms=3600000  # 1 hour in milliseconds
```

4. Build and run the backend:
```bash
./mvnw clean install
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`

### Frontend Setup

1. Navigate to the frontend directory:
```bash
cd frontend-app
```

2. Install dependencies:
```bash
npm install
```

3. Start the development server:
```bash
npm run dev
```

The application will be available at `http://localhost:5173`

4. Build for production:
```bash
npm run build
npm run preview
```

## 📚 API Documentation

Once the backend is running, access the interactive Swagger UI at:
```
http://localhost:8080/swagger
```

## 📁 Project Structure

### Backend
```
backend/
├── src/main/java/com/example/employee_mgmt/
│   ├── EmployeeMgmtApplication.java          # Application entry point
│   ├── config/                               # Configuration classes
│   │   ├── JwtAuthenticationFilter.java
│   │   ├── JwtService.java
│   │   ├── SecurityConfig.java
│   │   ├── SwaggerConfig.java
│   │   └── WebConfig.java
│   ├── controller/                           # REST Controllers
│   │   ├── AuthController.java
│   │   ├── EmployeeController.java
│   │   ├── DepartmentController.java
│   │   ├── UserController.java
│   │   └── AuditLogController.java
│   ├── entity/                               # JPA Entities
│   ├── repository/                           # Data Access Layer
│   ├── service/                              # Business Logic Layer
│   └── exception/                            # Custom Exceptions
└── src/main/resources/
    ├── application.properties                # Common configuration
    ├── application-dev.properties            # Development configuration
    ├── application-prod.properties           # Production configuration
    └── data.sql                              # Initial data
```

### Frontend
```
frontend-app/
├── src/
│   ├── App.tsx                               # Main App component
│   ├── main.tsx                              # Entry point
│   ├── components/                           # Reusable components
│   │   ├── Layout.tsx
│   │   ├── EmployeeForm.tsx
│   │   └── DepartmentForm.tsx
│   ├── pages/                                # Page components
│   │   ├── Dashboard.tsx
│   │   ├── Login.tsx
│   │   ├── Register.tsx
│   │   ├── Employees.tsx
│   │   ├── Departments.tsx
│   │   ├── Users.tsx
│   │   └── AuditLogs.tsx
│   ├── services/
│   │   └── api.ts                            # API client (Axios)
│   ├── styles/                               # CSS stylesheets
│   └── types/
│       └── index.ts                          # TypeScript types
```

## 🔐 Security

- **JWT Authentication**: Secure token-based authentication
- **CORS Configuration**: Configured to support frontend requests
- **Password Security**: Validation and secure storage best practices
- **Audit Logging**: Track all user actions for compliance

⚠️ **Important**: Before deploying to production:
1. Change the JWT secret to a strong, random value (at least 256 bits)
2. Configure appropriate CORS origins
3. Use environment-specific properties files

## 📝 Configuration Profiles

The application supports multiple configuration profiles:

- **dev** (default): Uses H2 in-memory database
- **prod**: Uses SQL Server database

To run with a specific profile:
```bash
# Backend
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=prod"
```

## 🧪 Testing

### Backend Tests
```bash
cd backend
./mvnw test
```

### Frontend Tests
```bash
cd frontend-app
npm test
```

## 🤝 API Endpoints

### Authentication
- `POST /api/auth/register` - Register a new user
- `POST /api/auth/login` - Login user
- `POST /api/auth/logout` - Logout user

### Employees
- `GET /api/employees` - List all employees
- `GET /api/employees/{id}` - Get employee details
- `POST /api/employees` - Create new employee
- `PUT /api/employees/{id}` - Update employee
- `DELETE /api/employees/{id}` - Delete employee

### Departments
- `GET /api/departments` - List all departments
- `POST /api/departments` - Create department
- `PUT /api/departments/{id}` - Update department
- `DELETE /api/departments/{id}` - Delete department

### Users
- `GET /api/users` - List all users
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user

### Audit Logs
- `GET /api/audit-logs` - Get audit logs
- `GET /api/audit-logs?userId={userId}` - Filter by user

See Swagger documentation for complete details: `http://localhost:8080/swagger`

## 📋 Environment Variables

### Backend
Create `application-local.properties` for local development:
```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=create-drop
spring.h2.console.enabled=true

app.jwt.secret=local-test-secret-key-change-in-production
app.jwt.expiration-ms=3600000
```

### Frontend
Configure API base URL in `src/services/api.ts`:
```typescript
const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080';
```

## 📦 Deployment

### Backend (Docker)
```dockerfile
FROM openjdk:17-slim
COPY backend/target/employee-mgmt-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

### Frontend (Static hosting)
```bash
cd frontend-app
npm run build
# Deploy the 'dist' folder to your static hosting service
```

## 🐛 Troubleshooting

### Backend issues
- Ensure Java 17 is installed: `java -version`
- Clear Maven cache: `./mvnw clean`
- Check database connection in properties file

### Frontend issues
- Clear node_modules: `rm -rf node_modules && npm install`
- Clear Vite cache: `rm -rf node_modules/.vite`
- Check Node.js version: `node -v` (requires 18+)

## 📚 Learning Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [React Documentation](https://react.dev)
- [JWT Authentication](https://jwt.io)
- [REST API Best Practices](https://restfulapi.net/)

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 👥 Contributors

Contributions are welcome! Please follow these steps:
1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📞 Support

For issues and questions, please open an issue in the repository.

---

**Last Updated**: February 19, 2026  
**Version**: 1.0.0
