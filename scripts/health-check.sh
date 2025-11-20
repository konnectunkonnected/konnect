#!/bin/bash

###############################################################################
# Health Check Script for Konnect
# Monitors application health and dependencies
# Usage: ./health-check.sh [environment] [endpoint]
###############################################################################

set -euo pipefail

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

# Configuration
TIMEOUT=10
RETRIES=3

log_success() {
    echo -e "${GREEN}✓${NC} $1"
}

log_failure() {
    echo -e "${RED}✗${NC} $1"
}

log_warning() {
    echo -e "${YELLOW}⚠${NC} $1"
}

# Check HTTP endpoint
check_endpoint() {
    local name=$1
    local url=$2
    local expected_status=${3:-200}
    
    local response=$(curl -s -o /dev/null -w "%{http_code}" --max-time $TIMEOUT "$url" 2>/dev/null || echo "000")
    
    if [[ "$response" == "$expected_status" ]]; then
        log_success "$name: $url ($response)"
        return 0
    else
        log_failure "$name: $url (got $response, expected $expected_status)"
        return 1
    fi
}

# Check database connectivity
check_database() {
    local host=$1
    local port=$2
    local user=$3
    local database=$4
    
    PGPASSWORD="$DB_PASSWORD" pg_isready -h "$host" -p "$port" -U "$user" -d "$database" >/dev/null 2>&1
    
    if [[ $? -eq 0 ]]; then
        log_success "Database: $host:$port/$database"
        return 0
    else
        log_failure "Database: $host:$port/$database (not reachable)"
        return 1
    fi
}

# Check Redis connectivity
check_redis() {
    local host=$1
    local port=$2
    
    if command -v redis-cli >/dev/null 2>&1; then
        redis-cli -h "$host" -p "$port" ping >/dev/null 2>&1
        
        if [[ $? -eq 0 ]]; then
            log_success "Redis: $host:$port"
            return 0
        else
            log_failure "Redis: $host:$port (not reachable)"
            return 1
        fi
    else
        log_warning "Redis: redis-cli not installed, skipping check"
        return 0
    fi
}

# Main health check
main() {
    local env=${1:-production}
    local base_url=${2:-http://localhost:8080}
    
    echo "=== Konnect Health Check ==="
    echo "Environment: $env"
    echo "Base URL: $base_url"
    echo ""
    
    local failed=0
    
    # Check main health endpoint
    check_endpoint "Health" "$base_url/actuator/health" || ((failed++))
    
    # Check readiness
    check_endpoint "Readiness" "$base_url/actuator/health/readiness" || ((failed++))
    
    # Check liveness
    check_endpoint "Liveness" "$base_url/actuator/health/liveness" || ((failed++))
    
    # Check metrics endpoint
    check_endpoint "Metrics" "$base_url/actuator/prometheus" || ((failed++))
    
    # Check API endpoints
    check_endpoint "API Info" "$base_url/actuator/info" || ((failed++))
    
    echo ""
    
    if [[ $failed -eq 0 ]]; then
        log_success "All health checks passed"
        exit 0
    else
        log_failure "$failed health check(s) failed"
        exit 1
    fi
}

main "$@"

