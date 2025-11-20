# System Architecture

## Architecture Overview

Konnect follows a **microservices architecture** with a **mobile-first, cloud-native** approach designed for scalability, reliability, and performance.

## High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         Client Layer                             │
├─────────────────────────────────────────────────────────────────┤
│  Mobile Web (PWA)  │  iOS App  │  Android App  │  Desktop Web   │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      CDN (CloudFront)                            │
│                   Static Assets, Images, Videos                  │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                    API Gateway (Kong/AWS)                        │
│         Rate Limiting, Auth, Routing, Load Balancing            │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      Service Mesh Layer                          │
├──────────────┬──────────────┬──────────────┬───────────────────┤
│ User Service │ Job Service  │ Application  │ Notification      │
│              │              │ Service      │ Service           │
├──────────────┼──────────────┼──────────────┼───────────────────┤
│ Matching     │ Payment      │ Analytics    │ Search Service    │
│ Service      │ Service      │ Service      │ (Elasticsearch)   │
└──────────────┴──────────────┴──────────────┴───────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                        Data Layer                                │
├──────────────┬──────────────┬──────────────┬───────────────────┤
│ PostgreSQL   │ Redis Cache  │ Elasticsearch│ S3 Storage        │
│ (RDS)        │ (ElastiCache)│              │ (Documents)       │
└──────────────┴──────────────┴──────────────┴───────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                    External Services                             │
├──────────────┬──────────────┬──────────────┬───────────────────┤
│ Twilio       │ SendGrid     │ SingPass     │ Payment Gateway   │
│ (SMS/WhatsApp)│ (Email)     │ (Auth)       │ (Stripe)          │
└──────────────┴──────────────┴──────────────┴───────────────────┘
```

## Technology Stack

### Frontend
- **Framework**: Next.js 14+ (App Router)
- **Language**: TypeScript
- **Styling**: Tailwind CSS
- **UI Components**: shadcn/ui
- **State Management**: React Context + React Query
- **Forms**: React Hook Form + Zod validation
- **Internationalization**: next-intl
- **PWA**: next-pwa
- **Testing**: Jest, React Testing Library, Playwright

### Backend
- **Runtime**: Node.js 20+
- **Framework**: Next.js API Routes / Express.js
- **Language**: TypeScript
- **API Style**: RESTful + GraphQL (optional)
- **Authentication**: NextAuth.js / Supabase Auth
- **ORM**: Prisma
- **Validation**: Zod
- **Testing**: Jest, Supertest

### Database & Storage
- **Primary Database**: PostgreSQL 15+ (AWS RDS)
- **Cache**: Redis 7+ (AWS ElastiCache)
- **Search Engine**: Elasticsearch 8+
- **Object Storage**: AWS S3
- **CDN**: AWS CloudFront

### Infrastructure
- **Hosting**: AWS / Vercel
- **Container**: Docker
- **Orchestration**: Kubernetes (EKS) / AWS ECS
- **CI/CD**: GitHub Actions
- **Monitoring**: Datadog / New Relic
- **Logging**: ELK Stack (Elasticsearch, Logstash, Kibana)
- **Error Tracking**: Sentry
- **APM**: AWS X-Ray

### External Services
- **SMS/WhatsApp**: Twilio
- **Email**: SendGrid / AWS SES
- **Payment**: Stripe
- **Authentication**: SingPass MyInfo API
- **Maps**: Google Maps API
- **Analytics**: Google Analytics, Mixpanel

## Microservices Architecture

### 1. User Service
**Responsibilities**:
- User registration and authentication
- Profile management (job seekers & employers)
- Work permit verification
- Role-based access control
- User preferences and settings

**Tech Stack**: Next.js API Routes, Prisma, PostgreSQL, Redis

**API Endpoints**:
- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/users/:id`
- `PUT /api/users/:id`
- `POST /api/users/:id/verify-workpermit`

### 2. Job Service
**Responsibilities**:
- Job CRUD operations
- Job search and filtering
- Job recommendations
- Job categories and tags
- Featured job management

**Tech Stack**: Next.js API Routes, Prisma, PostgreSQL, Elasticsearch, Redis

**API Endpoints**:
- `POST /api/jobs`
- `GET /api/jobs`
- `GET /api/jobs/:id`
- `PUT /api/jobs/:id`
- `DELETE /api/jobs/:id`
- `GET /api/jobs/search`
- `GET /api/jobs/recommendations`

