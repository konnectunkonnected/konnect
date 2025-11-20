# Konnect Mobile App - React Native

Mobile application for the Konnect job platform built with React Native and Expo.

## 🚀 Tech Stack

- **React Native** - Mobile framework
- **Expo** - Development platform
- **TypeScript** - Type-safe JavaScript
- **React Navigation** - Navigation library
- **Axios** - HTTP client
- **Expo Secure Store** - Secure token storage
- **Expo AsyncStorage** - Local data storage

## 📋 Prerequisites

- Node.js 18+ and npm/yarn
- Expo CLI: `npm install -g expo-cli`
- iOS Simulator (Mac only) or Android Studio
- Expo Go app on your physical device (optional)

## 🛠️ Setup Instructions

### 1. Install Dependencies

```bash
cd mobile
npm install
```

### 2. Configure API URL

Edit `mobile/app.json` and update the API URL:

```json
{
  "expo": {
    "extra": {
      "apiUrl": "http://YOUR_IP_ADDRESS:8080/api"
    }
  }
}
```

**Important:** 
- For iOS Simulator: Use `http://localhost:8080/api`
- For Android Emulator: Use `http://10.0.2.2:8080/api`
- For Physical Device: Use your computer's IP address (e.g., `http://192.168.1.100:8080/api`)

To find your IP address:
```bash
# Windows
ipconfig

# Mac/Linux
ifconfig
```

### 3. Start the Development Server

```bash
npm start
```

This will open the Expo Developer Tools in your browser.

### 4. Run on Device/Simulator

**Option A: Physical Device**
1. Install "Expo Go" app from App Store or Play Store
2. Scan the QR code from the terminal or browser
3. The app will load on your device

**Option B: iOS Simulator (Mac only)**
```bash
npm run ios
```

**Option C: Android Emulator**
```bash
npm run android
```

## 📁 Project Structure

```
mobile/
├── src/
│   ├── context/
│   │   └── AuthContext.tsx       # Authentication context
│   ├── navigation/
│   │   ├── AppNavigator.tsx      # Root navigator
│   │   ├── AuthNavigator.tsx     # Auth screens navigator
│   │   └── MainNavigator.tsx     # Main app navigator
│   ├── screens/
│   │   ├── auth/
│   │   │   ├── WelcomeScreen.tsx
│   │   │   ├── LoginScreen.tsx
│   │   │   └── RegisterScreen.tsx
│   │   └── main/
│   │       ├── HomeScreen.tsx
│   │       ├── JobsScreen.tsx
│   │       ├── ApplicationsScreen.tsx
│   │       └── ProfileScreen.tsx
│   └── services/
│       └── api.ts                # API service with Axios
├── App.tsx                       # App entry point
├── app.json                      # Expo configuration
├── package.json
└── tsconfig.json
```

## 🔑 Features

### Authentication
- ✅ Welcome screen with app introduction
- ✅ User registration (Job Seeker / Employer)
- ✅ User login with email and password
- ✅ JWT token management with auto-refresh
- ✅ Secure token storage using Expo Secure Store
- ✅ Automatic logout on token expiration

### Job Seeker Features
- ✅ Browse and search jobs
- ✅ View job details
- ✅ Apply for jobs
- ✅ Track application status
- ✅ View application history
- ✅ Withdraw applications
- ✅ Featured jobs section
- ✅ Profile management

### Employer Features
- ✅ View posted jobs
- ✅ Create new job postings
- ✅ Manage applications
- ✅ Update application status
- ✅ Dashboard with statistics

### UI/UX
- ✅ Clean, modern design
- ✅ Bottom tab navigation
- ✅ Pull-to-refresh on all lists
- ✅ Infinite scroll pagination
- ✅ Loading states and error handling
- ✅ Empty states with helpful messages
- ✅ Status badges with color coding
- ✅ Responsive layouts

## 🔐 Authentication Flow

1. **First Launch**: User sees Welcome screen
2. **Registration**: User creates account (Job Seeker or Employer)
3. **Login**: User enters credentials
4. **Token Storage**: Access and refresh tokens stored securely
5. **Auto-Refresh**: Tokens automatically refreshed when expired
6. **Logout**: Tokens cleared from secure storage

## 📱 Screens

### Auth Screens
- **Welcome**: App introduction with Get Started and Sign In buttons
- **Register**: User registration form with user type selection
- **Login**: Email and password login form

