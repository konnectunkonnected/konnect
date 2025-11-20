# Konnect Kubernetes Manifests

Kubernetes deployment configurations using Kustomize for multi-environment management.

## Structure

```
kubernetes/
├── base/                     # Base configurations
│   ├── namespace.yaml
│   ├── backend-deployment.yaml
│   ├── configmap.yaml
│   ├── secrets.yaml
│   ├── ingress.yaml
│   ├── hpa.yaml
│   ├── pdb.yaml
│   └── kustomization.yaml
└── overlays/                 # Environment-specific overlays
    ├── development/
    ├── staging/
    └── production/
```

## Prerequisites

1. **Kubernetes cluster** (EKS, GKE, AKS, or self-managed)
2. **kubectl** CLI tool
3. **kustomize** (built into kubectl 1.14+)
4. **NGINX Ingress Controller**
5. **cert-manager** (for TLS certificates)
6. **Metrics Server** (for HPA)

## Quick Start

### 1. Install Prerequisites

```bash
# NGINX Ingress Controller
kubectl apply -f https://raw.githubusercontent.com/kubernetes/ingress-nginx/main/deploy/static/provider/cloud/deploy.yaml

# cert-manager
kubectl apply -f https://github.com/cert-manager/cert-manager/releases/download/v1.13.0/cert-manager.yaml

# Metrics Server (if not already installed)
kubectl apply -f https://github.com/kubernetes-sigs/metrics-server/releases/latest/download/components.yaml
```

### 2. Configure Secrets

```bash
# Create namespace
kubectl create namespace konnect-prod

# Create secrets (use external secrets management in production)
kubectl create secret generic konnect-secrets \
  --from-literal=db-host=your-db-host \
  --from-literal=db-port=5432 \
  --from-literal=db-name=konnect \
  --from-literal=db-username=your-username \
  --from-literal=db-password=your-password \
  --from-literal=redis-host=your-redis-host \
  --from-literal=redis-port=6379 \
  --from-literal=redis-password=your-redis-password \
  --from-literal=jwt-secret=your-jwt-secret \
  --from-literal=aws-access-key=your-aws-key \
  --from-literal=aws-secret-key=your-aws-secret \
  --from-literal=sentry-dsn=your-sentry-dsn \
  --namespace konnect-prod
```

### 3. Deploy Application

```bash
# Development
kubectl apply -k overlays/development

# Staging
kubectl apply -k overlays/staging

# Production
kubectl apply -k overlays/production
```

## Environment Configurations

### Development
- **Replicas**: 1
- **Resources**: Minimal (256Mi RAM, 100m CPU)
- **Auto-scaling**: Disabled
- **Database**: Shared development instance

### Staging
- **Replicas**: 2
- **Resources**: Medium (512Mi RAM, 250m CPU)
- **Auto-scaling**: 2-5 pods
- **Database**: Staging database

### Production
- **Replicas**: 3 minimum
- **Resources**: High (1Gi RAM, 500m CPU)
- **Auto-scaling**: 3-20 pods
- **Database**: Production RDS
- **Network Policies**: Enabled
- **Resource Quotas**: Enforced

## Deployment Commands

### View Resources

```bash
# Preview what will be applied
kubectl kustomize overlays/production

# Get all resources
kubectl get all -n konnect-prod

# Get pod logs
kubectl logs -f deployment/konnect-backend-prod -n konnect-prod
```

### Update Deployment

```bash
# Update image
kubectl set image deployment/konnect-backend-prod \
  backend=your-registry/konnect-backend:v1.1.0 \
  -n konnect-prod

# Rollback
kubectl rollout undo deployment/konnect-backend-prod -n konnect-prod

# View rollout status
kubectl rollout status deployment/konnect-backend-prod -n konnect-prod

# View rollout history
kubectl rollout history deployment/konnect-backend-prod -n konnect-prod
```

### Scale Manually

```bash
# Scale to specific number
kubectl scale deployment/konnect-backend-prod --replicas=5 -n konnect-prod

# View HPA status
kubectl get hpa -n konnect-prod
```