### 3. Application Service
**Responsibilities**:
- Job application submission
- Application tracking
- Application status updates
- Applicant shortlisting
- Interview scheduling

**Tech Stack**: Next.js API Routes, Prisma, PostgreSQL, Redis

**API Endpoints**:
- `POST /api/applications`
- `GET /api/applications`
- `GET /api/applications/:id`
- `PUT /api/applications/:id/status`
- `GET /api/jobs/:jobId/applications`

### 4. Notification Service
**Responsibilities**:
- Email notifications
- SMS notifications
- WhatsApp notifications
- Push notifications
- Notification preferences
- Notification templates

**Tech Stack**: Node.js, Bull Queue, Redis, Twilio, SendGrid

**API Endpoints**:
- `POST /api/notifications/send`
- `GET /api/notifications`
- `PUT /api/notifications/preferences`

### 5. Matching Service
**Responsibilities**:
- AI-powered job-candidate matching
- Skill matching algorithms
- Location-based matching
- Salary range matching
- Match score calculation

**Tech Stack**: Python (FastAPI), TensorFlow/PyTorch, PostgreSQL, Redis

**API Endpoints**:
- `GET /api/matching/jobs/:userId`
- `GET /api/matching/candidates/:jobId`
- `POST /api/matching/calculate-score`

### 6. Payment Service
**Responsibilities**:
- Subscription management
- Payment processing
- Invoice generation
- Refund handling
- Payment history

**Tech Stack**: Next.js API Routes, Stripe, PostgreSQL

**API Endpoints**:
- `POST /api/payments/subscribe`
- `POST /api/payments/charge`
- `GET /api/payments/invoices`
- `POST /api/payments/refund`

### 7. Analytics Service
**Responsibilities**:
- User behavior tracking
- Job performance metrics
- Application funnel analysis
- Employer analytics dashboard
- Platform-wide metrics

**Tech Stack**: Node.js, ClickHouse/TimescaleDB, Redis

**API Endpoints**:
- `POST /api/analytics/track`
- `GET /api/analytics/dashboard`
- `GET /api/analytics/jobs/:jobId`
- `GET /api/analytics/users/:userId`

### 8. Search Service
**Responsibilities**:
- Full-text search
- Faceted search
- Autocomplete
- Search suggestions
- Search analytics

**Tech Stack**: Elasticsearch, Node.js

**API Endpoints**:
- `GET /api/search/jobs`
- `GET /api/search/companies`
- `GET /api/search/autocomplete`

## Database Schema Design

### Core Tables

#### users
```sql
CREATE TABLE users (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  email VARCHAR(255) UNIQUE NOT NULL,
  phone VARCHAR(20) UNIQUE,
  password_hash VARCHAR(255),
  user_type VARCHAR(20) NOT NULL, -- 'job_seeker', 'employer', 'admin'
  first_name VARCHAR(100),
  last_name VARCHAR(100),
  profile_photo_url TEXT,
  preferred_language VARCHAR(10) DEFAULT 'en',
  is_verified BOOLEAN DEFAULT FALSE,
  is_active BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT NOW(),
  updated_at TIMESTAMP DEFAULT NOW(),
  last_login_at TIMESTAMP
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_phone ON users(phone);
CREATE INDEX idx_users_type ON users(user_type);
```

#### job_seeker_profiles
```sql
CREATE TABLE job_seeker_profiles (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID REFERENCES users(id) ON DELETE CASCADE,
  date_of_birth DATE,
  gender VARCHAR(20),
  nationality VARCHAR(50),
  work_permit_type VARCHAR(50), -- 'work_permit', 's_pass', 'ep', 'dependent_pass'
  work_permit_number VARCHAR(50),
  work_permit_expiry DATE,
  current_location VARCHAR(100),
  preferred_locations TEXT[], -- Array of locations
  expected_salary_min DECIMAL(10,2),
  expected_salary_max DECIMAL(10,2),
  years_of_experience INTEGER,
  resume_url TEXT,
  bio TEXT,
  availability VARCHAR(20), -- 'immediate', '1_week', '2_weeks', '1_month'
  created_at TIMESTAMP DEFAULT NOW(),
  updated_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_job_seeker_user ON job_seeker_profiles(user_id);
CREATE INDEX idx_work_permit_type ON job_seeker_profiles(work_permit_type);
```

