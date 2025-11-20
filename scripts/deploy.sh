#!/bin/bash

###############################################################################
# Deployment Script for Konnect
# Supports Docker Compose, Kubernetes, and AWS ECS deployments
# Usage: ./deploy.sh [environment] [platform] [options]
###############################################################################

set -euo pipefail

# Configuration
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"
DATE=$(date +%Y%m%d_%H%M%S)
DEPLOYMENT_LOG="$PROJECT_ROOT/logs/deployment_${DATE}.log"

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# Logging functions
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1" | tee -a "$DEPLOYMENT_LOG"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1" | tee -a "$DEPLOYMENT_LOG"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1" | tee -a "$DEPLOYMENT_LOG"
}

log_step() {
    echo -e "\n${BLUE}[STEP]${NC} $1" | tee -a "$DEPLOYMENT_LOG"
}

# Create log directory
mkdir -p "$(dirname "$DEPLOYMENT_LOG")"

# Function to check prerequisites
check_prerequisites() {
    local platform=$1
    
    log_step "Checking prerequisites for $platform deployment"
    
    case "$platform" in
        docker)
            command -v docker >/dev/null 2>&1 || { log_error "Docker is not installed"; exit 1; }
            command -v docker-compose >/dev/null 2>&1 || { log_error "Docker Compose is not installed"; exit 1; }
            log_info "✓ Docker and Docker Compose are installed"
            ;;
        kubernetes|k8s)
            command -v kubectl >/dev/null 2>&1 || { log_error "kubectl is not installed"; exit 1; }
            kubectl cluster-info >/dev/null 2>&1 || { log_error "Cannot connect to Kubernetes cluster"; exit 1; }
            log_info "✓ kubectl is installed and connected to cluster"
            ;;
        aws|ecs)
            command -v aws >/dev/null 2>&1 || { log_error "AWS CLI is not installed"; exit 1; }
            aws sts get-caller-identity >/dev/null 2>&1 || { log_error "AWS credentials not configured"; exit 1; }
            log_info "✓ AWS CLI is installed and configured"
            ;;
        terraform)
            command -v terraform >/dev/null 2>&1 || { log_error "Terraform is not installed"; exit 1; }
            log_info "✓ Terraform is installed"
            ;;
        *)
            log_error "Unknown platform: $platform"
            exit 1
            ;;
    esac
}

# Function to build backend
build_backend() {
    local env=$1
    
    log_step "Building backend application"
    
    cd "$PROJECT_ROOT/backend"
    
    log_info "Running tests..."
    mvn clean test
    
    if [[ $? -ne 0 ]]; then
        log_error "Tests failed! Aborting deployment."
        exit 1
    fi
    
    log_info "Building JAR..."
    mvn package -DskipTests
    
    if [[ $? -eq 0 ]]; then
        log_info "✓ Backend build completed"
    else
        log_error "Backend build failed!"
        exit 1
    fi
    
    cd "$PROJECT_ROOT"
}

# Function to build Docker images
build_docker_images() {
    local env=$1
    local version=${2:-latest}
    
    log_step "Building Docker images"
    
    # Build backend image
    log_info "Building backend Docker image..."
    docker build -t konnect-backend:$version "$PROJECT_ROOT/backend"
    
    if [[ $? -eq 0 ]]; then
        log_info "✓ Backend image built: konnect-backend:$version"
    else
        log_error "Backend image build failed!"
        exit 1
    fi
    
    # Tag for registry
    if [[ -n "${DOCKER_REGISTRY:-}" ]]; then
        log_info "Tagging image for registry: $DOCKER_REGISTRY"
        docker tag konnect-backend:$version $DOCKER_REGISTRY/konnect-backend:$version
        docker tag konnect-backend:$version $DOCKER_REGISTRY/konnect-backend:$env-latest
    fi
}

# Function to push Docker images
push_docker_images() {
    local env=$1
    local version=${2:-latest}
    
    if [[ -z "${DOCKER_REGISTRY:-}" ]]; then
        log_warn "DOCKER_REGISTRY not set, skipping push"
        return 0
    fi
    
    log_step "Pushing Docker images to registry"
    
    log_info "Pushing konnect-backend:$version..."
    docker push $DOCKER_REGISTRY/konnect-backend:$version
    docker push $DOCKER_REGISTRY/konnect-backend:$env-latest
    
    if [[ $? -eq 0 ]]; then
        log_info "✓ Images pushed successfully"
    else
        log_error "Image push failed!"
        exit 1
    fi
}

