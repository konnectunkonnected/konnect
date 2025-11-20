# Konnect Web Application

Modern web application for the Konnect job platform built with React, TypeScript, Vite, and Tailwind CSS.

## 🚀 Features

- **Authentication**: Login and registration with JWT tokens
- **Job Browsing**: Search and filter jobs
- **Job Details**: View detailed job information
- **Apply for Jobs**: Submit applications (Job Seekers)
- **Post Jobs**: Create job listings (Employers)
- **Applications**: Track application status
- **Profile Management**: View and edit user profile
- **Responsive Design**: Works on desktop, tablet, and mobile

## 🛠️ Tech Stack

- **React 18** - UI library
- **TypeScript** - Type safety
- **Vite** - Fast build tool
- **React Router** - Client-side routing
- **Axios** - HTTP client
- **Tailwind CSS** - Utility-first CSS framework

## 📦 Installation

1. **Install dependencies:**
   ```bash
   cd web
   npm install
   ```

2. **Configure API URL (optional):**
   
   Create a `.env` file in the `web` directory:
   ```env
   VITE_API_URL=http://localhost:8080/api
   ```

3. **Start development server:**
   ```bash
   npm run dev
   ```

4. **Open in browser:**
   ```
   http://localhost:3000
   ```

## 🏗️ Project Structure

```
web/
├── src/
│   ├── components/         # Reusable components
│   │   ├── Navbar.tsx
│   │   ├── JobCard.tsx
│   │   └── PrivateRoute.tsx
│   ├── context/           # React context providers
│   │   └── AuthContext.tsx
│   ├── pages/             # Page components
│   │   ├── Login.tsx
│   │   ├── Register.tsx
│   │   ├── Home.tsx
│   │   ├── Jobs.tsx
│   │   ├── JobDetails.tsx
│   │   ├── PostJob.tsx
│   │   ├── Applications.tsx
│   │   └── Profile.tsx
│   ├── services/          # API services
│   │   └── api.ts
│   ├── App.tsx            # Main app component
│   ├── main.tsx           # Entry point
│   └── index.css          # Global styles
├── public/                # Static assets
├── index.html             # HTML template
├── vite.config.ts         # Vite configuration
├── tailwind.config.js     # Tailwind configuration
├── tsconfig.json          # TypeScript configuration
└── package.json           # Dependencies
```

## 🔧 Available Scripts

- `npm run dev` - Start development server
- `npm run build` - Build for production
- `npm run preview` - Preview production build
- `npm run lint` - Run ESLint

## 🌐 API Integration

The web app connects to the backend API at `http://localhost:8080/api` by default.

### API Endpoints Used:

**Authentication:**
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user
- `POST /api/auth/logout` - Logout user
- `POST /api/auth/refresh` - Refresh access token
- `GET /api/auth/me` - Get current user

**Jobs:**
- `GET /api/jobs` - Get all jobs
- `GET /api/jobs/:id` - Get job by ID
- `POST /api/jobs` - Create job (Employer only)
- `GET /api/jobs/search?query=` - Search jobs
- `GET /api/jobs/featured` - Get featured jobs

**Applications:**
- `GET /api/applications` - Get user's applications
- `POST /api/applications` - Submit application
- `PATCH /api/applications/:id/status` - Update status

**Users:**
- `GET /api/users/profile` - Get user profile
- `PUT /api/users/profile` - Update profile

## 🔐 Authentication Flow

1. User logs in with email and password
2. Backend returns access token and refresh token
3. Access token is stored in localStorage
4. Access token is sent with every API request
5. If access token expires, refresh token is used to get new access token
6. If refresh token expires, user is redirected to login

## 🎨 Styling

The app uses Tailwind CSS for styling with a custom color palette:

- **Primary Color**: Blue (#0ea5e9)
- **Background**: Gray (#f9fafb)
- **Text**: Gray (#111827)

## 📱 Responsive Design

The app is fully responsive and works on:
- Desktop (1024px+)
- Tablet (768px - 1023px)
- Mobile (< 768px)

## 🧪 Testing the App

### 1. Start Backend
Make sure the backend is running on `http://localhost:8080`

### 2. Register a User
- Go to http://localhost:3000/register
- Fill in the form
- Choose "Job Seeker" or "Employer"
- Click "Create account"

### 3. Browse Jobs
- Go to http://localhost:3000/jobs
- Search and filter jobs
- Click on a job to view details

### 4. Apply for Jobs (Job Seeker)
- Click on a job
- Click "Apply Now"
- View your applications at /applications

### 5. Post a Job (Employer)
- Go to http://localhost:3000/post-job
- Fill in the job details
- Click "Post Job"

## 🚀 Production Build

1. **Build the app:**
   ```bash
   npm run build
   ```

2. **Preview the build:**
   ```bash
   npm run preview
   ```

3. **Deploy:**
   
   The `dist` folder contains the production build. Deploy it to:
   - **Vercel**: `vercel deploy`
   - **Netlify**: Drag and drop `dist` folder
   - **AWS S3**: Upload `dist` folder
   - **Nginx**: Serve `dist` folder

## 🔧 Environment Variables

Create a `.env` file in the `web` directory:

```env
# API URL (default: http://localhost:8080/api)
VITE_API_URL=http://localhost:8080/api
```

## 📝 Notes

- The app uses Vite's proxy feature to avoid CORS issues in development
- Access tokens expire after 15 minutes
- Refresh tokens expire after 7 days
- All routes except /login and /register require authentication

## 🐛 Troubleshooting

### Cannot connect to backend
- Make sure backend is running on port 8080
- Check CORS settings in backend
- Verify API URL in .env file

### Build errors
- Delete `node_modules` and run `npm install` again
- Clear Vite cache: `rm -rf node_modules/.vite`

### Styling issues
- Make sure Tailwind CSS is properly configured
- Check if PostCSS is installed

## 📞 Support

For issues or questions, please contact the development team.

---

**Happy coding!** 🎉

