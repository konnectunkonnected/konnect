# Konnect AWS Infrastructure - Terraform

This directory contains Terraform configurations for deploying the Konnect application infrastructure on AWS.

## Architecture

The infrastructure includes:

- **VPC**: Multi-AZ VPC with public, private, and database subnets
- **ECS Fargate**: Container orchestration for the backend application
- **RDS PostgreSQL**: Managed database with automated backups
- **ElastiCache Redis**: In-memory caching and session storage
- **Application Load Balancer**: HTTPS termination and traffic routing
- **S3**: Object storage for files and logs
- **CloudWatch**: Centralized logging and monitoring
- **IAM**: Least-privilege access control

## Prerequisites

1. **AWS CLI** configured with appropriate credentials
2. **Terraform** >= 1.5
3. **S3 bucket** for Terraform state (update `main.tf` backend configuration)
4. **DynamoDB table** for state locking

## Setup

### 1. Initialize Terraform Backend

```bash
# Create S3 bucket for Terraform state
aws s3api create-bucket \
  --bucket konnect-terraform-state \
  --region ap-southeast-1 \
  --create-bucket-configuration LocationConstraint=ap-southeast-1

# Enable versioning
aws s3api put-bucket-versioning \
  --bucket konnect-terraform-state \
  --versioning-configuration Status=Enabled

# Create DynamoDB table for state locking
aws dynamodb create-table \
  --table-name konnect-terraform-locks \
  --attribute-definitions AttributeName=LockID,AttributeType=S \
  --key-schema AttributeName=LockID,KeyType=HASH \
  --billing-mode PAY_PER_REQUEST \
  --region ap-southeast-1
```

### 2. Configure Variables

```bash
# Copy and edit the example variables file
cp terraform.tfvars.example terraform.tfvars

# Edit terraform.tfvars with your values
vim terraform.tfvars
```

### 3. Deploy Infrastructure

```bash
# Initialize Terraform
terraform init

# Review the plan
terraform plan

# Apply the configuration
terraform apply
```

## Environments

Create workspace for each environment:

```bash
# Development
terraform workspace new development
terraform workspace select development
terraform apply -var-file=development.tfvars

# Staging
terraform workspace new staging
terraform workspace select staging
terraform apply -var-file=staging.tfvars

# Production
terraform workspace new production
terraform workspace select production
terraform apply -var-file=production.tfvars
```

## Cost Optimization

### Development Environment
- Single NAT Gateway
- Smaller instance types (t4g.micro)
- Reduced backup retention (7 days)
- Single-AZ deployments

### Production Environment
- Multi-AZ for high availability
- Auto-scaling enabled
- 30-day backup retention
- Enhanced monitoring

## Security

- All data encrypted at rest and in transit
- Security groups follow least-privilege principle
- Private subnets for application and database layers
- VPC Flow Logs enabled
- CloudWatch monitoring enabled

## Outputs

After deployment, retrieve important outputs:

```bash
terraform output

# Specific output
terraform output rds_endpoint
terraform output alb_dns_name
```

## Maintenance

### Updating Infrastructure

```bash
# Pull latest Terraform modules
terraform get -update

# Plan changes
terraform plan

# Apply updates
terraform apply
```

### Destroying Infrastructure

```bash
# Development/Staging
terraform destroy

# Production (requires approval)
terraform destroy -var="environment=production"
```

## Monitoring

- **CloudWatch Dashboards**: Available in AWS Console
- **ECS Container Insights**: Enabled by default
- **RDS Performance Insights**: Enabled for production
- **VPC Flow Logs**: All traffic logged

## Backup & Recovery

- **RDS**: Automated daily backups with point-in-time recovery
- **ECS**: Task definitions versioned
- **S3**: Versioning enabled for application files
- **Terraform State**: Versioned in S3 with locking

## Troubleshooting

### Common Issues

1. **State Lock**: If state is locked, identify and release:
   ```bash
   terraform force-unlock <LOCK_ID>
   ```

2. **Resource Limits**: Ensure AWS account limits are sufficient:
   ```bash
   aws service-quotas list-service-quotas --service-code ecs
   ```

3. **Network Connectivity**: Verify security group rules and NACL configurations

## Support

For issues or questions:
- Check CloudWatch logs
- Review AWS Console for resource status
- Contact DevOps team

## References

- [Terraform AWS Provider](https://registry.terraform.io/providers/hashicorp/aws/latest/docs)
- [AWS ECS Best Practices](https://docs.aws.amazon.com/AmazonECS/latest/bestpracticesguide/)
- [AWS RDS Best Practices](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/CHAP_BestPractices.html)