# Function to deploy with Docker Compose
deploy_docker_compose() {
    local env=$1
    
    log_step "Deploying with Docker Compose"
    
    cd "$PROJECT_ROOT"
    
    # Use environment-specific compose file if exists
    local compose_file="docker-compose.yml"
    if [[ -f "docker-compose.$env.yml" ]]; then
        compose_file="docker-compose.$env.yml"
    fi
    
    log_info "Using compose file: $compose_file"
    
    # Pull latest images
    log_info "Pulling latest images..."
    docker-compose -f "$compose_file" pull
    
    # Stop existing containers
    log_info "Stopping existing containers..."
    docker-compose -f "$compose_file" down
    
    # Start new containers
    log_info "Starting new containers..."
    docker-compose -f "$compose_file" up -d
    
    if [[ $? -eq 0 ]]; then
        log_info "✓ Deployment completed"
        
        # Show container status
        log_info "Container status:"
        docker-compose -f "$compose_file" ps
    else
        log_error "Deployment failed!"
        exit 1
    fi
}

# Function to deploy to Kubernetes
deploy_kubernetes() {
    local env=$1
    local version=${2:-latest}
    
    log_step "Deploying to Kubernetes"
    
    local overlay_dir="$PROJECT_ROOT/kubernetes/overlays/$env"
    
    if [[ ! -d "$overlay_dir" ]]; then
        log_error "Kubernetes overlay not found: $overlay_dir"
        exit 1
    fi
    
    # Update image version in kustomization
    cd "$overlay_dir"
    
    if [[ "$version" != "latest" ]]; then
        log_info "Updating image version to $version"
        # Use kustomize edit if available, otherwise manual
        if command -v kustomize >/dev/null 2>&1; then
            kustomize edit set image konnect-backend=$DOCKER_REGISTRY/konnect-backend:$version
        fi
    fi
    
    # Apply manifests
    log_info "Applying Kubernetes manifests..."
    kubectl apply -k "$overlay_dir"
    
    if [[ $? -eq 0 ]]; then
        log_info "✓ Manifests applied successfully"
        
        # Wait for rollout
        log_info "Waiting for deployment rollout..."
        kubectl rollout status deployment/konnect-backend-$env -n konnect-$env --timeout=5m
        
        if [[ $? -eq 0 ]]; then
            log_info "✓ Deployment rollout completed"
        else
            log_error "Deployment rollout failed!"
            log_info "Rolling back..."
            kubectl rollout undo deployment/konnect-backend-$env -n konnect-$env
            exit 1
        fi
    else
        log_error "Failed to apply manifests!"
        exit 1
    fi
    
    # Show deployment status
    log_info "Deployment status:"
    kubectl get pods -n konnect-$env -l app=konnect-backend
}

# Function to deploy to AWS ECS
deploy_aws_ecs() {
    local env=$1
    local version=${2:-latest}
    
    log_step "Deploying to AWS ECS"
    
    local cluster_name="konnect-$env-cluster"
    local service_name="konnect-backend"
    local task_family="konnect-backend-$env"
    
    # Register new task definition
    log_info "Registering new task definition..."
    
    # Create task definition JSON (simplified - should be templated)
    local task_def_arn=$(aws ecs register-task-definition \
        --family "$task_family" \
        --requires-compatibilities FARGATE \
        --network-mode awsvpc \
        --cpu 1024 \
        --memory 2048 \
        --execution-role-arn "arn:aws:iam::ACCOUNT_ID:role/ecsTaskExecutionRole" \
        --task-role-arn "arn:aws:iam::ACCOUNT_ID:role/ecsTaskRole" \
        --container-definitions "[
            {
                \"name\": \"backend\",
                \"image\": \"$DOCKER_REGISTRY/konnect-backend:$version\",
                \"portMappings\": [{\"containerPort\": 8080, \"protocol\": \"tcp\"}],
                \"logConfiguration\": {
                    \"logDriver\": \"awslogs\",
                    \"options\": {
                        \"awslogs-group\": \"/aws/ecs/konnect-$env\",
                        \"awslogs-region\": \"$AWS_REGION\",
                        \"awslogs-stream-prefix\": \"backend\"
                    }
                }
            }
        ]" \
        --query 'taskDefinition.taskDefinitionArn' \
        --output text)
    
    log_info "Task definition registered: $task_def_arn"
    
    # Update service
    log_info "Updating ECS service..."
    aws ecs update-service \
        --cluster "$cluster_name" \
        --service "$service_name" \
        --task-definition "$task_def_arn" \
        --force-new-deployment
    
    if [[ $? -eq 0 ]]; then
        log_info "✓ Service update initiated"
        
        # Wait for deployment
        log_info "Waiting for deployment to complete..."
        aws ecs wait services-stable \
            --cluster "$cluster_name" \
            --services "$service_name"
        
        log_info "✓ Deployment completed"
    else
        log_error "Service update failed!"
        exit 1
    fi
}

