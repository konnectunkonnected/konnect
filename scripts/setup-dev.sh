#!/bin/bash

###############################################################################
# Development Environment Setup Script for Konnect
# Sets up local development environment with all dependencies
# Usage: ./setup-dev.sh
###############################################################################

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

# Check Java
check_java() {
    log_info "Checking Java installation..."
    
    if command -v java >/dev/null 2>&1; then
        local java_version=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}')
        log_info "✓ Java $java_version installed"
    else
        log_warn "Java not found. Please install Java 17 or higher"
        exit 1
    fi
}

# Check Maven
check_maven() {
    log_info "Checking Maven installation..."
    
    if command -v mvn >/dev/null 2>&1; then
        local maven_version=$(mvn -version | head -n 1)
        log_info "✓ $maven_version installed"
    else
        log_warn "Maven not found. Please install Maven 3.8+"
        exit 1
    fi
}

# Check Node.js
check_node() {
    log_info "Checking Node.js installation..."
    
    if command -v node >/dev/null 2>&1; then
        local node_version=$(node --version)
        log_info "✓ Node.js $node_version installed"
    else
        log_warn "Node.js not found. Please install Node.js 18+"
        exit 1
    fi
}

# Check Docker
check_docker() {
    log_info "Checking Docker installation..."
    
    if command -v docker >/dev/null 2>&1; then
        local docker_version=$(docker --version)
        log_info "✓ $docker_version installed"
    else
        log_warn "Docker not found. Please install Docker"
        return 1
    fi
}

# Setup backend
setup_backend() {
    log_info "Setting up backend..."
    
    cd "$PROJECT_ROOT/backend"
    
    log_info "Installing dependencies..."
    mvn dependency:resolve
    
    log_info "Running tests..."
    mvn test
    
    log_info "✓ Backend setup complete"
}

# Setup web frontend
setup_web() {
    log_info "Setting up web frontend..."
    
    cd "$PROJECT_ROOT/web"
    
    log_info "Installing dependencies..."
    npm install
    
    log_info "✓ Web frontend setup complete"
}

# Setup mobile app
setup_mobile() {
    log_info "Setting up mobile app..."
    
    cd "$PROJECT_ROOT/mobile"
    
    log_info "Installing dependencies..."
    npm install
    
    log_info "✓ Mobile app setup complete"
}

# Setup database
setup_database() {
    log_info "Setting up database..."
    
    cd "$PROJECT_ROOT"
    
    log_info "Starting PostgreSQL with Docker..."
    docker-compose up -d postgres
    
    log_info "Waiting for PostgreSQL to be ready..."
    sleep 10
    
    log_info "✓ Database setup complete"
}

# Setup Redis
setup_redis() {
    log_info "Setting up Redis..."
    
    cd "$PROJECT_ROOT"
    
    log_info "Starting Redis with Docker..."
    docker-compose up -d redis || log_warn "Redis not in docker-compose, skipping"
    
    log_info "✓ Redis setup complete"
}

# Create .env files from examples
setup_env_files() {
    log_info "Setting up environment files..."
    
    cd "$PROJECT_ROOT"
    
    # Backend
    if [[ ! -f "backend/.env" && -f "backend/.env.example" ]]; then
        cp backend/.env.example backend/.env
        log_info "Created backend/.env from example"
    fi
    
    # Web
    if [[ ! -f "web/.env" && -f "web/.env.example" ]]; then
        cp web/.env.example web/.env
        log_info "Created web/.env from example"
    fi
    
    # Mobile
    if [[ ! -f "mobile/.env" && -f "mobile/.env.example" ]]; then
        cp mobile/.env.example mobile/.env
        log_info "Created mobile/.env from example"
    fi
    
    log_info "✓ Environment files created"
}

# Main function
main() {
    log_info "=== Konnect Development Environment Setup ==="
    
    # Check prerequisites
    check_java
    check_maven
    check_node
    check_docker
    
    # Setup components
    setup_env_files
    setup_database
    setup_redis
    setup_backend
    setup_web
    setup_mobile
    
    log_info "=== Setup Complete ==="
    log_info ""
    log_info "To start development:"
    log_info "  1. Backend:  cd backend && mvn spring-boot:run"
    log_info "  2. Web:      cd web && npm run dev"
    log_info "  3. Mobile:   cd mobile && npx expo start"
    log_info ""
    log_info "Database:  http://localhost:5432"
    log_info "Backend:   http://localhost:8080"
    log_info "Web:       http://localhost:5173"
    log_info "API Docs:  http://localhost:8080/swagger-ui.html"
}

main "$@"