#### companies
```sql
CREATE TABLE companies (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  name VARCHAR(255) NOT NULL,
  slug VARCHAR(255) UNIQUE,
  description TEXT,
  industry VARCHAR(100),
  company_size VARCHAR(50), -- '1-10', '11-50', '51-200', '201-500', '500+'
  logo_url TEXT,
  cover_photo_url TEXT,
  website_url TEXT,
  address TEXT,
  postal_code VARCHAR(10),
  phone VARCHAR(20),
  email VARCHAR(255),
  uen VARCHAR(20), -- Singapore UEN
  is_verified BOOLEAN DEFAULT FALSE,
  created_at TIMESTAMP DEFAULT NOW(),
  updated_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_companies_slug ON companies(slug);
CREATE INDEX idx_companies_industry ON companies(industry);
```

#### employer_profiles
```sql
CREATE TABLE employer_profiles (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID REFERENCES users(id) ON DELETE CASCADE,
  company_id UUID REFERENCES companies(id) ON DELETE CASCADE,
  job_title VARCHAR(100),
  is_primary_contact BOOLEAN DEFAULT FALSE,
  can_post_jobs BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT NOW(),
  updated_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_employer_user ON employer_profiles(user_id);
CREATE INDEX idx_employer_company ON employer_profiles(company_id);
```

#### jobs
```sql
CREATE TABLE jobs (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id UUID REFERENCES companies(id) ON DELETE CASCADE,
  posted_by UUID REFERENCES users(id),
  title VARCHAR(255) NOT NULL,
  slug VARCHAR(255),
  description TEXT NOT NULL,
  requirements TEXT,
  responsibilities TEXT,
  benefits TEXT,
  job_type VARCHAR(50), -- 'full_time', 'part_time', 'contract', 'temporary'
  industry VARCHAR(100),
  category VARCHAR(100),
  location VARCHAR(255),
  postal_code VARCHAR(10),
  latitude DECIMAL(10, 8),
  longitude DECIMAL(11, 8),
  salary_min DECIMAL(10,2),
  salary_max DECIMAL(10,2),
  salary_currency VARCHAR(3) DEFAULT 'SGD',
  salary_period VARCHAR(20), -- 'hourly', 'daily', 'monthly', 'yearly'
  work_permit_sponsorship BOOLEAN DEFAULT FALSE,
  required_work_permit_types TEXT[], -- Array of accepted permit types
  experience_required INTEGER, -- Years
  education_level VARCHAR(50),
  positions_available INTEGER DEFAULT 1,
  application_deadline DATE,
  status VARCHAR(20) DEFAULT 'active', -- 'draft', 'active', 'paused', 'closed', 'filled'
  is_featured BOOLEAN DEFAULT FALSE,
  is_urgent BOOLEAN DEFAULT FALSE,
  views_count INTEGER DEFAULT 0,
  applications_count INTEGER DEFAULT 0,
  created_at TIMESTAMP DEFAULT NOW(),
  updated_at TIMESTAMP DEFAULT NOW(),
  published_at TIMESTAMP,
  expires_at TIMESTAMP
);

CREATE INDEX idx_jobs_company ON jobs(company_id);
CREATE INDEX idx_jobs_status ON jobs(status);
CREATE INDEX idx_jobs_location ON jobs(location);
CREATE INDEX idx_jobs_category ON jobs(category);
CREATE INDEX idx_jobs_salary ON jobs(salary_min, salary_max);
CREATE INDEX idx_jobs_published ON jobs(published_at DESC);
CREATE INDEX idx_jobs_geolocation ON jobs USING GIST(ll_to_earth(latitude, longitude));
```

#### applications
```sql
CREATE TABLE applications (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  job_id UUID REFERENCES jobs(id) ON DELETE CASCADE,
  job_seeker_id UUID REFERENCES users(id) ON DELETE CASCADE,
  status VARCHAR(50) DEFAULT 'submitted', -- 'submitted', 'viewed', 'shortlisted', 'interview', 'offered', 'rejected', 'withdrawn'
  cover_letter TEXT,
  resume_url TEXT,
  expected_salary DECIMAL(10,2),
  available_from DATE,
  notes TEXT, -- Employer notes
  viewed_at TIMESTAMP,
  shortlisted_at TIMESTAMP,
  rejected_at TIMESTAMP,
  created_at TIMESTAMP DEFAULT NOW(),
  updated_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_applications_job ON applications(job_id);
CREATE INDEX idx_applications_seeker ON applications(job_seeker_id);
CREATE INDEX idx_applications_status ON applications(status);
CREATE UNIQUE INDEX idx_unique_application ON applications(job_id, job_seeker_id);
```