# Function to run database migrations
run_migrations() {
    local env=$1
    
    log_step "Running database migrations"
    
    # Load environment variables
    if [[ -f "$PROJECT_ROOT/.env.$env" ]]; then
        export $(grep -v '^#' "$PROJECT_ROOT/.env.$env" | xargs)
    fi
    
    cd "$PROJECT_ROOT/backend"
    
    log_info "Running Flyway migrations..."
    mvn flyway:migrate
    
    if [[ $? -eq 0 ]]; then
        log_info "✓ Migrations completed"
    else
        log_error "Migrations failed!"
        exit 1
    fi
    
    cd "$PROJECT_ROOT"
}

# Function to run smoke tests
run_smoke_tests() {
    local env=$1
    local endpoint=$2
    
    log_step "Running smoke tests"
    
    # Wait for service to be ready
    log_info "Waiting for service to be ready..."
    local max_attempts=30
    local attempt=0
    
    while [[ $attempt -lt $max_attempts ]]; do
        if curl -sf "$endpoint/actuator/health" >/dev/null 2>&1; then
            log_info "✓ Service is healthy"
            break
        fi
        
        attempt=$((attempt + 1))
        log_info "Waiting... ($attempt/$max_attempts)"
        sleep 10
    done
    
    if [[ $attempt -eq $max_attempts ]]; then
        log_error "Service did not become healthy in time"
        exit 1
    fi
    
    # Run basic API tests
    log_info "Testing API endpoints..."
    
    # Test health endpoint
    local health_status=$(curl -s "$endpoint/actuator/health" | grep -o '"status":"[^"]*"' | cut -d'"' -f4)
    if [[ "$health_status" == "UP" ]]; then
        log_info "✓ Health check passed"
    else
        log_error "Health check failed: $health_status"
        exit 1
    fi
    
    log_info "✓ Smoke tests passed"
}

# Function to rollback deployment
rollback() {
    local env=$1
    local platform=$2
    
    log_step "Rolling back deployment"
    
    case "$platform" in
        kubernetes|k8s)
            kubectl rollout undo deployment/konnect-backend-$env -n konnect-$env
            log_info "✓ Rollback initiated"
            ;;
        aws|ecs)
            # AWS ECS rollback requires keeping track of previous task definition
            log_warn "Manual rollback required for ECS"
            ;;
        docker)
            log_warn "Manual rollback required for Docker Compose"
            ;;
    esac
}

# Main function
main() {
    local env=${1:-development}
    local platform=${2:-docker}
    local version=${3:-latest}
    local skip_build=${4:-false}
    
    log_info "=== Konnect Deployment Script ==="
    log_info "Environment: $env"
    log_info "Platform: $platform"
    log_info "Version: $version"
    log_info "Date: $DATE"
    log_info "Log file: $DEPLOYMENT_LOG"
    
    # Confirmation for production
    if [[ "$env" == "production" ]]; then
        log_warn "⚠️  WARNING: Deploying to PRODUCTION environment"
        read -p "Are you sure? (yes/no): " confirm
        if [[ "$confirm" != "yes" ]]; then
            log_info "Deployment cancelled"
            exit 0
        fi
    fi
    
    # Check prerequisites
    check_prerequisites "$platform"
    
    # Build application
    if [[ "$skip_build" != "true" ]]; then
        build_backend "$env"
        build_docker_images "$env" "$version"
        push_docker_images "$env" "$version"
    fi
    
    # Run database migrations
    run_migrations "$env"
    
    # Deploy based on platform
    case "$platform" in
        docker)
            deploy_docker_compose "$env"
            ;;
        kubernetes|k8s)
            deploy_kubernetes "$env" "$version"
            ;;
        aws|ecs)
            deploy_aws_ecs "$env" "$version"
            ;;
        terraform)
            log_info "Terraform deployment should be managed separately"
            exit 0
            ;;
        *)
            log_error "Unknown platform: $platform"
            exit 1
            ;;
    esac
    
    # Run smoke tests
    local endpoint="${API_ENDPOINT:-http://localhost:8080}"
    run_smoke_tests "$env" "$endpoint"
    
    log_info "=== Deployment completed successfully ==="
    log_info "Check logs: $DEPLOYMENT_LOG"
}

# Handle script arguments
case "${1:-}" in
    rollback)
        rollback "${2:-development}" "${3:-kubernetes}"
        exit 0
        ;;
    *)
        main "$@"
        ;;
esac

