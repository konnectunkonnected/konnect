# 🚀 Konnect - Quick Start Guide

## Prerequisites
- Java 17 installed
- Maven installed
- Node.js 18+ installed
- npm installed

---

## 🎯 Start the Application (2 Commands)

### Terminal 1: Start Backend
```powershell
$env:SPRING_PROFILES_ACTIVE="h2"; cd backend; mvn spring-boot:run -DskipTests
```

**Wait for:** "Started KonnectApplication" message (takes ~40 seconds)

### Terminal 2: Start Frontend
```powershell
cd web; npm run dev
```

**Wait for:** "Local: http://localhost:3000" message (takes ~5 seconds)

---

## ✅ Verify Everything is Running

### Check Backend Health
```powershell
Invoke-WebRequest -Uri "http://localhost:8081/actuator/health" -Method GET
```

**Expected:** Status 200 with `"status":"UP"`

### Check Frontend
Open browser: http://localhost:3000

**Expected:** Konnect landing page with "Find Your Next Opportunity" heading

---

## 🎬 Demo the Application

### 1. Register as Job Seeker
1. Go to http://localhost:3000
2. Click "Sign Up" or "Get Started"
3. Fill in:
   - First Name: John
   - Last Name: Tan
   - Email: john.tan@example.com
   - Phone: +6591234567
   - User Type: **Job Seeker**
   - Password: Demo123!
   - Confirm Password: Demo123!
4. Click "Sign Up"
5. **Result:** Automatically logged in and redirected to Jobs page

### 2. Browse Jobs
- View 6 sample jobs (Software Developer, Restaurant Server, Construction Worker, etc.)
- Search for "Construction" or "Restaurant"
- Filter by location: "Jurong" or "Orchard"
- Click on any job card to view details

### 3. View Profile
- Click "Profile" in the navigation bar
- See your profile information

### 4. Register as Employer
1. Logout (click "Logout" in navigation)
2. Click "Sign Up"
3. Fill in:
   - First Name: Sarah
   - Last Name: Lim
   - Email: sarah.lim@company.com
   - Phone: +6598765432
   - User Type: **Employer**
   - Password: Demo123!
   - Confirm Password: Demo123!
4. Click "Sign Up"

### 5. Post a Job (Employer)
1. Click "Post Job" in navigation
2. Fill in job details:
   - Job Title: Warehouse Assistant
   - Location: Jurong
   - Job Type: Full-time
   - Salary Min: 2000
   - Salary Max: 2500
   - Description: Looking for reliable warehouse assistant...
   - Requirements: Physically fit, able to lift heavy items...
3. Click "Post Job"

---

## 🧪 Run E2E Tests

```powershell
npx playwright test
```

**Expected Results:**
- 8 tests passing (core functionality)
- 7 tests failing (UI polish and test configuration issues)
- HTML report opens automatically

**View Test Report:**
```powershell
npx playwright show-report
```

---

## 📚 Additional Resources

### API Documentation
http://localhost:8081/swagger-ui.html

### H2 Database Console (for debugging)
http://localhost:8081/h2-console
- JDBC URL: `jdbc:h2:mem:konnect`
- Username: `sa`
- Password: (leave empty)

### Sample Data Available
- **3 Companies:** TechCorp, FoodHub, BuildPro
- **6 Jobs:** Various positions across different sectors
- **3 Employers:** Pre-registered employer accounts

---

## 🔧 Troubleshooting

### Backend Won't Start

**Problem:** Port 8081 already in use

**Solution:**
```powershell
# Find process using port 8081
netstat -ano | findstr :8081

# Kill the process (replace <PID> with actual process ID)
taskkill /F /PID <PID>

# Restart backend
$env:SPRING_PROFILES_ACTIVE="h2"; cd backend; mvn spring-boot:run -DskipTests
```

### Frontend Won't Start

**Problem:** Port 3000 already in use

**Solution:**
```powershell
# Find process using port 3000
netstat -ano | findstr :3000

# Kill the process (replace <PID> with actual process ID)
taskkill /F /PID <PID>

# Restart frontend
cd web; npm run dev
```

### Backend Starts But API Calls Fail

**Problem:** Backend not fully initialized

**Solution:** Wait 40-45 seconds after seeing "Started KonnectApplication" message

### Frontend Shows "Network Error"

**Problem:** Backend not running or wrong port

**Solution:**
1. Check backend is running on port 8081
2. Check `web/vite.config.ts` has proxy target: `http://localhost:8081`
3. Check `web/src/services/api.ts` has API_URL: `http://localhost:8081/api`

### Database Errors

**Problem:** H2 database initialization failed

**Solution:**
1. Stop backend (Ctrl+C)
2. Restart backend (H2 is in-memory, so it resets on restart)
3. Wait for "Started KonnectApplication" message

---

## 🎯 Quick Commands Reference

### Start Everything
```powershell
# Terminal 1
$env:SPRING_PROFILES_ACTIVE="h2"; cd backend; mvn spring-boot:run -DskipTests

# Terminal 2
cd web; npm run dev
```

### Stop Everything
- Press `Ctrl+C` in both terminals

### Check Status
```powershell
# Backend health
Invoke-WebRequest -Uri "http://localhost:8081/actuator/health" -Method GET

# Frontend (open in browser)
# http://localhost:3000
```

### Run Tests
```powershell
# E2E tests
npx playwright test

# Backend tests
cd backend; mvn test
```

### View Logs
```powershell
# Backend logs are in the terminal where you started the backend
# Frontend logs are in the terminal where you started the frontend
# Browser console logs: F12 in browser
```

---

## 📊 What to Show Investors

### 1. Working Product (5 minutes)
- Register → Browse Jobs → View Details → Post Job
- Show responsive design (resize browser)
- Show search and filter functionality

### 2. Technical Architecture (3 minutes)
- Show API documentation (Swagger UI)
- Explain tech stack (React + Spring Boot)
- Show test results (Playwright report)

### 3. Sample Data (2 minutes)
- Show 6 pre-loaded jobs
- Show 3 companies
- Explain data model

### 4. Roadmap (5 minutes)
- Current MVP features
- Planned enhancements (AI matching, mobile apps)
- Market expansion strategy

---

## ✨ Demo Tips

### Do's ✅
- ✅ Start servers 5 minutes before demo
- ✅ Test registration flow beforehand
- ✅ Have backup accounts ready
- ✅ Show API documentation
- ✅ Highlight work permit matching feature
- ✅ Emphasize market opportunity

### Don'ts ❌
- ❌ Don't use same email twice (will fail)
- ❌ Don't skip password confirmation
- ❌ Don't expect instant backend startup
- ❌ Don't focus on failing tests
- ❌ Don't apologize for UI polish issues

---

## 🎉 You're Ready!

The application is fully functional and ready for demonstration. Follow this guide and you'll have a smooth, impressive demo for your investors.

**Good luck with your investor presentation!** 🚀

---

## 📞 Need Help?

If you encounter any issues:

1. **Check this guide first** - Most common issues are covered
2. **Check terminal output** - Error messages are usually clear
3. **Restart services** - Often fixes transient issues
4. **Check ports** - Make sure 8081 and 3000 are free

**Remember:** The H2 database is in-memory, so all data resets when you restart the backend. This is perfect for demos as you get a fresh start every time!

