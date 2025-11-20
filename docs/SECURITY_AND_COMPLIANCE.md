# Security and Compliance

## Overview

Security and compliance are critical for Konnect, as we handle sensitive personal information including work permit details, resumes, and employment data. This document outlines our security measures and compliance requirements.

## Security Architecture

### 1. Authentication & Authorization

#### Multi-Factor Authentication (MFA)
- **SMS-based OTP**: Required for sensitive operations
- **Email verification**: Mandatory for all new accounts
- **SingPass integration**: Government-verified identity

#### JWT Token Management
```
Access Token:
- Expiry: 15 minutes
- Storage: Memory only (not localStorage)
- Refresh: Automatic via refresh token

Refresh Token:
- Expiry: 7 days
- Storage: HttpOnly cookie
- Rotation: New token on each refresh
```

#### Role-Based Access Control (RBAC)
```
Roles:
├── Job Seeker
│   ├── View jobs
│   ├── Apply to jobs
│   ├── Manage own profile
│   └── View own applications
├── Employer
│   ├── Post jobs
│   ├── View applications
│   ├── Message candidates
│   └── Manage company profile
└── Admin
    ├── All employer permissions
    ├── User management
    ├── Content moderation
    └── Platform analytics
```

#### Session Management
- **Session timeout**: 30 minutes of inactivity
- **Concurrent sessions**: Maximum 3 devices
- **Session invalidation**: On password change or logout
- **Device tracking**: Track and display active sessions

### 2. Data Protection

#### Encryption at Rest
- **Database**: AES-256 encryption for all data
- **S3 Storage**: Server-side encryption (SSE-S3)
- **Backups**: Encrypted with AWS KMS
- **Sensitive Fields**: Additional application-level encryption
  - Work permit numbers
  - NRIC/FIN numbers
  - Phone numbers
  - Salary information

#### Encryption in Transit
- **TLS 1.3**: All connections use TLS 1.3
- **HSTS**: HTTP Strict Transport Security enabled
- **Certificate Pinning**: For mobile apps
- **Perfect Forward Secrecy**: Enabled on all endpoints

#### Data Masking
```typescript
// Example: Mask sensitive data in logs
const maskWorkPermit = (permitNumber: string) => {
  return permitNumber.replace(/^(.{2})(.*)(.{2})$/, '$1****$3');
  // S1234567A → S1****7A
};

// Mask in API responses for non-owners
const maskSalary = (salary: number, isOwner: boolean) => {
  if (isOwner) return salary;
  return Math.round(salary / 500) * 500; // Round to nearest 500
};
```

#### Personal Identifiable Information (PII) Protection
- **Minimal Collection**: Only collect necessary data
- **Purpose Limitation**: Use data only for stated purposes
- **Data Minimization**: Delete unnecessary data
- **Access Controls**: Strict access to PII
- **Audit Logs**: Log all PII access

### 3. API Security

#### Rate Limiting
```
Tier 1 - Unauthenticated:
- 20 requests/minute per IP
- 100 requests/hour per IP

Tier 2 - Authenticated Users:
- 100 requests/minute per user
- 1,000 requests/hour per user

Tier 3 - Premium Users:
- 500 requests/minute per user
- 5,000 requests/hour per user

Tier 4 - API Partners:
- 1,000 requests/minute per API key
- 10,000 requests/hour per API key
```

#### Input Validation
```typescript
// Example: Zod schema for job posting
const jobSchema = z.object({
  title: z.string().min(5).max(100),
  description: z.string().min(50).max(5000),
  salaryMin: z.number().min(0).max(1000000),
  salaryMax: z.number().min(0).max(1000000),
  location: z.string().min(2).max(100),
  jobType: z.enum(['full_time', 'part_time', 'contract', 'temporary']),
  // ... more fields
}).refine(data => data.salaryMax >= data.salaryMin, {
  message: "Max salary must be greater than min salary"
});
```

#### SQL Injection Prevention
- **Parameterized Queries**: All queries use Prisma ORM
- **Input Sanitization**: Validate and sanitize all inputs
- **Least Privilege**: Database users have minimal permissions

#### XSS Prevention
```typescript
// Content Security Policy
const csp = {
  'default-src': ["'self'"],
  'script-src': ["'self'", "'unsafe-inline'", 'https://cdn.example.com'],
  'style-src': ["'self'", "'unsafe-inline'"],
  'img-src': ["'self'", 'data:', 'https:'],
  'font-src': ["'self'", 'data:'],
  'connect-src': ["'self'", 'https://api.konnect.sg'],
  'frame-ancestors': ["'none'"],
};
```

