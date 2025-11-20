# 🌐 Konnect Web Application - Complete Guide

A modern, responsive web application for easy local testing and development.

---

## ✨ What's New

I've created a **complete web application** alongside your mobile app to make local testing easier on laptops. No need for mobile emulators or Expo!

---

## 🎯 Features

### For Job Seekers:
- ✅ Browse and search jobs
- ✅ View detailed job information
- ✅ Apply for jobs with one click
- ✅ Track application status
- ✅ Manage profile

### For Employers:
- ✅ Post new job listings
- ✅ View all posted jobs
- ✅ Manage applications
- ✅ Company profile

### General:
- ✅ Secure authentication (JWT)
- ✅ Responsive design (mobile, tablet, desktop)
- ✅ Modern UI with Tailwind CSS
- ✅ Fast performance with Vite
- ✅ Type-safe with TypeScript

---

## 🚀 Quick Start

### 1. Install Dependencies

```bash
cd web
npm install
```

### 2. Start the Web App

```bash
npm run dev
```

The app will open at: **http://localhost:3000**

### 3. Start the Backend (if not running)

In a separate terminal:

```bash
# Option 1: Using Docker
docker-compose up -d postgres backend

# Option 2: Using Maven
cd backend
mvn spring-boot:run
```

---

## 📸 Screenshots & Pages

### Public Pages:
- **Login** (`/login`) - Sign in to your account
- **Register** (`/register`) - Create new account (Job Seeker or Employer)

### Protected Pages (Require Login):
- **Home** (`/`) - Dashboard with featured jobs and stats
- **Jobs** (`/jobs`) - Browse and search all jobs
- **Job Details** (`/jobs/:id`) - View job details and apply
- **Post Job** (`/post-job`) - Create new job listing (Employers only)
- **Applications** (`/applications`) - View your applications
- **Profile** (`/profile`) - View and edit your profile

---

## 🛠️ Tech Stack

| Technology | Purpose |
|------------|---------|
| **React 18** | UI library |
| **TypeScript** | Type safety |
| **Vite** | Fast build tool & dev server |
| **React Router** | Client-side routing |
| **Axios** | HTTP client for API calls |
| **Tailwind CSS** | Utility-first CSS framework |

---

## 📁 Project Structure

```
web/
├── src/
│   ├── components/              # Reusable components
│   │   ├── Navbar.tsx          # Navigation bar
│   │   ├── JobCard.tsx         # Job listing card
│   │   └── PrivateRoute.tsx    # Protected route wrapper
│   │
│   ├── context/                 # React context
│   │   └── AuthContext.tsx     # Authentication state
│   │
│   ├── pages/                   # Page components
│   │   ├── Login.tsx           # Login page
│   │   ├── Register.tsx        # Registration page
│   │   ├── Home.tsx            # Dashboard
│   │   ├── Jobs.tsx            # Job listings
│   │   ├── JobDetails.tsx      # Job details
│   │   ├── PostJob.tsx         # Post job form
│   │   ├── Applications.tsx    # Applications list
│   │   └── Profile.tsx         # User profile
│   │
│   ├── services/                # API services
│   │   └── api.ts              # API client & endpoints
│   │
│   ├── App.tsx                  # Main app component
│   ├── main.tsx                 # Entry point
│   └── index.css                # Global styles
│
├── public/                      # Static assets
├── index.html                   # HTML template
├── vite.config.ts              # Vite configuration
├── tailwind.config.js          # Tailwind configuration
├── tsconfig.json               # TypeScript configuration
├── package.json                # Dependencies
└── README.md                   # Documentation
```

---

## 🧪 Testing the Application

### Test Flow 1: Job Seeker

1. **Register as Job Seeker**
   - Go to http://localhost:3000/register
   - Fill in details
   - Select "Job Seeker"
   - Click "Create account"

2. **Browse Jobs**
   - You'll be redirected to the home page
   - Click "Browse Jobs" or navigate to /jobs
   - Use search and filters

3. **Apply for a Job**
   - Click on any job card
   - Review job details
   - Click "Apply Now"
   - Check your applications at /applications

### Test Flow 2: Employer

1. **Register as Employer**
   - Go to http://localhost:3000/register
   - Fill in details
   - Select "Employer"
   - Click "Create account"

2. **Post a Job**
   - Click "Post a Job" in navbar
   - Fill in job details
   - Click "Post Job"

3. **View Applications**
   - Navigate to /applications
   - See all applications for your jobs

---

## 🔐 Authentication

The web app uses the same JWT authentication as the mobile app:

1. **Login** → Receive access token & refresh token
2. **Store tokens** in localStorage
3. **Auto-refresh** when access token expires
4. **Auto-logout** when refresh token expires

### Token Expiry:
- **Access Token**: 15 minutes
- **Refresh Token**: 7 days

---

## 🎨 UI/UX Features