#### skills
```sql
CREATE TABLE skills (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  name VARCHAR(100) UNIQUE NOT NULL,
  category VARCHAR(50), -- 'technical', 'soft', 'language', 'certification'
  description TEXT,
  created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_skills_category ON skills(category);
```

#### job_skills (many-to-many)
```sql
CREATE TABLE job_skills (
  job_id UUID REFERENCES jobs(id) ON DELETE CASCADE,
  skill_id UUID REFERENCES skills(id) ON DELETE CASCADE,
  is_required BOOLEAN DEFAULT TRUE,
  proficiency_level VARCHAR(20), -- 'beginner', 'intermediate', 'advanced'
  PRIMARY KEY (job_id, skill_id)
);
```

#### user_skills (many-to-many)
```sql
CREATE TABLE user_skills (
  user_id UUID REFERENCES users(id) ON DELETE CASCADE,
  skill_id UUID REFERENCES skills(id) ON DELETE CASCADE,
  proficiency_level VARCHAR(20), -- 'beginner', 'intermediate', 'advanced'
  years_of_experience INTEGER,
  verified BOOLEAN DEFAULT FALSE,
  PRIMARY KEY (user_id, skill_id)
);
```

#### certifications
```sql
CREATE TABLE certifications (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID REFERENCES users(id) ON DELETE CASCADE,
  name VARCHAR(255) NOT NULL,
  issuing_organization VARCHAR(255),
  issue_date DATE,
  expiry_date DATE,
  credential_id VARCHAR(100),
  credential_url TEXT,
  certificate_file_url TEXT,
  is_verified BOOLEAN DEFAULT FALSE,
  created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_certifications_user ON certifications(user_id);
```

#### notifications
```sql
CREATE TABLE notifications (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID REFERENCES users(id) ON DELETE CASCADE,
  type VARCHAR(50) NOT NULL, -- 'application_status', 'new_job', 'message', 'system'
  title VARCHAR(255) NOT NULL,
  message TEXT NOT NULL,
  link TEXT,
  is_read BOOLEAN DEFAULT FALSE,
  sent_via TEXT[], -- ['email', 'sms', 'whatsapp', 'push']
  created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_notifications_user ON notifications(user_id);
CREATE INDEX idx_notifications_read ON notifications(is_read);
CREATE INDEX idx_notifications_created ON notifications(created_at DESC);
```

#### messages
```sql
CREATE TABLE messages (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  conversation_id UUID NOT NULL,
  sender_id UUID REFERENCES users(id) ON DELETE CASCADE,
  recipient_id UUID REFERENCES users(id) ON DELETE CASCADE,
  job_id UUID REFERENCES jobs(id) ON DELETE SET NULL,
  message TEXT NOT NULL,
  is_read BOOLEAN DEFAULT FALSE,
  read_at TIMESTAMP,
  created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_messages_conversation ON messages(conversation_id);
CREATE INDEX idx_messages_sender ON messages(sender_id);
CREATE INDEX idx_messages_recipient ON messages(recipient_id);
CREATE INDEX idx_messages_created ON messages(created_at DESC);
```

#### subscriptions
```sql
CREATE TABLE subscriptions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id UUID REFERENCES companies(id) ON DELETE CASCADE,
  plan_type VARCHAR(50) NOT NULL, -- 'free', 'basic', 'professional', 'enterprise'
  status VARCHAR(20) DEFAULT 'active', -- 'active', 'cancelled', 'expired', 'suspended'
  job_posting_limit INTEGER,
  featured_jobs_limit INTEGER,
  start_date DATE NOT NULL,
  end_date DATE,
  stripe_subscription_id VARCHAR(255),
  created_at TIMESTAMP DEFAULT NOW(),
  updated_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_subscriptions_company ON subscriptions(company_id);
CREATE INDEX idx_subscriptions_status ON subscriptions(status);
```

## Scalability Strategies

### 1. Database Optimization
- **Read Replicas**: 2-3 read replicas for read-heavy operations
- **Connection Pooling**: PgBouncer with 100-200 connections
- **Partitioning**: Partition jobs table by created_at (monthly)
- **Archiving**: Move old jobs (>6 months) to archive table
- **Materialized Views**: For complex analytics queries

