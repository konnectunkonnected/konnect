# Konnect - Operations Manual

This manual provides operational procedures for running and maintaining the Konnect platform.

## 📋 Table of Contents

1. [Daily Operations](#daily-operations)
2. [Monitoring](#monitoring)
3. [Incident Response](#incident-response)
4. [Common Issues](#common-issues)
5. [Maintenance Procedures](#maintenance-procedures)
6. [Disaster Recovery](#disaster-recovery)

---

## 📅 Daily Operations

### Morning Checklist

1. **Check System Health**
   ```bash
   # Check backend health
   curl https://api.konnect.sg/actuator/health
   
   # Check database
   docker-compose exec postgres pg_isready
   
   # Check disk space
   df -h
   ```

2. **Review Overnight Logs**
   ```bash
   # Check for errors
   docker-compose logs backend --since 24h | grep ERROR
   
   # Check for warnings
   docker-compose logs backend --since 24h | grep WARN
   ```

3. **Check Key Metrics**
   - User registrations (last 24h)
   - Job postings (last 24h)
   - Applications submitted (last 24h)
   - Error rate
   - Response times

4. **Review Alerts**
   - Check monitoring dashboard
   - Review any triggered alerts
   - Acknowledge or resolve alerts

### Weekly Tasks

- [ ] Review and analyze weekly metrics
- [ ] Check database backup integrity
- [ ] Review security logs
- [ ] Update dependencies (if needed)
- [ ] Review and close resolved incidents
- [ ] Team sync meeting

### Monthly Tasks

- [ ] Review and optimize database performance
- [ ] Analyze cost and usage trends
- [ ] Review and update documentation
- [ ] Security audit
- [ ] Disaster recovery drill
- [ ] Review and update on-call rotation

---

## 📊 Monitoring

### Key Metrics to Monitor

#### Application Metrics
- **Response Time**: P50, P95, P99
- **Error Rate**: 4xx and 5xx errors
- **Request Rate**: Requests per second
- **Active Users**: Current active sessions
- **Database Connections**: Active connections

#### Infrastructure Metrics
- **CPU Usage**: Target <70%
- **Memory Usage**: Target <80%
- **Disk Usage**: Target <80%
- **Network I/O**: Bandwidth usage
- **Database Performance**: Query time, connections

#### Business Metrics
- **User Registrations**: Daily/Weekly/Monthly
- **Job Postings**: Daily/Weekly/Monthly
- **Applications**: Daily/Weekly/Monthly
- **Conversion Rate**: Registration to application
- **User Engagement**: DAU/MAU ratio

### Monitoring Tools

#### Prometheus Queries

```promql
# Average response time
rate(http_server_requests_seconds_sum[5m]) / rate(http_server_requests_seconds_count[5m])

# Error rate
rate(http_server_requests_seconds_count{status=~"5.."}[5m])

# Request rate
rate(http_server_requests_seconds_count[5m])

# JVM memory usage
jvm_memory_used_bytes / jvm_memory_max_bytes
```

#### Log Queries

```bash
# Find errors in last hour
docker-compose logs backend --since 1h | grep ERROR

# Count errors by type
docker-compose logs backend --since 24h | grep ERROR | awk '{print $NF}' | sort | uniq -c

# Find slow requests (>2s)
docker-compose logs backend --since 1h | grep "Duration:" | awk '$NF > 2000'
```

---

## 🚨 Incident Response

### Severity Levels

#### P0 - Critical (Response: Immediate)
- Complete service outage
- Data loss or corruption
- Security breach
- Payment system down

#### P1 - High (Response: <1 hour)
- Partial service outage
- Major feature not working
- Performance degradation (>50%)
- Database issues

#### P2 - Medium (Response: <4 hours)
- Minor feature not working
- Performance degradation (<50%)
- Non-critical errors

#### P3 - Low (Response: <24 hours)
- Cosmetic issues
- Feature requests
- Documentation updates

### Incident Response Process

1. **Detect**
   - Alert triggered
   - User report
   - Monitoring dashboard

2. **Assess**
   - Determine severity
   - Identify affected users
   - Estimate impact

3. **Respond**
   - Acknowledge incident
   - Notify stakeholders
   - Begin investigation

4. **Resolve**
   - Implement fix
   - Verify resolution
   - Monitor for recurrence

5. **Document**
   - Write incident report
   - Conduct post-mortem
   - Update runbooks

### Communication Templates

#### User Communication (Service Outage)
```
Subject: Konnect Service Update

We are currently experiencing technical difficulties with the Konnect platform. 
Our team is actively working to resolve the issue.

Status: Investigating
Impact: [Describe impact]
ETA: [Estimated resolution time]

We apologize for the inconvenience and will provide updates every 30 minutes.

- Konnect Team
```

#### Internal Communication (Incident Alert)
```
INCIDENT ALERT - P[X]

Service: [Service name]
Issue: [Brief description]
Impact: [User impact]
Started: [Time]
Assigned: [Team member]

Status updates: #incident-[number]
```

---

## 🔧 Common Issues

### Issue: Backend Not Responding

**Symptoms:**
- Health check fails
- 502/503 errors
- Timeout errors

**Diagnosis:**
```bash
# Check if container is running
docker-compose ps

# Check logs
docker-compose logs backend --tail=100

# Check resource usage
docker stats
```

**Resolution:**
```bash
# Restart backend
docker-compose restart backend

# If that doesn't work, rebuild
docker-compose up -d --build backend
```

### Issue: Database Connection Errors

**Symptoms:**
- "Connection refused" errors
- "Too many connections" errors
- Slow queries

**Diagnosis:**
```bash
# Check database status
docker-compose exec postgres pg_isready

# Check active connections
docker-compose exec postgres psql -U konnect_user -d konnect -c "SELECT count(*) FROM pg_stat_activity;"

# Check slow queries
docker-compose exec postgres psql -U konnect_user -d konnect -c "SELECT query, mean_exec_time FROM pg_stat_statements ORDER BY mean_exec_time DESC LIMIT 10;"
```

**Resolution:**
```bash
# Restart database (last resort)
docker-compose restart postgres

# Increase connection pool size in application.yml
# maximum-pool-size: 20 -> 30

# Kill long-running queries
docker-compose exec postgres psql -U konnect_user -d konnect -c "SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE state = 'active' AND query_start < now() - interval '5 minutes';"
```

### Issue: High Memory Usage

**Symptoms:**
- OOM errors
- Slow performance
- Container restarts

**Diagnosis:**
```bash
# Check memory usage
docker stats

# Check JVM heap usage
curl http://localhost:8080/actuator/metrics/jvm.memory.used

# Check for memory leaks
docker-compose exec backend jmap -heap 1
```

**Resolution:**
```bash
# Increase JVM heap size
# Edit docker-compose.yml
environment:
  JAVA_OPTS: "-Xmx2g -Xms512m"

# Restart backend
docker-compose restart backend
```

### Issue: Slow API Response

**Symptoms:**
- Response time >2s
- Timeout errors
- User complaints

**Diagnosis:**
```bash
# Check response times
curl -w "@curl-format.txt" -o /dev/null -s https://api.konnect.sg/api/jobs

# Check database query performance
docker-compose exec postgres psql -U konnect_user -d konnect -c "SELECT query, mean_exec_time, calls FROM pg_stat_statements ORDER BY mean_exec_time DESC LIMIT 10;"

# Check for missing indexes
docker-compose exec postgres psql -U konnect_user -d konnect -c "SELECT schemaname, tablename, attname, n_distinct, correlation FROM pg_stats WHERE schemaname = 'public' ORDER BY abs(correlation) DESC;"
```

**Resolution:**
```bash
# Add missing indexes
# Optimize slow queries
# Enable caching
# Scale horizontally
```

---

## 🔄 Maintenance Procedures

### Database Backup

**Manual Backup:**
```bash
# Create backup
docker-compose exec postgres pg_dump -U konnect_user konnect > backup_$(date +%Y%m%d_%H%M%S).sql

# Compress backup
gzip backup_*.sql

# Upload to S3
aws s3 cp backup_*.sql.gz s3://konnect-backups/
```

**Restore from Backup:**
```bash
# Download from S3
aws s3 cp s3://konnect-backups/backup_YYYYMMDD_HHMMSS.sql.gz .

# Decompress
gunzip backup_*.sql.gz

# Restore
docker-compose exec -T postgres psql -U konnect_user konnect < backup_*.sql
```

### Database Migration

**Apply Migration:**
```bash
# Check current version
docker-compose exec backend ./mvnw flyway:info

# Apply migrations
docker-compose exec backend ./mvnw flyway:migrate

# Verify
docker-compose exec backend ./mvnw flyway:info
```

**Rollback Migration:**
```bash
# Flyway doesn't support automatic rollback
# Manual rollback required
docker-compose exec postgres psql -U konnect_user konnect < rollback_script.sql
```

### Application Update

**Zero-Downtime Deployment:**
```bash
# Pull latest image
docker-compose pull backend

# Start new container
docker-compose up -d --no-deps --scale backend=2 backend

# Wait for health check
sleep 30

# Stop old container
docker-compose up -d --no-deps --scale backend=1 backend
```

### SSL Certificate Renewal

**Using Let's Encrypt:**
```bash
# Renew certificate
certbot renew

# Reload nginx
docker-compose exec nginx nginx -s reload
```

---

## 🆘 Disaster Recovery

### Scenarios

#### Scenario 1: Complete Data Loss

**Recovery Steps:**
1. Provision new database server
2. Restore from latest backup
3. Apply any missing migrations
4. Verify data integrity
5. Update application configuration
6. Restart services
7. Verify functionality

**RTO (Recovery Time Objective):** 4 hours
**RPO (Recovery Point Objective):** 24 hours

#### Scenario 2: Region Outage

**Recovery Steps:**
1. Failover to backup region
2. Update DNS records
3. Verify services are running
4. Monitor for issues
5. Communicate with users

**RTO:** 1 hour
**RPO:** 1 hour

#### Scenario 3: Security Breach

**Recovery Steps:**
1. Isolate affected systems
2. Assess damage
3. Notify authorities (if required)
4. Reset all credentials
5. Apply security patches
6. Restore from clean backup
7. Conduct security audit
8. Notify affected users

**RTO:** 8 hours
**RPO:** Varies

### Disaster Recovery Drill

**Quarterly Drill Checklist:**
- [ ] Simulate database failure
- [ ] Restore from backup
- [ ] Verify data integrity
- [ ] Test failover procedures
- [ ] Document lessons learned
- [ ] Update procedures

---

## 📞 Contacts

### On-Call Rotation
- **Primary:** [Name] - [Phone]
- **Secondary:** [Name] - [Phone]
- **Manager:** [Name] - [Phone]

### Escalation
1. On-call engineer
2. Team lead
3. Engineering manager
4. CTO

### External Contacts
- **AWS Support:** [Account number]
- **Database Admin:** [Contact]
- **Security Team:** [Contact]

---

## 📚 Additional Resources

- [Deployment Guide](DEPLOYMENT_GUIDE.md)
- [Production Checklist](PRODUCTION_CHECKLIST.md)
- [API Documentation](http://localhost:8080/swagger-ui.html)
- [Monitoring Dashboard](https://grafana.konnect.sg)
- [Log Aggregation](https://logs.konnect.sg)

---

**Remember:** When in doubt, escalate! It's better to involve more people than to make the situation worse.