### Debug

```bash
# Exec into pod
kubectl exec -it deployment/konnect-backend-prod -n konnect-prod -- /bin/sh

# Port forward
kubectl port-forward svc/konnect-backend-prod 8080:8080 -n konnect-prod

# View events
kubectl get events -n konnect-prod --sort-by='.lastTimestamp'

# Describe pod
kubectl describe pod <pod-name> -n konnect-prod
```

## Health Checks

The deployment includes three types of probes:

1. **Startup Probe**: Checks if application has started (30 attempts × 10s = 5 minutes)
2. **Liveness Probe**: Restarts pod if unhealthy
3. **Readiness Probe**: Removes pod from service if not ready

Endpoints:
- `/actuator/health` - Overall health
- `/actuator/health/liveness` - Liveness check
- `/actuator/health/readiness` - Readiness check

## Monitoring

### Metrics

```bash
# View pod metrics
kubectl top pods -n konnect-prod

# View node metrics
kubectl top nodes
```

### Prometheus Integration

The deployment is annotated for Prometheus scraping:
- Endpoint: `/actuator/prometheus`
- Port: `8080`

## Security

### Network Policies

Production environment includes network policies that:
- Restrict ingress to NGINX Ingress Controller only
- Allow egress to PostgreSQL (5432), Redis (6379), HTTPS (443), DNS (53)

### Pod Security

- Runs as non-root user (UID 1000)
- Read-only root filesystem
- Drops all Linux capabilities
- No privilege escalation

### Secrets Management

**Production Best Practices:**

1. **AWS Secrets Manager** with External Secrets Operator:
   ```bash
   helm install external-secrets external-secrets/external-secrets
   ```

2. **HashiCorp Vault** integration

3. **Sealed Secrets** for GitOps workflows

## Backup & Recovery

### Database Backups

Managed by RDS/Cloud Provider automated backups.

### Configuration Backups

```bash
# Export all resources
kubectl get all,configmap,secret,ingress -n konnect-prod -o yaml > backup.yaml

# Backup specific resource
kubectl get deployment konnect-backend-prod -n konnect-prod -o yaml > deployment-backup.yaml
```

## CI/CD Integration

### GitHub Actions Example

```yaml
- name: Deploy to Kubernetes
  run: |
    kubectl set image deployment/konnect-backend-prod \
      backend=${{ env.IMAGE }}:${{ github.sha }} \
      -n konnect-prod
    
    kubectl rollout status deployment/konnect-backend-prod -n konnect-prod
```

### ArgoCD GitOps

```yaml
apiVersion: argoproj.io/v1alpha1
kind: Application
metadata:
  name: konnect
spec:
  source:
    repoURL: https://github.com/your-org/konnect
    path: kubernetes/overlays/production
    targetRevision: main
  destination:
    server: https://kubernetes.default.svc
    namespace: konnect-prod
  syncPolicy:
    automated:
      prune: true
      selfHeal: true
```

## Troubleshooting

### Common Issues

1. **ImagePullBackOff**
   ```bash
   kubectl describe pod <pod-name> -n konnect-prod
   # Check image name and registry credentials
   ```

2. **CrashLoopBackOff**
   ```bash
   kubectl logs <pod-name> -n konnect-prod --previous
   # Check application logs and health checks
   ```

3. **Pending Pods**
   ```bash
   kubectl describe pod <pod-name> -n konnect-prod
   # Check resource availability and node selectors
   ```

### Health Check Failures

```bash
# Check startup probe timeout
kubectl get pod <pod-name> -n konnect-prod -o jsonpath='{.status.conditions[?(@.type=="Ready")].message}'

# Increase timeout in deployment if needed
```

## Cleanup

```bash
# Delete specific environment
kubectl delete -k overlays/production

# Delete namespace (removes all resources)
kubectl delete namespace konnect-prod
```

## Support

For issues or questions:
- Check pod logs: `kubectl logs -f deployment/konnect-backend-prod -n konnect-prod`
- View events: `kubectl get events -n konnect-prod`
- Contact DevOps team

