# Konnect - Quick Reference Guide

Quick commands and references for common tasks.

## 🚀 Quick Start

### Development
```bash
# Backend
cd backend && mvn spring-boot:run

# Mobile
cd mobile && npm start
```

### Production (Docker)
```bash
# Start
docker-compose up -d

# Stop
docker-compose down

# Restart
docker-compose restart backend

# Logs
docker-compose logs -f backend
```

---

## 🔧 Common Commands

### Backend

```bash
# Build
mvn clean package

# Run tests
mvn test

# Run with profile
mvn spring-boot:run -Dspring-boot.run.profiles=prod

# Skip tests
mvn clean package -DskipTests

# Generate coverage report
mvn clean test jacoco:report
```

### Database

```bash
# Connect to database
docker-compose exec postgres psql -U konnect_user -d konnect

# Backup
docker-compose exec postgres pg_dump -U konnect_user konnect > backup.sql

# Restore
docker-compose exec -T postgres psql -U konnect_user konnect < backup.sql

# Check connections
docker-compose exec postgres psql -U konnect_user -d konnect -c "SELECT count(*) FROM pg_stat_activity;"
```

### Docker

```bash
# Build image
docker build -t konnect-backend ./backend

# Run container
docker run -p 8080:8080 konnect-backend

# View logs
docker logs -f konnect-backend

# Execute command in container
docker exec -it konnect-backend bash

# Clean up
docker system prune -a
```

### Mobile

```bash
# Install dependencies
npm install

# Start Expo
npm start

# Run on iOS
npm run ios

# Run on Android
npm run android

# Clear cache
expo start -c

# Build for production
eas build --platform all
```

---

## 📊 Monitoring

### Health Checks
```bash
# Backend health
curl http://localhost:8080/actuator/health

# Detailed health
curl http://localhost:8080/actuator/health | jq

# Metrics
curl http://localhost:8080/actuator/metrics

# Prometheus metrics
curl http://localhost:8080/actuator/prometheus
```

### Logs
```bash
# View logs
docker-compose logs backend

# Follow logs
docker-compose logs -f backend

# Last 100 lines
docker-compose logs --tail=100 backend

# Since 1 hour ago
docker-compose logs --since 1h backend

# Filter errors
docker-compose logs backend | grep ERROR
```

### Performance
```bash
# Response time
curl -w "@curl-format.txt" -o /dev/null -s http://localhost:8080/api/jobs

# Load test (using Apache Bench)
ab -n 1000 -c 10 http://localhost:8080/api/jobs

# Database performance
docker-compose exec postgres psql -U konnect_user -d konnect -c "SELECT query, mean_exec_time, calls FROM pg_stat_statements ORDER BY mean_exec_time DESC LIMIT 10;"
```

---

## 🔐 Security

### Generate JWT Secret
```bash
# 256-bit secret
openssl rand -base64 32

# 512-bit secret
openssl rand -base64 64
```

### SSL Certificate
```bash
# Generate self-signed certificate (development)
openssl req -x509 -newkey rsa:4096 -keyout key.pem -out cert.pem -days 365 -nodes

# Let's Encrypt (production)
certbot certonly --standalone -d api.konnect.sg
```

---

## 🗄️ Database

### Common Queries
```sql
-- Count users
SELECT COUNT(*) FROM users;

-- Count jobs by status
SELECT status, COUNT(*) FROM jobs GROUP BY status;

-- Recent applications
SELECT * FROM applications ORDER BY applied_at DESC LIMIT 10;

-- Active users today
SELECT COUNT(DISTINCT user_id) FROM applications WHERE applied_at > CURRENT_DATE;

-- Top companies by job postings
SELECT c.name, COUNT(j.id) as job_count 
FROM companies c 
JOIN jobs j ON c.id = j.company_id 
GROUP BY c.name 
ORDER BY job_count DESC 
LIMIT 10;
```

