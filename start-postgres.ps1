# Start PostgreSQL using Docker Compose
Write-Host "Starting PostgreSQL database..." -ForegroundColor Green

# Check if Docker Desktop is running
$dockerProcess = Get-Process "Docker Desktop" -ErrorAction SilentlyContinue

if (-not $dockerProcess) {
    Write-Host "Docker Desktop is not running. Starting Docker Desktop..." -ForegroundColor Yellow
    Start-Process "C:\Program Files\Docker\Docker\Docker Desktop.exe"
    
    Write-Host "Waiting for Docker Desktop to start (this may take 30-60 seconds)..." -ForegroundColor Yellow
    Start-Sleep -Seconds 30
    
    # Wait for Docker to be ready
    $maxAttempts = 12
    $attempt = 0
    while ($attempt -lt $maxAttempts) {
        try {
            docker ps | Out-Null
            Write-Host "Docker Desktop is ready!" -ForegroundColor Green
            break
        } catch {
            $attempt++
            Write-Host "Waiting for Docker... ($attempt/$maxAttempts)" -ForegroundColor Yellow
            Start-Sleep -Seconds 5
        }
    }
    
    if ($attempt -eq $maxAttempts) {
        Write-Host "Docker Desktop failed to start. Please start it manually and run this script again." -ForegroundColor Red
        exit 1
    }
}

# Start PostgreSQL container
Write-Host "Starting PostgreSQL container..." -ForegroundColor Green
docker-compose up -d postgres

# Wait for PostgreSQL to be ready
Write-Host "Waiting for PostgreSQL to be ready..." -ForegroundColor Yellow
Start-Sleep -Seconds 10

# Check if PostgreSQL is running
$postgresRunning = docker ps --filter "name=konnect-postgres" --filter "status=running" --format "{{.Names}}"

if ($postgresRunning) {
    Write-Host "PostgreSQL is running successfully!" -ForegroundColor Green
    Write-Host ""
    Write-Host "Connection details:" -ForegroundColor Cyan
    Write-Host "  Host: localhost" -ForegroundColor White
    Write-Host "  Port: 5432" -ForegroundColor White
    Write-Host "  Database: konnect" -ForegroundColor White
    Write-Host "  Username: konnect_user" -ForegroundColor White
    Write-Host "  Password: konnect_password" -ForegroundColor White
    Write-Host ""
    Write-Host "You can now start the backend server with:" -ForegroundColor Cyan
    Write-Host "  cd backend; mvn spring-boot:run -DskipTests" -ForegroundColor White
} else {
    Write-Host "Failed to start PostgreSQL. Please check Docker logs." -ForegroundColor Red
    docker-compose logs postgres
    exit 1
}

