# Konnect - Complete Setup Guide

This guide will help you set up and run the complete Konnect platform (Backend + Mobile App).

## 📋 Prerequisites

Before you begin, ensure you have the following installed:

### Required Software

1. **Java Development Kit (JDK) 17 or higher**
   - Download from: https://adoptium.net/
   - Verify: `java -version`

2. **Maven 3.8+**
   - Download from: https://maven.apache.org/download.cgi
   - Verify: `mvn -version`

3. **PostgreSQL 15+**
   - Download from: https://www.postgresql.org/download/
   - Verify: `psql --version`

4. **Node.js 18+ and npm**
   - Download from: https://nodejs.org/
   - Verify: `node -version` and `npm -version`

5. **Expo CLI**
   - Install: `npm install -g expo-cli`
   - Verify: `expo --version`

6. **IDE (Recommended)**
   - IntelliJ IDEA (for backend)
   - VS Code (for mobile)

### Optional (for mobile testing)

- **iOS Simulator** (Mac only) - Comes with Xcode
- **Android Studio** - For Android emulator
- **Expo Go app** - On your physical device

## 🚀 Step-by-Step Setup

### Part 1: Database Setup

1. **Start PostgreSQL service**
   ```bash
   # Windows (if installed as service)
   # It should start automatically
   
   # Mac
   brew services start postgresql@15
   
   # Linux
   sudo systemctl start postgresql
   ```

2. **Create database and user**
   ```bash
   # Connect to PostgreSQL
   psql -U postgres
   
   # In psql prompt, run:
   CREATE DATABASE konnect;
   CREATE USER konnect_user WITH PASSWORD 'your_secure_password';
   GRANT ALL PRIVILEGES ON DATABASE konnect TO konnect_user;
   \q
   ```

3. **Verify database connection**
   ```bash
   psql -U konnect_user -d konnect -h localhost
   ```

### Part 2: Backend Setup

1. **Navigate to backend directory**
   ```bash
   cd backend
   ```

2. **Configure database connection**
   
   Create `src/main/resources/application-local.yml`:
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/konnect
       username: konnect_user
       password: your_secure_password
   
   jwt:
     secret: your-super-secret-jwt-key-must-be-at-least-256-bits-long-change-this
   ```

3. **Build the project**
   ```bash
   mvn clean install
   ```

4. **Run the backend**
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=local
   ```

5. **Verify backend is running**
   - Open browser: http://localhost:8080/swagger-ui.html
   - You should see the Swagger API documentation

### Part 3: Mobile App Setup

1. **Open a new terminal and navigate to mobile directory**
   ```bash
   cd mobile
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Configure API URL**
   
   Edit `app.json` and update the `apiUrl`:
   
   **For iOS Simulator (Mac):**
   ```json
   {
     "expo": {
       "extra": {
         "apiUrl": "http://localhost:8080/api"
       }
     }
   }
   ```
   
   **For Android Emulator:**
   ```json
   {
     "expo": {
       "extra": {
         "apiUrl": "http://10.0.2.2:8080/api"
       }
     }
   }
   ```
   
   **For Physical Device:**
   ```json
   {
     "expo": {
       "extra": {
         "apiUrl": "http://YOUR_COMPUTER_IP:8080/api"
       }
     }
   }
   ```
   
   To find your IP:
   - Windows: `ipconfig` (look for IPv4 Address)
   - Mac/Linux: `ifconfig` (look for inet address)

4. **Start Expo development server**
   ```bash
   npm start
   ```

5. **Run the app**
   
   **Option A: iOS Simulator (Mac only)**
   ```bash
   # In a new terminal
   npm run ios
   ```
   
   **Option B: Android Emulator**
   ```bash
   # Make sure Android emulator is running first
   npm run android
   ```
   
   **Option C: Physical Device**
   - Install "Expo Go" from App Store or Play Store
   - Scan the QR code from the terminal
   - Make sure your device is on the same WiFi network

## ✅ Verification

### Test Backend

1. **Check health endpoint**
   ```bash
   curl http://localhost:8080/actuator/health
   ```

2. **Register a test user**
   ```bash
   curl -X POST http://localhost:8080/api/auth/register \
     -H "Content-Type: application/json" \
     -d '{
       "email": "test@example.com",
       "password": "password123",
       "firstName": "Test",
       "lastName": "User",
       "userType": "JOB_SEEKER",
       "phone": "+6591234567",
       "preferredLanguage": "en"
     }'
   ```

3. **Login**
   ```bash
   curl -X POST http://localhost:8080/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{
       "email": "test@example.com",
       "password": "password123"
     }'
   ```

### Test Mobile App

1. **Open the app** - You should see the Welcome screen
2. **Register** - Create a new account
3. **Login** - Sign in with your credentials
4. **Browse Jobs** - Navigate to Jobs tab
5. **View Profile** - Check the Profile tab

## 🐛 Troubleshooting

### Backend Issues

**Problem: Port 8080 already in use**
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <process_id> /F

# Mac/Linux
lsof -ti:8080 | xargs kill -9
```

