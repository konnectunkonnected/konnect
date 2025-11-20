# Konnect Operational Scripts

This directory contains operational scripts for managing the Konnect application lifecycle.

## Available Scripts

### 1. `backup-database.sh`
Comprehensive database backup and restore script.

**Usage:**
```bash
# Full backup
./backup-database.sh production full

# Schema-only backup
./backup-database.sh production schema

# List available backups
./backup-database.sh production list

# Restore from backup
./backup-database.sh production restore /path/to/backup.sql.gz
```

**Features:**
- Full and schema-only backups
- Automatic compression
- S3 upload support
- 30-day retention policy
- Backup verification
- Interactive restore with confirmation

**Requirements:**
- PostgreSQL client (`pg_dump`, `pg_restore`)
- AWS CLI (for S3 upload)
- Environment file (`.env.{environment}`)

---

### 2. `deploy.sh`
Automated deployment script supporting multiple platforms.

**Usage:**
```bash
# Deploy to Docker Compose
./deploy.sh development docker

# Deploy to Kubernetes
./deploy.sh production kubernetes v1.0.0

# Deploy to AWS ECS
./deploy.sh production aws v1.0.0

# Skip build step
./deploy.sh staging kubernetes latest true

# Rollback deployment
./deploy.sh rollback production kubernetes
```

**Features:**
- Multi-platform support (Docker, Kubernetes, AWS ECS)
- Pre-deployment checks (prerequisites, tests)
- Automated builds and image pushes
- Database migrations
- Smoke tests
- Rollback support
- Production confirmation
- Detailed logging

**Requirements:**
- Docker and Docker Compose
- kubectl (for Kubernetes)
- AWS CLI (for ECS)
- Maven (for building)
- Environment variables configured

---

### 3. `health-check.sh`
Application health monitoring and validation.

**Usage:**
```bash
# Check production health
./health-check.sh production https://api.konnect.sg

# Check local environment
./health-check.sh development http://localhost:8080

# Default local check
./health-check.sh
```

**Features:**
- Health endpoint verification
- Readiness probe check
- Liveness probe check
- Metrics endpoint validation
- API info verification
- Configurable timeouts and retries
- Colored output for easy reading

**Requirements:**
- `curl` for HTTP requests
- Access to application endpoints

---

### 4. `setup-dev.sh`
Development environment initialization script.

**Usage:**
```bash
./setup-dev.sh
```

**Features:**
- Dependency verification (Java, Maven, Node.js, Docker)
- Environment file creation from examples
- Database initialization (PostgreSQL)
- Redis setup
- Backend dependency installation
- Web frontend setup
- Mobile app setup
- Test execution
- Usage instructions

**Requirements:**
- Java 17+
- Maven 3.8+
- Node.js 18+
- Docker and Docker Compose

---

## Common Workflows

### Initial Setup (First Time)
```bash
# 1. Setup development environment
./setup-dev.sh

# 2. Verify health
./health-check.sh development http://localhost:8080

# 3. Create initial backup
./backup-database.sh development full
```

### Daily Development
```bash
# Start services
cd .. && docker-compose up -d

# Check health
./health-check.sh development http://localhost:8080

# Run application (backend)
cd ../backend && mvn spring-boot:run
```

### Deployment to Staging
```bash
# Deploy
./deploy.sh staging kubernetes v1.0.0-rc1

# Verify deployment
./health-check.sh staging https://staging-api.konnect.sg

# Backup production before promoting
./backup-database.sh production full
```

### Production Deployment
```bash
# Backup database first
./backup-database.sh production full

# Deploy with confirmation
./deploy.sh production kubernetes v1.0.0

# Run smoke tests
./health-check.sh production https://api.konnect.sg

# Monitor application logs
kubectl logs -f deployment/konnect-backend-prod -n konnect-prod
```

### Emergency Rollback
```bash
# Rollback Kubernetes deployment
./deploy.sh rollback production kubernetes

# Or manually
kubectl rollout undo deployment/konnect-backend-prod -n konnect-prod

# Verify health
./health-check.sh production https://api.konnect.sg
```