### Maintenance
```sql
-- Vacuum database
VACUUM ANALYZE;

-- Reindex
REINDEX DATABASE konnect;

-- Update statistics
ANALYZE;

-- Check table sizes
SELECT 
    schemaname,
    tablename,
    pg_size_pretty(pg_total_relation_size(schemaname||'.'||tablename)) AS size
FROM pg_tables
WHERE schemaname = 'public'
ORDER BY pg_total_relation_size(schemaname||'.'||tablename) DESC;
```

---

## 🧪 Testing

### API Testing (curl)
```bash
# Register user
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "password123",
    "firstName": "Test",
    "lastName": "User",
    "userType": "JOB_SEEKER",
    "phone": "+6591234567",
    "preferredLanguage": "en"
  }'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "password123"
  }'

# Get jobs (with auth)
curl -X GET http://localhost:8080/api/jobs \
  -H "Authorization: Bearer YOUR_TOKEN"

# Create job
curl -X POST http://localhost:8080/api/jobs \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Software Engineer",
    "description": "We are hiring!",
    "location": "Singapore",
    "jobType": "FULL_TIME",
    "salaryMin": 5000,
    "salaryMax": 8000
  }'
```

---

## 📱 Mobile App

### Expo Commands
```bash
# Start development server
expo start

# Start with clear cache
expo start -c

# Start in production mode
expo start --no-dev --minify

# Open on iOS simulator
expo start --ios

# Open on Android emulator
expo start --android

# Open in web browser
expo start --web
```

### EAS Build
```bash
# Login
eas login

# Configure
eas build:configure

# Build for iOS
eas build --platform ios

# Build for Android
eas build --platform android

# Build for both
eas build --platform all

# Submit to stores
eas submit --platform ios
eas submit --platform android
```

---

## 🔄 Deployment

### Docker Deployment
```bash
# Build and start
docker-compose up -d --build

# Update and restart
docker-compose pull
docker-compose up -d

# View status
docker-compose ps

# Scale backend
docker-compose up -d --scale backend=3
```

### Manual Deployment
```bash
# Build JAR
cd backend
mvn clean package -DskipTests

# Copy to server
scp target/*.jar user@server:/opt/konnect/

# Restart service
ssh user@server "sudo systemctl restart konnect-backend"

# Check status
ssh user@server "sudo systemctl status konnect-backend"
```

---

## 🐛 Troubleshooting

### Backend won't start
```bash
# Check logs
docker-compose logs backend

# Check port
lsof -i :8080

# Kill process on port
kill -9 $(lsof -t -i:8080)

# Restart
docker-compose restart backend
```

### Database connection error
```bash
# Check if running
docker-compose ps postgres

# Check logs
docker-compose logs postgres

# Restart
docker-compose restart postgres

# Connect manually
docker-compose exec postgres psql -U konnect_user -d konnect
```

### Out of memory
```bash
# Check memory usage
docker stats

# Increase heap size
export JAVA_OPTS="-Xmx2g -Xms512m"

# Restart with new settings
docker-compose restart backend
```

---

## 📞 Quick Links

- **API Docs**: http://localhost:8080/swagger-ui.html
- **Health Check**: http://localhost:8080/actuator/health
- **Metrics**: http://localhost:8080/actuator/metrics
- **pgAdmin**: http://localhost:5050 (if running)

---

## 🆘 Emergency Contacts

- **On-call Engineer**: [Phone]
- **Team Lead**: [Phone]
- **DevOps**: [Email]
- **Security**: [Email]

---

## 📚 Documentation

- [README.md](README.md) - Project overview
- [SETUP_GUIDE.md](SETUP_GUIDE.md) - Setup instructions
- [DEPLOYMENT_GUIDE.md](DEPLOYMENT_GUIDE.md) - Deployment guide
- [OPERATIONS_MANUAL.md](OPERATIONS_MANUAL.md) - Operations manual
- [PRODUCTION_CHECKLIST.md](PRODUCTION_CHECKLIST.md) - Production checklist

---

**Tip:** Bookmark this page for quick access to common commands!