### Responsive Design
- **Desktop**: Full layout with sidebar navigation
- **Tablet**: Optimized for medium screens
- **Mobile**: Touch-friendly, mobile-first design

### Color Scheme
- **Primary**: Blue (#0ea5e9)
- **Background**: Light gray (#f9fafb)
- **Text**: Dark gray (#111827)
- **Success**: Green
- **Error**: Red
- **Warning**: Yellow

### Components
- **Navbar**: Sticky navigation with user menu
- **JobCard**: Attractive job listing cards
- **Forms**: Clean, accessible form inputs
- **Buttons**: Consistent button styles
- **Loading**: Spinner animations
- **Alerts**: Error and success messages

---

## 🔧 Configuration

### Environment Variables

Create `web/.env`:

```env
VITE_API_URL=http://localhost:8080/api
```

### Vite Proxy (Development)

The app uses Vite's proxy to avoid CORS issues:

```typescript
// vite.config.ts
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true,
    }
  }
}
```

---

## 📦 Available Scripts

```bash
# Development
npm run dev          # Start dev server (http://localhost:3000)

# Production
npm run build        # Build for production
npm run preview      # Preview production build

# Code Quality
npm run lint         # Run ESLint
```

---

## 🚀 Production Deployment

### Build for Production

```bash
cd web
npm run build
```

This creates a `dist` folder with optimized static files.

### Deploy Options

#### 1. Vercel (Recommended)
```bash
npm install -g vercel
vercel deploy
```

#### 2. Netlify
- Drag and drop `dist` folder to Netlify
- Or connect GitHub repo

#### 3. AWS S3 + CloudFront
```bash
aws s3 sync dist/ s3://your-bucket-name
```

#### 4. Nginx
```nginx
server {
    listen 80;
    server_name konnect.sg;
    root /var/www/konnect/dist;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api {
        proxy_pass http://localhost:8080;
    }
}
```

---

## 🆚 Web vs Mobile App

| Feature | Web App | Mobile App |
|---------|---------|------------|
| **Platform** | Browser | iOS/Android |
| **Setup** | `npm run dev` | Expo + Emulator |
| **Testing** | Instant in browser | Requires emulator/device |
| **Performance** | Fast | Native performance |
| **Offline** | Limited | Better support |
| **Push Notifications** | Limited | Full support |
| **Camera/GPS** | Limited | Full access |
| **Best For** | Development & Testing | Production & Users |

---

## 🐛 Troubleshooting

### Issue: Cannot connect to backend

**Solution:**
```bash
# Check if backend is running
curl http://localhost:8080/actuator/health

# Check CORS settings in backend
# Verify CORS_ALLOWED_ORIGINS includes http://localhost:3000
```

### Issue: Build errors

**Solution:**
```bash
# Clear cache and reinstall
rm -rf node_modules package-lock.json
npm install

# Clear Vite cache
rm -rf node_modules/.vite
```

### Issue: Styling not working

**Solution:**
```bash
# Verify Tailwind is installed
npm list tailwindcss

# Rebuild
npm run build
```

### Issue: 404 on refresh

**Solution:**
- Configure your server to serve `index.html` for all routes
- See Nginx configuration above

---

## 📊 Performance

### Lighthouse Scores (Target)
- **Performance**: 90+
- **Accessibility**: 95+
- **Best Practices**: 90+
- **SEO**: 90+

### Optimization Tips
- ✅ Code splitting with React.lazy()
- ✅ Image optimization
- ✅ Gzip compression
- ✅ CDN for static assets
- ✅ Caching strategies

---

## 🔄 Development Workflow

### 1. Start Backend
```bash
docker-compose up -d postgres backend
```

### 2. Start Web App
```bash
cd web
npm run dev
```

### 3. Make Changes
- Edit files in `src/`
- Hot reload updates instantly
- Check browser console for errors

### 4. Test
- Test in browser
- Use React DevTools
- Check Network tab for API calls

### 5. Build
```bash
npm run build
npm run preview
```

---

## 📚 Additional Resources

- **React Docs**: https://react.dev
- **Vite Docs**: https://vitejs.dev
- **Tailwind CSS**: https://tailwindcss.com
- **React Router**: https://reactrouter.com

---

## 🎉 Summary

You now have **THREE ways** to test the Konnect platform:

1. **Web App** (http://localhost:3000) - Easiest for laptop testing
2. **Mobile App** (Expo) - For mobile testing
3. **API Docs** (http://localhost:8080/swagger-ui.html) - Direct API testing

**Recommended for local testing: Use the Web App!** 🚀

---

## 📞 Next Steps

1. ✅ Install dependencies: `cd web && npm install`
2. ✅ Start backend: `docker-compose up -d`
3. ✅ Start web app: `npm run dev`
4. ✅ Open browser: http://localhost:3000
5. ✅ Register and test!

**Happy testing!** 🎊

