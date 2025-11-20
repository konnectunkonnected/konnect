# API Design Specification

## API Design Principles

1. **RESTful**: Follow REST conventions
2. **Versioned**: API versioning in URL (`/api/v1/`)
3. **Consistent**: Consistent naming and response formats
4. **Secure**: Authentication required for protected endpoints
5. **Documented**: OpenAPI/Swagger documentation
6. **Rate Limited**: Prevent abuse
7. **Paginated**: Large result sets paginated
8. **Filtered**: Support filtering, sorting, searching

## Base URL

- **Development**: `http://localhost:3000/api/v1`
- **Staging**: `https://staging-api.konnect.sg/api/v1`
- **Production**: `https://api.konnect.sg/api/v1`

## Authentication

### JWT Token Authentication

**Headers**:
```
Authorization: Bearer <access_token>
```

**Token Expiry**:
- Access Token: 15 minutes
- Refresh Token: 7 days

### Endpoints

#### Register
```http
POST /api/v1/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePass123!",
  "phone": "+6591234567",
  "userType": "job_seeker", // or "employer"
  "firstName": "John",
  "lastName": "Doe"
}

Response 201:
{
  "success": true,
  "data": {
    "user": {
      "id": "uuid",
      "email": "user@example.com",
      "userType": "job_seeker",
      "firstName": "John",
      "lastName": "Doe"
    },
    "tokens": {
      "accessToken": "jwt_token",
      "refreshToken": "refresh_token"
    }
  }
}
```

#### Login
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePass123!"
}

Response 200:
{
  "success": true,
  "data": {
    "user": { ... },
    "tokens": { ... }
  }
}
```

#### Refresh Token
```http
POST /api/v1/auth/refresh
Content-Type: application/json

{
  "refreshToken": "refresh_token"
}

Response 200:
{
  "success": true,
  "data": {
    "accessToken": "new_jwt_token",
    "refreshToken": "new_refresh_token"
  }
}
```

#### Logout
```http
POST /api/v1/auth/logout
Authorization: Bearer <access_token>

Response 200:
{
  "success": true,
  "message": "Logged out successfully"
}
```

---

## User Management

### Get Current User
```http
GET /api/v1/users/me
Authorization: Bearer <access_token>

Response 200:
{
  "success": true,
  "data": {
    "id": "uuid",
    "email": "user@example.com",
    "userType": "job_seeker",
    "firstName": "John",
    "lastName": "Doe",
    "profilePhotoUrl": "https://...",
    "isVerified": true,
    "createdAt": "2024-01-01T00:00:00Z"
  }
}
```

### Update User Profile
```http
PUT /api/v1/users/me
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+6591234567",
  "preferredLanguage": "en"
}

Response 200:
{
  "success": true,
  "data": { ... }
}
```

### Get Job Seeker Profile
```http
GET /api/v1/users/me/job-seeker-profile
Authorization: Bearer <access_token>

Response 200:
{
  "success": true,
  "data": {
    "id": "uuid",
    "userId": "uuid",
    "dateOfBirth": "1990-01-01",
    "nationality": "Singapore",
    "workPermitType": "s_pass",
    "workPermitNumber": "S1234567A",
    "workPermitExpiry": "2025-12-31",
    "currentLocation": "Jurong East",
    "preferredLocations": ["Jurong East", "Clementi", "Bukit Batok"],
    "expectedSalaryMin": 2500,
    "expectedSalaryMax": 3500,
    "yearsOfExperience": 5,
    "resumeUrl": "https://...",
    "bio": "Experienced warehouse worker...",
    "availability": "immediate",
    "skills": [
      {
        "id": "uuid",
        "name": "Forklift Operation",
        "proficiencyLevel": "advanced",
        "yearsOfExperience": 5
      }
    ],
    "certifications": [
      {
        "id": "uuid",
        "name": "Forklift License",
        "issuingOrganization": "MOM",
        "issueDate": "2020-01-01",
        "expiryDate": "2025-01-01"
      }
    ]
  }
}
```

### Update Job Seeker Profile
```http
PUT /api/v1/users/me/job-seeker-profile
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "workPermitType": "s_pass",
  "workPermitNumber": "S1234567A",
  "workPermitExpiry": "2025-12-31",
  "currentLocation": "Jurong East",
  "preferredLocations": ["Jurong East", "Clementi"],
  "expectedSalaryMin": 2500,
  "expectedSalaryMax": 3500,
  "availability": "immediate",
  "bio": "Experienced warehouse worker..."
}

