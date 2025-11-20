# Konnect - Production Deployment Guide

This guide covers deploying the Konnect platform to production environments.

## 📋 Table of Contents

1. [Pre-Deployment Checklist](#pre-deployment-checklist)
2. [Environment Setup](#environment-setup)
3. [Database Setup](#database-setup)
4. [Backend Deployment](#backend-deployment)
5. [Mobile App Deployment](#mobile-app-deployment)
6. [Monitoring & Maintenance](#monitoring--maintenance)
7. [Troubleshooting](#troubleshooting)

---

## 🔍 Pre-Deployment Checklist

### Security
- [ ] Change all default passwords
- [ ] Generate strong JWT secret (min 256 bits)
- [ ] Configure HTTPS/SSL certificates
- [ ] Set up firewall rules
- [ ] Enable database encryption at rest
- [ ] Configure CORS for production domains only
- [ ] Review and update security headers
- [ ] Set up rate limiting
- [ ] Enable audit logging

### Infrastructure
- [ ] Provision production servers
- [ ] Set up PostgreSQL database
- [ ] Configure backup strategy
- [ ] Set up CDN for static assets
- [ ] Configure email service (SendGrid/AWS SES)
- [ ] Set up AWS S3 for file uploads
- [ ] Configure monitoring tools
- [ ] Set up log aggregation

### Configuration
- [ ] Create production environment variables
- [ ] Configure database connection pooling
- [ ] Set up Redis for caching (optional)
- [ ] Configure external services (AWS, email, etc.)
- [ ] Update API URLs in mobile app
- [ ] Test all integrations

---

## 🌍 Environment Setup

### Option 1: Docker Deployment (Recommended)

#### Prerequisites
- Docker 20.10+
- Docker Compose 2.0+
- 2GB+ RAM
- 20GB+ disk space

#### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/konnect.git
   cd konnect
   ```

2. **Create environment file**
   ```bash
   cp .env.example .env
   ```

3. **Edit .env file with production values**
   ```bash
   nano .env
   ```
   
   Required variables:
   ```env
   DB_PASSWORD=your_secure_database_password
   JWT_SECRET=your-256-bit-secret-key
   MAIL_HOST=smtp.gmail.com
   MAIL_USERNAME=your-email@gmail.com
   MAIL_PASSWORD=your-email-password
   AWS_ACCESS_KEY_ID=your-aws-key
   AWS_SECRET_ACCESS_KEY=your-aws-secret
   AWS_S3_BUCKET_NAME=konnect-uploads
   CORS_ALLOWED_ORIGINS=https://konnect.sg
   ```

4. **Build and start services**
   ```bash
   docker-compose up -d
   ```

5. **Check service health**
   ```bash
   docker-compose ps
   docker-compose logs -f backend
   ```

6. **Verify deployment**
   ```bash
   curl http://localhost:8080/actuator/health
   ```

### Option 2: Manual Deployment

#### Server Requirements
- Ubuntu 22.04 LTS or similar
- Java 17+
- PostgreSQL 15+
- 4GB+ RAM
- 40GB+ disk space

#### Backend Deployment

1. **Install Java 17**
   ```bash
   sudo apt update
   sudo apt install openjdk-17-jdk -y
   java -version
   ```

2. **Install PostgreSQL**
   ```bash
   sudo apt install postgresql postgresql-contrib -y
   sudo systemctl start postgresql
   sudo systemctl enable postgresql
   ```

3. **Create database and user**
   ```bash
   sudo -u postgres psql
   ```
   ```sql
   CREATE DATABASE konnect;
   CREATE USER konnect_user WITH PASSWORD 'your_secure_password';
   GRANT ALL PRIVILEGES ON DATABASE konnect TO konnect_user;
   \q
   ```

4. **Build the application**
   ```bash
   cd backend
   ./mvnw clean package -DskipTests
   ```

5. **Create systemd service**
   ```bash
   sudo nano /etc/systemd/system/konnect-backend.service
   ```
   
   ```ini
   [Unit]
   Description=Konnect Backend Service
   After=postgresql.service
   
   [Service]
   Type=simple
   User=konnect
   WorkingDirectory=/opt/konnect/backend
   ExecStart=/usr/bin/java -jar /opt/konnect/backend/target/konnect-backend-1.0.0.jar
   Environment="SPRING_PROFILES_ACTIVE=prod"
   Environment="DATABASE_URL=jdbc:postgresql://localhost:5432/konnect"
   Environment="DATABASE_USERNAME=konnect_user"
   Environment="DATABASE_PASSWORD=your_secure_password"
   Environment="JWT_SECRET=your-256-bit-secret-key"
   Restart=always
   RestartSec=10
   
   [Install]
   WantedBy=multi-user.target
   ```

6. **Start the service**
   ```bash
   sudo systemctl daemon-reload
   sudo systemctl start konnect-backend
   sudo systemctl enable konnect-backend
   sudo systemctl status konnect-backend
   ```

---

## 🗄️ Database Setup

### Initial Migration

The application uses Flyway for database migrations. On first startup, it will automatically:
1. Create all tables
2. Set up indexes
3. Insert default roles

### Manual Migration

If you need to run migrations manually:

```bash
cd backend
./mvnw flyway:migrate -Dflyway.url=jdbc:postgresql://localhost:5432/konnect \
  -Dflyway.user=konnect_user \
  -Dflyway.password=your_password
```

### Backup Strategy

#### Automated Daily Backups

Create a backup script:

```bash
sudo nano /opt/konnect/scripts/backup-db.sh
```

```bash
#!/bin/bash
BACKUP_DIR="/opt/konnect/backups"
DATE=$(date +%Y%m%d_%H%M%S)
FILENAME="konnect_backup_$DATE.sql.gz"

mkdir -p $BACKUP_DIR

pg_dump -U konnect_user -h localhost konnect | gzip > "$BACKUP_DIR/$FILENAME"

# Keep only last 30 days of backups
find $BACKUP_DIR -name "konnect_backup_*.sql.gz" -mtime +30 -delete

echo "Backup completed: $FILENAME"
```

```bash
chmod +x /opt/konnect/scripts/backup-db.sh
```

Add to crontab:
```bash
sudo crontab -e
```

```
0 2 * * * /opt/konnect/scripts/backup-db.sh >> /var/log/konnect-backup.log 2>&1
```

#### Restore from Backup

```bash
gunzip -c /opt/konnect/backups/konnect_backup_YYYYMMDD_HHMMSS.sql.gz | \
  psql -U konnect_user -h localhost konnect
```

---

## 🚀 Backend Deployment

### Using Docker

Already covered in Environment Setup section.

### Using Cloud Platforms

#### AWS Elastic Beanstalk

1. **Install EB CLI**
   ```bash
   pip install awsebcli
   ```

2. **Initialize EB**
   ```bash
   cd backend
   eb init -p docker konnect-backend
   ```

3. **Create environment**
   ```bash
   eb create konnect-prod --database.engine postgres
   ```

4. **Set environment variables**
   ```bash
   eb setenv SPRING_PROFILES_ACTIVE=prod \
     JWT_SECRET=your-secret \
     DATABASE_URL=jdbc:postgresql://your-rds-endpoint:5432/konnect
   ```

5. **Deploy**
   ```bash
   eb deploy
   ```

#### Heroku

1. **Install Heroku CLI**
   ```bash
   curl https://cli-assets.heroku.com/install.sh | sh
   ```

2. **Login and create app**
   ```bash
   heroku login
   heroku create konnect-backend
   ```

3. **Add PostgreSQL**
   ```bash
   heroku addons:create heroku-postgresql:standard-0
   ```

4. **Set environment variables**
   ```bash
   heroku config:set SPRING_PROFILES_ACTIVE=prod
   heroku config:set JWT_SECRET=your-secret
   ```

5. **Deploy**
   ```bash
   git push heroku main
   ```

#### DigitalOcean App Platform

1. Connect your GitHub repository
2. Select "Docker" as build type
3. Set environment variables in the dashboard
4. Deploy

---

## 📱 Mobile App Deployment

### iOS Deployment

#### Prerequisites
- Mac with Xcode 14+
- Apple Developer Account ($99/year)
- EAS CLI: `npm install -g eas-cli`

#### Steps

1. **Configure app.json for production**
   ```json
   {
     "expo": {
       "extra": {
         "apiUrl": "https://api.konnect.sg/api"
       }
     }
   }
   ```

2. **Login to EAS**
   ```bash
   cd mobile
   eas login
   ```

3. **Configure EAS**
   ```bash
   eas build:configure
   ```

4. **Build for iOS**
   ```bash
   eas build --platform ios
   ```

5. **Submit to App Store**
   ```bash
   eas submit --platform ios
   ```

### Android Deployment

#### Prerequisites
- EAS CLI: `npm install -g eas-cli`
- Google Play Developer Account ($25 one-time)

#### Steps

1. **Build for Android**
   ```bash
   cd mobile
   eas build --platform android
   ```

2. **Submit to Play Store**
   ```bash
   eas submit --platform android
   ```

### Over-The-Air (OTA) Updates

For quick updates without app store review:

```bash
cd mobile
eas update --branch production --message "Bug fixes"
```

---

## 📊 Monitoring & Maintenance

### Health Checks

The backend exposes health check endpoints:

- **Health**: `GET /actuator/health`
- **Info**: `GET /actuator/info`
- **Metrics**: `GET /actuator/metrics`
- **Prometheus**: `GET /actuator/prometheus`

### Monitoring Tools

#### Prometheus + Grafana

1. **Install Prometheus**
   ```yaml
   # prometheus.yml
   scrape_configs:
     - job_name: 'konnect-backend'
       metrics_path: '/actuator/prometheus'
       static_configs:
         - targets: ['localhost:8080']
   ```

2. **Install Grafana**
   ```bash
   docker run -d -p 3000:3000 grafana/grafana
   ```

3. **Add Prometheus data source in Grafana**
4. **Import Spring Boot dashboard** (ID: 4701)

### Log Management

#### Using ELK Stack

1. **Filebeat** - Collect logs
2. **Logstash** - Process logs
3. **Elasticsearch** - Store logs
4. **Kibana** - Visualize logs

#### Using Cloud Services

- **AWS CloudWatch**
- **Google Cloud Logging**
- **Datadog**
- **New Relic**

### Alerts

Set up alerts for:
- High error rates (>5%)
- Slow response times (>2s)
- High CPU usage (>80%)
- High memory usage (>85%)
- Database connection pool exhaustion
- Disk space low (<10%)

---

## 🔧 Troubleshooting

### Backend Issues

**Problem: Application won't start**
```bash
# Check logs
docker-compose logs backend
# or
sudo journalctl -u konnect-backend -f
```

**Problem: Database connection failed**
- Verify PostgreSQL is running
- Check credentials
- Verify network connectivity
- Check firewall rules

**Problem: High memory usage**
- Adjust JVM heap size: `-Xmx2g -Xms512m`
- Check for memory leaks
- Review database connection pool settings

### Database Issues

**Problem: Slow queries**
```sql
-- Find slow queries
SELECT query, mean_exec_time, calls
FROM pg_stat_statements
ORDER BY mean_exec_time DESC
LIMIT 10;
```

**Problem: Connection pool exhausted**
- Increase `maximum-pool-size` in application.yml
- Check for connection leaks
- Review long-running transactions

### Mobile App Issues

**Problem: Cannot connect to API**
- Verify API URL in app.json
- Check CORS settings
- Verify SSL certificate
- Check network connectivity

---

## 📞 Support

For deployment issues:
- Email: devops@konnect.sg
- Slack: #konnect-deployment
- Documentation: https://docs.konnect.sg

---

## ✅ Post-Deployment Checklist

- [ ] Verify all services are running
- [ ] Test user registration and login
- [ ] Test job posting and application
- [ ] Verify email notifications
- [ ] Test file uploads
- [ ] Check monitoring dashboards
- [ ] Verify backups are running
- [ ] Test disaster recovery procedure
- [ ] Update DNS records
- [ ] Configure SSL certificates
- [ ] Set up CDN
- [ ] Enable caching
- [ ] Run load tests
- [ ] Document any custom configurations

---

**Congratulations! Your Konnect platform is now production-ready!** 🎉