### Main Screens
- **Home**: Dashboard with featured jobs and quick actions
- **Jobs**: Browse and search all available jobs
- **Applications**: View and manage job applications
- **Profile**: User profile and settings

## 🌐 API Integration

The app communicates with the backend API using Axios. All API calls are centralized in `src/services/api.ts`.

### API Endpoints Used

**Authentication**
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user
- `POST /api/auth/refresh` - Refresh access token
- `POST /api/auth/logout` - Logout user

**Jobs**
- `GET /api/jobs` - Get all jobs with search/filter
- `GET /api/jobs/{id}` - Get job details
- `GET /api/jobs/featured` - Get featured jobs
- `POST /api/jobs` - Create job (employer)
- `PUT /api/jobs/{id}` - Update job (employer)
- `DELETE /api/jobs/{id}` - Delete job (employer)

**Applications**
- `POST /api/applications` - Apply for job
- `GET /api/applications/my-applications` - Get my applications
- `GET /api/applications/{id}` - Get application details
- `POST /api/applications/{id}/withdraw` - Withdraw application
- `GET /api/applications/job/{jobId}` - Get applications for job (employer)
- `PATCH /api/applications/{id}/status` - Update status (employer)

## 🔧 Configuration

### Environment Variables

The app uses Expo's `extra` configuration in `app.json`:

```json
{
  "expo": {
    "extra": {
      "apiUrl": "http://localhost:8080/api"
    }
  }
}
```

Access in code:
```typescript
import Constants from 'expo-constants';
const API_URL = Constants.expoConfig?.extra?.apiUrl;
```

## 🧪 Testing

### Manual Testing Checklist

**Authentication**
- [ ] Register as Job Seeker
- [ ] Register as Employer
- [ ] Login with valid credentials
- [ ] Login with invalid credentials
- [ ] Logout
- [ ] Token auto-refresh

**Job Seeker Flow**
- [ ] Browse jobs
- [ ] Search jobs by keyword
- [ ] View job details
- [ ] Apply for job
- [ ] View applications
- [ ] Withdraw application

**Employer Flow**
- [ ] View posted jobs
- [ ] Create new job
- [ ] View applications for job
- [ ] Update application status

## 📦 Building for Production

### iOS

```bash
# Build for iOS
expo build:ios

# Or use EAS Build (recommended)
eas build --platform ios
```

### Android

```bash
# Build APK
expo build:android -t apk

# Build AAB for Play Store
expo build:android -t app-bundle

# Or use EAS Build (recommended)
eas build --platform android
```

## 🐛 Troubleshooting

### Cannot connect to backend

1. Ensure backend is running on `http://localhost:8080`
2. Check API URL in `app.json`
3. For physical device, use your computer's IP address
4. Ensure device and computer are on the same network
5. Check firewall settings

### Expo Go not loading

1. Ensure Expo CLI is up to date: `npm install -g expo-cli`
2. Clear Expo cache: `expo start -c`
3. Restart Metro bundler

### Build errors

1. Clear node modules: `rm -rf node_modules && npm install`
2. Clear Expo cache: `expo start -c`
3. Update dependencies: `npm update`

## 📚 Resources

- [React Native Documentation](https://reactnative.dev/)
- [Expo Documentation](https://docs.expo.dev/)
- [React Navigation](https://reactnavigation.org/)
- [Axios Documentation](https://axios-http.com/)

## 🎨 Design System

### Colors
- **Primary**: `#007AFF` (iOS Blue)
- **Success**: `#34C759` (Green)
- **Warning**: `#FF9500` (Orange)
- **Danger**: `#FF3B30` (Red)
- **Gray**: `#8E8E93`
- **Background**: `#F5F5F5`

### Typography
- **Title**: 32px, Bold
- **Heading**: 20px, Bold
- **Body**: 16px, Regular
- **Caption**: 12px, Regular

## 🚀 Future Enhancements

- [ ] Push notifications
- [ ] In-app messaging
- [ ] Resume upload and management
- [ ] Advanced job filters
- [ ] Saved jobs / Favorites
- [ ] Job recommendations
- [ ] Dark mode
- [ ] Multi-language support
- [ ] Offline mode
- [ ] Social login (Google, Facebook)

## 📞 Support

For issues or questions:
- Email: dev@konnect.sg
- GitHub Issues: [Create an issue](https://github.com/yourusername/konnect/issues)

## 📄 License

Proprietary - Internal Use Only

