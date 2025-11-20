# Start backend with H2 in-memory database
cd backend
$env:SPRING_PROFILES_ACTIVE="h2"
mvn spring-boot:run -DskipTests

