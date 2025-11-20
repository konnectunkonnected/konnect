# Konnect Backend - Java Spring Boot

Job platform backend for Singapore Workpass holders built with Java Spring Boot, PostgreSQL, and JWT authentication.

## 🚀 Tech Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Security** with JWT
- **Spring Data JPA**
- **PostgreSQL 15+**
- **Maven**
- **Lombok**
- **SpringDoc OpenAPI** (Swagger)

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.8+
- PostgreSQL 15+
- IDE (IntelliJ IDEA recommended)

## 🛠️ Setup Instructions

### 1. Install PostgreSQL

```bash
# Windows (using Chocolatey)
choco install postgresql

# Or download from https://www.postgresql.org/download/windows/
```

### 2. Create Database

```sql
CREATE DATABASE konnect;
CREATE USER konnect_user WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE konnect TO konnect_user;
```

### 3. Configure Application

Create `backend/src/main/resources/application-local.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/konnect
    username: konnect_user
    password: your_password

jwt:
  secret: your-super-secret-key-min-256-bits-change-this-in-production
```

### 4. Build and Run

```bash
cd backend

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run

# Or run with local profile
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

The application will start on `http://localhost:8080`

## 📚 API Documentation

Once the application is running, access the Swagger UI at:

```
http://localhost:8080/swagger-ui.html
```

API Docs JSON:
```
http://localhost:8080/api-docs
```

## 🔑 Authentication

The API uses JWT (JSON Web Tokens) for authentication.

### Register a new user

```bash
POST /api/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe",
  "userType": "JOB_SEEKER",
  "phone": "+6591234567",
  "preferredLanguage": "en"
}
```

### Login

```bash
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

Response:
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "userId": "uuid",
  "email": "user@example.com",
  "userType": "JOB_SEEKER"
}
```

### Using the token

Include the token in the Authorization header:

```bash
Authorization: Bearer <your_access_token>
```

## 📁 Project Structure

```
backend/
├── src/
│   ├── main/
│   │   ├── java/sg/konnect/
│   │   │   ├── config/          # Configuration classes
│   │   │   ├── controller/      # REST controllers
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── entity/          # JPA entities
│   │   │   ├── exception/       # Custom exceptions
│   │   │   ├── repository/      # JPA repositories
│   │   │   ├── security/        # Security & JWT
│   │   │   ├── service/         # Business logic
│   │   │   └── KonnectApplication.java
│   │   └── resources/
│   │       ├── application.yml
│   │       └── application-local.yml
│   └── test/                    # Unit and integration tests
├── pom.xml
└── README.md
```

## 🔐 Security Features

- **JWT Authentication** with access and refresh tokens
- **Password Encryption** using BCrypt
- **Role-Based Access Control** (RBAC)
- **CORS Configuration** for frontend integration
- **Input Validation** using Bean Validation
- **SQL Injection Prevention** via JPA/Hibernate
- **XSS Protection** via Spring Security

## 🗄️ Database Schema

### Main Tables

- **users** - User accounts
- **roles** - User roles (USER, EMPLOYER, ADMIN)
- **job_seeker_profiles** - Job seeker details
- **employer_profiles** - Employer details
- **companies** - Company information
- **jobs** - Job postings
- **applications** - Job applications
- **skills** - Skills catalog
- **user_skills** - User skills mapping
- **job_skills** - Job skills requirements
- **certifications** - User certifications

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=AuthServiceTest

# Run with coverage
mvn clean test jacoco:report
```

## 📦 Building for Production

```bash
# Build JAR file
mvn clean package -DskipTests

# The JAR will be in target/konnect-backend-1.0.0.jar

# Run the JAR
java -jar target/konnect-backend-1.0.0.jar
```

## 🌍 Environment Variables

For production, set these environment variables:

```bash
DB_USERNAME=your_db_user
DB_PASSWORD=your_db_password
JWT_SECRET=your-super-secret-key-min-256-bits
CORS_ORIGINS=https://yourdomain.com
AWS_ACCESS_KEY=your_aws_key
AWS_SECRET_KEY=your_aws_secret
AWS_S3_BUCKET=your-bucket-name
MAIL_USERNAME=your_email
MAIL_PASSWORD=your_email_password
```

## 🔧 Common Issues

### Port 8080 already in use

```bash
# Find process using port 8080
netstat -ano | findstr :8080

# Kill the process
taskkill /PID <process_id> /F
```

### Database connection error

- Ensure PostgreSQL is running
- Check database credentials in application.yml
- Verify database exists

### JWT secret too short

- JWT secret must be at least 256 bits (32 characters)
- Update `jwt.secret` in application.yml

## 📝 API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user
- `POST /api/auth/refresh` - Refresh access token
- `POST /api/auth/logout` - Logout user

### Jobs
- `GET /api/jobs` - Search jobs (public)
- `GET /api/jobs/{id}` - Get job details (public)
- `GET /api/jobs/featured` - Get featured jobs (public)
- `POST /api/jobs` - Create job (auth required)
- `PUT /api/jobs/{id}` - Update job (auth required)
- `DELETE /api/jobs/{id}` - Delete job (auth required)
- `POST /api/jobs/{id}/publish` - Publish job (auth required)

### Applications
- `POST /api/applications` - Apply for job (auth required)
- `GET /api/applications/my-applications` - Get my applications (auth required)
- `GET /api/applications/job/{jobId}` - Get applications for job (employer only)
- `PATCH /api/applications/{id}/status` - Update application status (employer only)
- `POST /api/applications/{id}/withdraw` - Withdraw application (auth required)

## 🚀 Deployment

### Docker

```dockerfile
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/konnect-backend-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

```bash
# Build Docker image
docker build -t konnect-backend .

# Run container
docker run -p 8080:8080 \
  -e DB_USERNAME=postgres \
  -e DB_PASSWORD=password \
  -e JWT_SECRET=your-secret \
  konnect-backend
```

## 📞 Support

For issues or questions:
- Email: dev@konnect.sg
- GitHub Issues: [Create an issue](https://github.com/yourusername/konnect/issues)

## 📄 License

Proprietary - Internal Use Only

