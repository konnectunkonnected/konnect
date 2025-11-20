#!/bin/bash

###############################################################################
# Database Backup Script for Konnect
# Supports both local PostgreSQL and RDS instances
# Usage: ./backup-database.sh [environment] [backup-type]
###############################################################################

set -euo pipefail

# Configuration
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"
BACKUP_DIR="${BACKUP_DIR:-$PROJECT_ROOT/backups/database}"
DATE=$(date +%Y%m%d_%H%M%S)
RETENTION_DAYS=${RETENTION_DAYS:-30}

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Logging functions
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Function to load environment variables
load_env() {
    local env=$1
    local env_file="$PROJECT_ROOT/.env.$env"
    
    if [[ -f "$env_file" ]]; then
        log_info "Loading environment from $env_file"
        export $(grep -v '^#' "$env_file" | xargs)
    else
        log_error "Environment file not found: $env_file"
        exit 1
    fi
}

# Function to create backup directory
create_backup_dir() {
    if [[ ! -d "$BACKUP_DIR" ]]; then
        log_info "Creating backup directory: $BACKUP_DIR"
        mkdir -p "$BACKUP_DIR"
    fi
}

# Function to perform full database backup
backup_full() {
    local env=$1
    local backup_file="$BACKUP_DIR/konnect_${env}_full_${DATE}.sql"
    
    log_info "Starting full database backup for environment: $env"
    log_info "Database: $DB_NAME on $DB_HOST:$DB_PORT"
    
    PGPASSWORD="$DB_PASSWORD" pg_dump \
        --host="$DB_HOST" \
        --port="$DB_PORT" \
        --username="$DB_USERNAME" \
        --dbname="$DB_NAME" \
        --format=custom \
        --verbose \
        --file="$backup_file"
    
    if [[ $? -eq 0 ]]; then
        log_info "Backup completed successfully: $backup_file"
        
        # Compress backup
        log_info "Compressing backup..."
        gzip "$backup_file"
        backup_file="${backup_file}.gz"
        
        # Calculate backup size
        local size=$(du -h "$backup_file" | cut -f1)
        log_info "Backup size: $size"
        
        # Upload to S3 if AWS credentials are available
        if [[ -n "${AWS_ACCESS_KEY:-}" && -n "${AWS_S3_BUCKET:-}" ]]; then
            upload_to_s3 "$backup_file" "$env"
        fi
        
        return 0
    else
        log_error "Backup failed!"
        return 1
    fi
}

# Function to perform schema-only backup
backup_schema() {
    local env=$1
    local backup_file="$BACKUP_DIR/konnect_${env}_schema_${DATE}.sql"
    
    log_info "Starting schema-only backup for environment: $env"
    
    PGPASSWORD="$DB_PASSWORD" pg_dump \
        --host="$DB_HOST" \
        --port="$DB_PORT" \
        --username="$DB_USERNAME" \
        --dbname="$DB_NAME" \
        --schema-only \
        --verbose \
        --file="$backup_file"
    
    if [[ $? -eq 0 ]]; then
        log_info "Schema backup completed: $backup_file"
        gzip "$backup_file"
        return 0
    else
        log_error "Schema backup failed!"
        return 1
    fi
}

# Function to upload backup to S3
upload_to_s3() {
    local backup_file=$1
    local env=$2
    local s3_path="s3://${AWS_S3_BUCKET}/backups/database/${env}/$(basename "$backup_file")"
    
    log_info "Uploading backup to S3: $s3_path"
    
    aws s3 cp "$backup_file" "$s3_path" \
        --storage-class STANDARD_IA \
        --metadata "environment=$env,backup-date=$DATE,type=database"
    
    if [[ $? -eq 0 ]]; then
        log_info "Upload to S3 completed successfully"
    else
        log_warn "Upload to S3 failed"
    fi
}

# Function to clean old backups
cleanup_old_backups() {
    log_info "Cleaning up backups older than $RETENTION_DAYS days"
    
    find "$BACKUP_DIR" -name "*.sql.gz" -type f -mtime +$RETENTION_DAYS -delete
    
    local count=$(find "$BACKUP_DIR" -name "*.sql.gz" -type f -mtime +$RETENTION_DAYS | wc -l)
    log_info "Deleted $count old backup(s)"
}

# Function to verify backup
verify_backup() {
    local backup_file=$1
    
    log_info "Verifying backup: $backup_file"
    
    if [[ -f "$backup_file" ]]; then
        local size=$(stat -f%z "$backup_file" 2>/dev/null || stat -c%s "$backup_file" 2>/dev/null)
        
        if [[ $size -gt 1000 ]]; then
            log_info "Backup verification passed (size: $size bytes)"
            return 0
        else
            log_error "Backup file is too small, might be corrupted"
            return 1
        fi
    else
        log_error "Backup file not found: $backup_file"
        return 1
    fi
}

# Function to list available backups
list_backups() {
    log_info "Available backups in $BACKUP_DIR:"
    ls -lh "$BACKUP_DIR"/*.sql.gz 2>/dev/null || log_warn "No backups found"
}

# Function to restore from backup
restore_backup() {
    local backup_file=$1
    local env=$2
    
    log_warn "⚠️  WARNING: This will restore the database from backup"
    log_warn "Environment: $env"
    log_warn "Backup file: $backup_file"
    read -p "Are you sure? (yes/no): " confirm
    
    if [[ "$confirm" != "yes" ]]; then
        log_info "Restore cancelled"
        return 1
    fi
    
    log_info "Starting database restore..."
    
    # Decompress if needed
    if [[ "$backup_file" == *.gz ]]; then
        log_info "Decompressing backup..."
        gunzip -c "$backup_file" > "${backup_file%.gz}"
        backup_file="${backup_file%.gz}"
    fi
    
    PGPASSWORD="$DB_PASSWORD" pg_restore \
        --host="$DB_HOST" \
        --port="$DB_PORT" \
        --username="$DB_USERNAME" \
        --dbname="$DB_NAME" \
        --clean \
        --if-exists \
        --verbose \
        "$backup_file"
    
    if [[ $? -eq 0 ]]; then
        log_info "Database restore completed successfully"
        return 0
    else
        log_error "Database restore failed!"
        return 1
    fi
}

# Main function
main() {
    local env=${1:-development}
    local backup_type=${2:-full}
    
    log_info "=== Konnect Database Backup Script ==="
    log_info "Environment: $env"
    log_info "Backup Type: $backup_type"
    log_info "Date: $DATE"
    
    # Load environment variables
    load_env "$env"
    
    # Create backup directory
    create_backup_dir
    
    # Perform backup based on type
    case "$backup_type" in
        full)
            backup_full "$env"
            ;;
        schema)
            backup_schema "$env"
            ;;
        list)
            list_backups
            exit 0
            ;;
        restore)
            if [[ -z "${3:-}" ]]; then
                log_error "Please specify backup file to restore"
                exit 1
            fi
            restore_backup "$3" "$env"
            exit $?
            ;;
        *)
            log_error "Unknown backup type: $backup_type"
            log_info "Valid types: full, schema, list, restore"
            exit 1
            ;;
    esac
    
    # Verify backup
    local latest_backup=$(ls -t "$BACKUP_DIR"/konnect_${env}_*.sql.gz 2>/dev/null | head -1)
    if [[ -n "$latest_backup" ]]; then
        verify_backup "$latest_backup"
    fi
    
    # Cleanup old backups
    cleanup_old_backups
    
    log_info "=== Backup process completed ==="
}

# Run main function
main "$@"