### 2. Caching Strategy
- **Redis Layers**:
  - L1: Session data (TTL: 24 hours)
  - L2: User profiles (TTL: 1 hour)
  - L3: Job listings (TTL: 15 minutes)
  - L4: Search results (TTL: 5 minutes)
- **Cache Invalidation**: Event-driven invalidation on updates

### 3. Search Optimization
- **Elasticsearch Indices**:
  - jobs_index: Full-text search on jobs
  - users_index: Search for candidates
  - companies_index: Company search
- **Sharding**: Shard by region/industry
- **Replication**: 2 replicas per shard

### 4. CDN Strategy
- **Static Assets**: Images, CSS, JS via CloudFront
- **Edge Caching**: Cache API responses at edge locations
- **Image Optimization**: Automatic WebP conversion, lazy loading

### 5. Load Balancing
- **Application Load Balancer**: Distribute traffic across instances
- **Auto-scaling**: Scale based on CPU (>70%) and memory (>80%)
- **Health Checks**: Every 30 seconds with 3 retry attempts

### 6. Asynchronous Processing
- **Message Queue**: Bull Queue with Redis
- **Background Jobs**:
  - Email/SMS sending
  - Job matching calculations
  - Analytics processing
  - Report generation
- **Workers**: 5-10 worker processes per queue

## Security Architecture

### 1. Authentication & Authorization
- **JWT Tokens**: Access token (15 min) + Refresh token (7 days)
- **Role-Based Access Control (RBAC)**:
  - Job Seeker: View jobs, apply, manage profile
  - Employer: Post jobs, view applications, message candidates
  - Admin: Full access, moderation, analytics
- **Multi-Factor Authentication**: SMS/Email OTP for sensitive operations

### 2. Data Protection
- **Encryption at Rest**: AES-256 for database and S3
- **Encryption in Transit**: TLS 1.3 for all connections
- **PII Protection**: Encrypt sensitive fields (NRIC, work permit numbers)
- **Data Masking**: Mask sensitive data in logs

### 3. API Security
- **Rate Limiting**: 100 requests/minute per user, 1000/minute per IP
- **Input Validation**: Zod schemas for all inputs
- **SQL Injection Prevention**: Parameterized queries via Prisma
- **XSS Prevention**: Content Security Policy headers
- **CSRF Protection**: CSRF tokens for state-changing operations

### 4. Compliance
- **PDPA (Singapore)**: Data privacy compliance
- **GDPR**: For EU users
- **Data Retention**: 7 years for employment records
- **Right to Deletion**: User data deletion within 30 days

## Monitoring & Observability

### 1. Metrics
- **Application Metrics**: Response time, error rate, throughput
- **Infrastructure Metrics**: CPU, memory, disk, network
- **Business Metrics**: User signups, job postings, applications

### 2. Logging
- **Structured Logging**: JSON format with correlation IDs
- **Log Levels**: ERROR, WARN, INFO, DEBUG
- **Log Aggregation**: ELK Stack
- **Log Retention**: 90 days

### 3. Alerting
- **Critical Alerts**: Page on-call engineer
  - API error rate >5%
  - Database connection failures
  - Payment processing failures
- **Warning Alerts**: Slack notification
  - API response time >2s
  - Cache hit rate <80%
  - Disk usage >80%

### 4. Tracing
- **Distributed Tracing**: AWS X-Ray
- **Request Tracing**: Track requests across microservices
- **Performance Profiling**: Identify bottlenecks

## Disaster Recovery

### 1. Backup Strategy
- **Database Backups**: Daily full backup, hourly incremental
- **Backup Retention**: 30 days
- **Backup Testing**: Monthly restore tests
- **Cross-Region Replication**: Replicate to secondary region

### 2. High Availability
- **Multi-AZ Deployment**: Deploy across 3 availability zones
- **Failover**: Automatic failover to standby instances
- **RTO**: 15 minutes
- **RPO**: 1 hour

### 3. Incident Response
- **Incident Severity Levels**: P0 (critical) to P3 (low)
- **On-Call Rotation**: 24/7 coverage
- **Runbooks**: Documented procedures for common incidents
- **Post-Mortems**: Blameless post-mortems for all P0/P1 incidents