#### CSRF Protection
- **CSRF Tokens**: Required for all state-changing operations
- **SameSite Cookies**: Set to 'Strict' or 'Lax'
- **Origin Validation**: Verify Origin and Referer headers

### 4. File Upload Security

#### Resume/Document Upload
```typescript
const allowedMimeTypes = [
  'application/pdf',
  'application/msword',
  'application/vnd.openxmlformats-officedocument.wordprocessingml.document'
];

const maxFileSize = 5 * 1024 * 1024; // 5MB

const validateFile = (file: File) => {
  // Check file size
  if (file.size > maxFileSize) {
    throw new Error('File too large');
  }
  
  // Check MIME type
  if (!allowedMimeTypes.includes(file.type)) {
    throw new Error('Invalid file type');
  }
  
  // Scan for malware (integrate with ClamAV or similar)
  await scanForMalware(file);
  
  // Generate unique filename
  const filename = `${uuid()}.${getExtension(file.name)}`;
  
  return filename;
};
```

#### Image Upload
```typescript
const allowedImageTypes = ['image/jpeg', 'image/png', 'image/webp'];
const maxImageSize = 2 * 1024 * 1024; // 2MB

const processImage = async (file: File) => {
  // Validate
  validateImageFile(file);
  
  // Strip EXIF data (remove location, camera info)
  const strippedImage = await stripExif(file);
  
  // Resize and optimize
  const optimizedImage = await sharp(strippedImage)
    .resize(800, 800, { fit: 'inside' })
    .jpeg({ quality: 80 })
    .toBuffer();
  
  // Upload to S3
  return await uploadToS3(optimizedImage);
};
```

### 5. Infrastructure Security

#### Network Security
- **VPC**: Isolated Virtual Private Cloud
- **Security Groups**: Whitelist-based firewall rules
- **Private Subnets**: Database and cache in private subnets
- **NAT Gateway**: Outbound internet access for private subnets
- **WAF**: Web Application Firewall for DDoS protection

#### Container Security
```dockerfile
# Use minimal base image
FROM node:20-alpine

# Run as non-root user
RUN addgroup -g 1001 -S nodejs
RUN adduser -S nextjs -u 1001
USER nextjs

# Copy only necessary files
COPY --chown=nextjs:nodejs . .

# Set read-only filesystem
RUN chmod -R 555 /app

# Health check
HEALTHCHECK --interval=30s --timeout=3s \
  CMD node healthcheck.js
```

#### Secrets Management
- **AWS Secrets Manager**: Store sensitive credentials
- **Environment Variables**: Never commit to Git
- **Rotation**: Automatic secret rotation every 90 days
- **Access Control**: IAM policies for secret access

### 6. Monitoring & Incident Response

#### Security Monitoring
```typescript
// Log security events
const securityLogger = {
  loginAttempt: (userId, success, ip) => {
    log.info('LOGIN_ATTEMPT', { userId, success, ip, timestamp });
  },
  
  failedLogin: (email, ip) => {
    log.warn('FAILED_LOGIN', { email, ip, timestamp });
    
    // Alert after 5 failed attempts
    if (getFailedAttempts(ip) >= 5) {
      alert.send('SUSPICIOUS_ACTIVITY', { ip });
    }
  },
  
  dataAccess: (userId, resource, action) => {
    log.info('DATA_ACCESS', { userId, resource, action, timestamp });
  },
  
  privilegeEscalation: (userId, fromRole, toRole) => {
    log.warn('PRIVILEGE_CHANGE', { userId, fromRole, toRole, timestamp });
    alert.send('PRIVILEGE_CHANGE', { userId, fromRole, toRole });
  }
};
```

#### Incident Response Plan
```
1. Detection
   - Automated alerts via Datadog/Sentry
   - User reports via security@konnect.sg
   - Security audits

2. Containment
   - Isolate affected systems
   - Revoke compromised credentials
   - Block malicious IPs

3. Investigation
   - Analyze logs and traces
   - Identify root cause
   - Assess impact

4. Remediation
   - Patch vulnerabilities
   - Restore from backups if needed
   - Update security measures

5. Communication
   - Notify affected users within 72 hours
   - Report to authorities if required
   - Public disclosure if necessary

6. Post-Mortem
   - Document incident
   - Identify lessons learned
   - Update security procedures
```

---

## Compliance

### 1. Personal Data Protection Act (PDPA) - Singapore

#### Data Collection
- **Consent**: Obtain explicit consent before collecting data
- **Purpose**: Clearly state purpose of data collection
- **Notification**: Inform users about data practices

#### Data Usage
- **Purpose Limitation**: Use data only for stated purposes
- **Accuracy**: Ensure data is accurate and up-to-date
- **Protection**: Implement security measures