Response 200:
{
  "success": true,
  "data": { ... }
}
```

---

## Job Management

### Create Job
```http
POST /api/v1/jobs
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "title": "Warehouse Assistant",
  "description": "We are looking for...",
  "requirements": "- 2 years experience\n- Forklift license",
  "responsibilities": "- Loading and unloading\n- Inventory management",
  "benefits": "- Medical insurance\n- Annual leave",
  "jobType": "full_time",
  "industry": "logistics",
  "category": "warehouse",
  "location": "Jurong East",
  "postalCode": "609606",
  "salaryMin": 2500,
  "salaryMax": 3000,
  "salaryCurrency": "SGD",
  "salaryPeriod": "monthly",
  "workPermitSponsorship": true,
  "requiredWorkPermitTypes": ["work_permit", "s_pass"],
  "experienceRequired": 2,
  "educationLevel": "secondary",
  "positionsAvailable": 3,
  "applicationDeadline": "2024-12-31",
  "requiredSkills": [
    {
      "skillId": "uuid",
      "isRequired": true,
      "proficiencyLevel": "intermediate"
    }
  ]
}

Response 201:
{
  "success": true,
  "data": {
    "id": "uuid",
    "slug": "warehouse-assistant-jurong-east-123",
    "title": "Warehouse Assistant",
    "status": "draft",
    "createdAt": "2024-01-01T00:00:00Z",
    ...
  }
}
```

### Get Jobs (with filters)
```http
GET /api/v1/jobs?
  keyword=warehouse&
  location=Jurong&
  jobType=full_time&
  salaryMin=2000&
  salaryMax=4000&
  workPermitTypes=work_permit,s_pass&
  page=1&
  limit=20&
  sortBy=createdAt&
  sortOrder=desc

Response 200:
{
  "success": true,
  "data": {
    "jobs": [
      {
        "id": "uuid",
        "title": "Warehouse Assistant",
        "company": {
          "id": "uuid",
          "name": "ABC Logistics",
          "logoUrl": "https://..."
        },
        "location": "Jurong East",
        "salaryMin": 2500,
        "salaryMax": 3000,
        "jobType": "full_time",
        "workPermitSponsorship": true,
        "isFeatured": false,
        "isUrgent": false,
        "createdAt": "2024-01-01T00:00:00Z"
      }
    ],
    "pagination": {
      "page": 1,
      "limit": 20,
      "total": 150,
      "totalPages": 8
    }
  }
}
```

### Get Job by ID
```http
GET /api/v1/jobs/:id

Response 200:
{
  "success": true,
  "data": {
    "id": "uuid",
    "title": "Warehouse Assistant",
    "slug": "warehouse-assistant-jurong-east-123",
    "description": "We are looking for...",
    "requirements": "...",
    "responsibilities": "...",
    "benefits": "...",
    "company": {
      "id": "uuid",
      "name": "ABC Logistics",
      "logoUrl": "https://...",
      "description": "...",
      "industry": "logistics"
    },
    "location": "Jurong East",
    "postalCode": "609606",
    "latitude": 1.3329,
    "longitude": 103.7436,
    "salaryMin": 2500,
    "salaryMax": 3000,
    "salaryCurrency": "SGD",
    "salaryPeriod": "monthly",
    "jobType": "full_time",
    "workPermitSponsorship": true,
    "requiredWorkPermitTypes": ["work_permit", "s_pass"],
    "experienceRequired": 2,
    "educationLevel": "secondary",
    "positionsAvailable": 3,
    "applicationDeadline": "2024-12-31",
    "requiredSkills": [
      {
        "id": "uuid",
        "name": "Forklift Operation",
        "isRequired": true,
        "proficiencyLevel": "intermediate"
      }
    ],
    "viewsCount": 150,
    "applicationsCount": 25,
    "createdAt": "2024-01-01T00:00:00Z",
    "publishedAt": "2024-01-01T00:00:00Z"
  }
}
```

### Update Job
```http
PUT /api/v1/jobs/:id
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "title": "Senior Warehouse Assistant",
  "salaryMin": 2800,
  "salaryMax": 3500
}

Response 200:
{
  "success": true,
  "data": { ... }
}
```

### Delete Job
```http
DELETE /api/v1/jobs/:id
Authorization: Bearer <access_token>

Response 200:
{
  "success": true,
  "message": "Job deleted successfully"
}
```

### Publish Job
```http
POST /api/v1/jobs/:id/publish
Authorization: Bearer <access_token>