**Problem: Database connection error**
- Verify PostgreSQL is running
- Check credentials in application-local.yml
- Ensure database exists: `psql -U postgres -l`

**Problem: JWT secret too short**
- JWT secret must be at least 256 bits (32 characters)
- Update `jwt.secret` in application-local.yml

### Mobile App Issues

**Problem: Cannot connect to backend**
- Verify backend is running: `curl http://localhost:8080/actuator/health`
- Check API URL in app.json
- For physical device, use computer's IP address
- Ensure device and computer are on same WiFi network
- Check firewall settings

**Problem: Expo not starting**
```bash
# Clear cache
expo start -c

# Reinstall dependencies
rm -rf node_modules
npm install
```

**Problem: iOS Simulator not opening**
- Ensure Xcode is installed
- Open Xcode and install additional components
- Try: `sudo xcode-select --switch /Applications/Xcode.app`

**Problem: Android Emulator not connecting**
- Ensure Android Studio is installed
- Create an AVD (Android Virtual Device)
- Start emulator before running `npm run android`

## 📱 Testing the Complete Flow

### Job Seeker Flow

1. **Register as Job Seeker**
   - Open app → Get Started
   - Fill in details, select "Job Seeker"
   - Submit registration

2. **Browse Jobs**
   - Navigate to Jobs tab
   - Search for jobs
   - View job details

3. **Apply for Job**
   - Open a job
   - Click Apply
   - Fill in application details
   - Submit application

4. **Track Applications**
   - Navigate to Applications tab
   - View application status
   - Withdraw if needed

### Employer Flow

1. **Register as Employer**
   - Open app → Get Started
   - Fill in details, select "Employer"
   - Submit registration

2. **Post a Job**
   - Navigate to Jobs tab
   - Click "Post Job"
   - Fill in job details
   - Publish job

3. **Manage Applications**
   - View applications for your jobs
   - Update application status
   - Contact candidates

## 🔧 Development Tips

### Backend Development

- **Hot Reload**: Spring Boot DevTools is included
- **API Docs**: http://localhost:8080/swagger-ui.html
- **Database**: Use pgAdmin or DBeaver to view data
- **Logs**: Check console for detailed logs

### Mobile Development

- **Hot Reload**: Expo has fast refresh enabled
- **Debug**: Shake device or press `Cmd+D` (iOS) / `Cmd+M` (Android)
- **Network**: Use React Native Debugger or Flipper
- **State**: Check React DevTools

## 📚 Next Steps

1. **Read Documentation**
   - [Backend README](./backend/README.md)
   - [Mobile README](./mobile/README.md)
   - [API Documentation](./docs/API_DESIGN.md)

2. **Explore Features**
   - Test all user flows
   - Try different user types
   - Check error handling

3. **Customize**
   - Add your branding
   - Configure external services
   - Set up production environment

4. **Deploy**
   - Backend: AWS, Heroku, or DigitalOcean
   - Mobile: Build and submit to App Store / Play Store

## 🆘 Getting Help

If you encounter issues:

1. Check the troubleshooting section above
2. Review the README files in backend/ and mobile/
3. Check backend logs in the console
4. Check mobile logs in Expo DevTools
5. Search for similar issues online

## 🎉 Success!

If you've completed all steps successfully, you should have:

- ✅ Backend running on http://localhost:8080
- ✅ Mobile app running on simulator/device
- ✅ Ability to register and login
- ✅ Ability to browse jobs
- ✅ Ability to apply for jobs
- ✅ Ability to track applications

Congratulations! You're ready to start developing Konnect! 🚀