### Database Operations
```bash
# Regular backup (daily)
./backup-database.sh production full

# Restore from backup
./backup-database.sh production restore /path/to/backup.sql.gz

# List all backups
./backup-database.sh production list
```

---

## Environment Variables

All scripts rely on environment-specific configuration files:

### Location
- `.env.development` - Development environment
- `.env.staging` - Staging environment
- `.env.production` - Production environment

### Required Variables

#### Database
```bash
DB_HOST=localhost
DB_PORT=5432
DB_NAME=konnect
DB_USERNAME=konnect_user
DB_PASSWORD=secure_password
```

#### Redis
```bash
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=redis_password
```

#### AWS (for backups and deployments)
```bash
AWS_ACCESS_KEY_ID=your_access_key
AWS_SECRET_ACCESS_KEY=your_secret_key
AWS_REGION=ap-southeast-1
AWS_S3_BUCKET=konnect-backups
```

#### Docker Registry
```bash
DOCKER_REGISTRY=your-registry.io/konnect
```

#### Application
```bash
API_ENDPOINT=https://api.konnect.sg
JWT_SECRET=your_jwt_secret
SENTRY_DSN=your_sentry_dsn
```

---

## Troubleshooting

### Script Permission Denied
```bash
# Make scripts executable
chmod +x *.sh
```

### Database Connection Failed
```bash
# Check database is running
docker-compose ps postgres

# Test connection manually
psql -h localhost -p 5432 -U konnect_user -d konnect
```

### Health Check Failing
```bash
# Check application logs
docker-compose logs backend

# Or for Kubernetes
kubectl logs -f deployment/konnect-backend -n konnect
```

### Deployment Failed
```bash
# Check deployment logs
cat logs/deployment_*.log

# View kubectl events
kubectl get events -n konnect --sort-by='.lastTimestamp'

# Check pod status
kubectl describe pod <pod-name> -n konnect
```

### Backup Failed
```bash
# Check PostgreSQL client
pg_dump --version

# Test database connectivity
PGPASSWORD=$DB_PASSWORD pg_isready -h $DB_HOST -p $DB_PORT -U $DB_USERNAME -d $DB_NAME

# Check disk space
df -h
```

---

## Script Maintenance

### Adding New Scripts
1. Create script with `.sh` extension
2. Add shebang: `#!/bin/bash`
3. Set error handling: `set -euo pipefail`
4. Add usage documentation
5. Make executable: `chmod +x script.sh`
6. Update this README

### Best Practices
- Use colored output for clarity
- Add confirmation prompts for destructive operations
- Log all operations
- Return proper exit codes (0 for success, non-zero for failure)
- Handle errors gracefully
- Document all parameters

---

## Automation

### Cron Jobs

**Daily Backups:**
```bash
# Add to crontab: crontab -e
0 2 * * * /path/to/scripts/backup-database.sh production full >> /var/log/konnect/backup.log 2>&1
```

**Health Checks:**
```bash
# Every 5 minutes
*/5 * * * * /path/to/scripts/health-check.sh production https://api.konnect.sg >> /var/log/konnect/health.log 2>&1
```

### CI/CD Integration

**GitHub Actions:**
```yaml
- name: Deploy to Production
  run: ./scripts/deploy.sh production kubernetes ${{ github.sha }}

- name: Verify Deployment
  run: ./scripts/health-check.sh production https://api.konnect.sg
```

**GitLab CI:**
```yaml
deploy:
  script:
    - ./scripts/deploy.sh $CI_ENVIRONMENT_NAME kubernetes $CI_COMMIT_TAG
    - ./scripts/health-check.sh $CI_ENVIRONMENT_NAME $API_URL
```

---

## Support

For issues or questions:
- Check script logs in `../logs/` directory
- Review application logs
- Contact DevOps team
- Open GitHub issue with [SCRIPTS] prefix

## Contributing

When adding or modifying scripts:
1. Follow existing patterns and conventions
2. Add comprehensive error handling
3. Update this README
4. Test in all environments
5. Document all parameters and environment variables