Response 200:
{
  "success": true,
  "data": {
    "id": "uuid",
    "status": "active",
    "publishedAt": "2024-01-01T00:00:00Z"
  }
}
```

---

## Application Management

### Apply for Job
```http
POST /api/v1/applications
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "jobId": "uuid",
  "coverLetter": "I am interested in this position...",
  "resumeUrl": "https://...",
  "expectedSalary": 3000,
  "availableFrom": "2024-02-01"
}

Response 201:
{
  "success": true,
  "data": {
    "id": "uuid",
    "jobId": "uuid",
    "status": "submitted",
    "createdAt": "2024-01-01T00:00:00Z"
  }
}
```

### Get My Applications
```http
GET /api/v1/applications?status=submitted&page=1&limit=20
Authorization: Bearer <access_token>

Response 200:
{
  "success": true,
  "data": {
    "applications": [
      {
        "id": "uuid",
        "job": {
          "id": "uuid",
          "title": "Warehouse Assistant",
          "company": {
            "name": "ABC Logistics",
            "logoUrl": "https://..."
          }
        },
        "status": "submitted",
        "createdAt": "2024-01-01T00:00:00Z"
      }
    ],
    "pagination": { ... }
  }
}
```

### Get Applications for Job (Employer)
```http
GET /api/v1/jobs/:jobId/applications?status=submitted&page=1&limit=20
Authorization: Bearer <access_token>

Response 200:
{
  "success": true,
  "data": {
    "applications": [
      {
        "id": "uuid",
        "jobSeeker": {
          "id": "uuid",
          "firstName": "John",
          "lastName": "Doe",
          "profilePhotoUrl": "https://...",
          "yearsOfExperience": 5,
          "currentLocation": "Jurong East"
        },
        "status": "submitted",
        "coverLetter": "...",
        "resumeUrl": "https://...",
        "expectedSalary": 3000,
        "matchScore": 85,
        "createdAt": "2024-01-01T00:00:00Z"
      }
    ],
    "pagination": { ... }
  }
}
```

### Update Application Status
```http
PUT /api/v1/applications/:id/status
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "status": "shortlisted",
  "notes": "Good candidate, schedule interview"
}

Response 200:
{
  "success": true,
  "data": {
    "id": "uuid",
    "status": "shortlisted",
    "notes": "Good candidate, schedule interview",
    "updatedAt": "2024-01-01T00:00:00Z"
  }
}
```

---

## Response Format

### Success Response
```json
{
  "success": true,
  "data": { ... },
  "message": "Optional success message"
}
```

### Error Response
```json
{
  "success": false,
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Validation failed",
    "details": [
      {
        "field": "email",
        "message": "Invalid email format"
      }
    ]
  }
}
```

### Error Codes
- `VALIDATION_ERROR`: Input validation failed
- `AUTHENTICATION_ERROR`: Authentication failed
- `AUTHORIZATION_ERROR`: Insufficient permissions
- `NOT_FOUND`: Resource not found
- `CONFLICT`: Resource already exists
- `RATE_LIMIT_EXCEEDED`: Too many requests
- `INTERNAL_SERVER_ERROR`: Server error

---

## Rate Limiting

- **Authenticated Users**: 100 requests/minute
- **Unauthenticated Users**: 20 requests/minute
- **IP-based**: 1000 requests/minute per IP

**Headers**:
```
X-RateLimit-Limit: 100
X-RateLimit-Remaining: 95
X-RateLimit-Reset: 1640000000
```

---

## Pagination

All list endpoints support pagination:

**Query Parameters**:
- `page`: Page number (default: 1)
- `limit`: Items per page (default: 20, max: 100)

**Response**:
```json
{
  "data": [...],
  "pagination": {
    "page": 1,
    "limit": 20,
    "total": 150,
    "totalPages": 8,
    "hasNext": true,
    "hasPrev": false
  }
}
```

---

## Filtering & Sorting

**Filtering**:
- Use query parameters: `?status=active&location=Jurong`
- Multiple values: `?workPermitTypes=work_permit,s_pass`
- Range: `?salaryMin=2000&salaryMax=4000`

**Sorting**:
- `sortBy`: Field to sort by
- `sortOrder`: `asc` or `desc`
- Example: `?sortBy=createdAt&sortOrder=desc`

---

## File Upload

### Upload Resume
```http
POST /api/v1/upload/resume
Authorization: Bearer <access_token>
Content-Type: multipart/form-data

file: <binary>

Response 200:
{
  "success": true,
  "data": {
    "url": "https://s3.amazonaws.com/...",
    "filename": "resume.pdf",
    "size": 1024000,
    "mimeType": "application/pdf"
  }
}
```

**Supported Formats**: PDF, DOC, DOCX
**Max Size**: 5MB

