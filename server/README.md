# Employee Profile Management System

Spring Boot application for managing employee profiles, feedback, and absences with JWT authentication and role-based access control.

## Tech Stack

**Java 17** • **Spring Boot 3.2** • **PostgreSQL 15+** • **JWT Auth** • **Maven**

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+
- PostgreSQL 15+

### Setup

0. **No database:**
   If no database is provided, the app will use an in-memory database.

1. **Create database:**
   ```sql
   CREATE DATABASE employee_profile;
   ```

2. **Configure (optional):**
   ```bash
   export DB_USERNAME=postgres
   export DB_PASSWORD=your_password
   export JWT_SECRET=your-secret-key
   ```

3. **Build & Run:**
   ```bash
   mvn clean install -DskipTests
   mvn spring-boot:run
   ```

Application runs at `http://localhost:8080`

### Default Admin
- **Username:** `admin`
- **Password:** `Admin@123` (⚠️ Change in production!)

## API Documentation

**Swagger UI:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

### Authentication
1. Login via `/api/auth/login` to get JWT token
2. Click "Authorize" in Swagger UI
3. Enter: `Bearer <your-jwt-token>`

## Key Features

- **Authentication:** JWT-based auth with role-based access (EMPLOYEE, MANAGER, COWORKER, ADMIN)
- **Employee Management:** CRUD operations, search, manager-subordinate relationships
- **Feedback System:** Role-based feedback creation and visibility
- **Absence Management:** Request/approve absences with overlap detection
- **Audit Trail:** Automatic tracking of all changes

## Development

```bash
# Run tests
mvn test

# Build for production
mvn clean package -DskipTests
java -jar target/employee-profile-1.0.0.jar --spring.profiles.active=prod
```

## Configuration

JWT and CORS settings in `application.yml`:
- JWT expiration: 24 hours
- Refresh token: 7 days
- See `application-dev.yml` and `application-prod.yml` for environment-specific configs

## Troubleshooting

**Build issues:** `mvn clean install -U`  
**Database:** Check PostgreSQL is running and credentials are correct  