#### Data Access & Correction
- **Access Requests**: Respond within 30 days
- **Correction Requests**: Update incorrect data promptly
- **Withdrawal**: Allow users to withdraw consent

#### Data Retention & Disposal
```typescript
const retentionPolicies = {
  activeUsers: 'Indefinite (while account is active)',
  inactiveUsers: '2 years after last login',
  jobPostings: '6 months after closing',
  applications: '7 years (employment records)',
  paymentRecords: '7 years (tax requirements)',
  logs: '90 days',
  backups: '30 days'
};

// Automated data deletion
const deleteInactiveUsers = async () => {
  const twoYearsAgo = new Date();
  twoYearsAgo.setFullYear(twoYearsAgo.getFullYear() - 2);
  
  const inactiveUsers = await prisma.user.findMany({
    where: {
      lastLoginAt: { lt: twoYearsAgo },
      deletionScheduledAt: null
    }
  });
  
  for (const user of inactiveUsers) {
    // Notify user before deletion
    await sendDeletionNotice(user);
    
    // Schedule deletion in 30 days
    await prisma.user.update({
      where: { id: user.id },
      data: { deletionScheduledAt: addDays(new Date(), 30) }
    });
  }
};
```

#### Data Breach Notification
- **Timeline**: Notify PDPC within 72 hours
- **User Notification**: Inform affected users promptly
- **Documentation**: Maintain breach records

### 2. Employment Act - Singapore

#### Work Permit Verification
- **MOM Integration**: Verify work permit status with MOM
- **Expiry Tracking**: Alert users before permit expiry
- **Compliance**: Ensure employers hire legally

#### Salary Transparency
- **Minimum Wage**: Enforce minimum wage requirements
- **Salary Disclosure**: Require salary ranges in job postings
- **Fair Employment**: Prevent discriminatory practices

### 3. General Data Protection Regulation (GDPR) - EU

(If we have EU users in the future)

#### Right to Access
- **Data Export**: Provide user data in machine-readable format
- **Timeline**: Respond within 30 days

#### Right to Erasure
- **Delete Account**: Allow users to delete their account
- **Data Removal**: Remove all personal data
- **Exceptions**: Retain data required by law

#### Right to Portability
- **Data Export**: Export data in JSON/CSV format
- **Transfer**: Allow transfer to other platforms

### 4. Payment Card Industry Data Security Standard (PCI DSS)

#### Compliance Strategy
- **No Card Storage**: Never store credit card numbers
- **Stripe Integration**: Use Stripe for all payment processing
- **Tokenization**: Use Stripe tokens for recurring payments
- **Secure Forms**: Use Stripe Elements for card input

---

## Security Checklist

### Development
- [ ] Code review for all changes
- [ ] Security linting (ESLint security plugins)
- [ ] Dependency scanning (npm audit, Snyk)
- [ ] Secret scanning (GitGuardian)
- [ ] SAST (Static Application Security Testing)

### Pre-Production
- [ ] Penetration testing
- [ ] Vulnerability scanning
- [ ] Load testing
- [ ] Security audit
- [ ] Compliance review

### Production
- [ ] SSL/TLS certificates valid
- [ ] Firewall rules configured
- [ ] Monitoring and alerting active
- [ ] Backup and recovery tested
- [ ] Incident response plan documented
- [ ] Security training for team

### Ongoing
- [ ] Monthly security reviews
- [ ] Quarterly penetration tests
- [ ] Annual compliance audits
- [ ] Regular dependency updates
- [ ] Security awareness training

---

## Security Contacts

- **Security Issues**: security@konnect.sg
- **Data Protection Officer**: dpo@konnect.sg
- **Bug Bounty**: bugbounty@konnect.sg

## Responsible Disclosure

We welcome security researchers to report vulnerabilities:

1. **Email**: security@konnect.sg
2. **PGP Key**: Available at https://konnect.sg/.well-known/pgp-key.txt
3. **Response Time**: Within 48 hours
4. **Reward**: Bug bounty program (coming soon)

**Please do not**:
- Publicly disclose vulnerabilities before we've had a chance to fix them
- Access or modify user data
- Perform DoS attacks
- Spam or social engineer our users

---

## References

- [PDPA Singapore](https://www.pdpc.gov.sg/)
- [MOM Employment Act](https://www.mom.gov.sg/employment-practices/employment-act)
- [OWASP Top 10](https://owasp.org/www-project-top-ten/)
- [CIS Benchmarks](https://www.cisecurity.org/cis-benchmarks/)
- [NIST Cybersecurity Framework](https://www.nist.gov/cyberframework)

