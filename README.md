# Konnect - Job Platform for Singapore Workpass Holders

> Connecting Singapore's workforce with opportunities

Konnect is a specialized job platform designed for Singapore Workpass holders and non-IT professionals, targeting the underserved market segment not effectively reached by LinkedIn. We focus on blue-collar, service industry, hospitality, retail, healthcare support, logistics, and other non-tech sectors.

## 🎯 Vision

To become the #1 job platform for Singapore's diverse workforce, making job search accessible, simple, and effective for everyone.

## ✨ Key Features

### For Job Seekers
- 📱 **Mobile-First Design** - Optimized for smartphone users
- 🌐 **Multi-Language Support** - English, Mandarin, Malay, Tamil
- 🎯 **Smart Job Matching** - AI-powered recommendations
- ⚡ **One-Tap Apply** - Quick and easy application process
- 💬 **WhatsApp Notifications** - Stay updated via your preferred channel
- 📄 **Resume Builder** - Create professional resumes easily
- 🔍 **Advanced Search** - Filter by location, salary, work permit type
- 📊 **Application Tracking** - Monitor your application status

### For Employers
- 📝 **Easy Job Posting** - Post jobs in minutes
- 👥 **Applicant Management** - Streamlined ATS
- 🎯 **Smart Matching** - Find the right candidates faster
- 📈 **Analytics Dashboard** - Track job performance
- 💼 **Company Branding** - Showcase your company culture
- 💬 **Direct Messaging** - Communicate with candidates
- ⭐ **Featured Listings** - Boost your job visibility

## 🏗️ Architecture

This project consists of two main components:

1. **Backend** - Java Spring Boot REST API (`/backend`)
2. **Mobile App** - React Native with Expo (`/mobile`)

```
Mobile App (React Native) → Backend API (Spring Boot) → PostgreSQL Database
                                    ↓
                        External Services (AWS S3, Email, etc.)
```

### Tech Stack

**Backend:**
- Java 17
- Spring Boot 3.2.0
- Spring Security with JWT
- PostgreSQL 15+
- Maven
- SpringDoc OpenAPI (Swagger)

**Mobile:**
- React Native
- Expo
- TypeScript
- React Navigation
- Axios
- Expo Secure Store

## 📚 Documentation

Comprehensive documentation is available in the `/docs` folder:

- [Platform Overview](./docs/PLATFORM_OVERVIEW.md) - Business context and features
- [System Architecture](./docs/SYSTEM_ARCHITECTURE.md) - Technical architecture and design
- [API Design](./docs/API_DESIGN.md) - API specifications and examples
- [Implementation Roadmap](./docs/IMPLEMENTATION_ROADMAP.md) - Development timeline
- [Tech Stack Justification](./docs/TECH_STACK_JUSTIFICATION.md) - Technology choices

## 🚀 Quick Start

### Prerequisites

**Backend:**
- Java 17+
- Maven 3.8+
- PostgreSQL 15+

**Mobile:**
- Node.js 18+
- Expo CLI
- iOS Simulator (Mac) or Android Studio

### Installation

#### 1. Setup Backend

```bash
cd backend

# Create PostgreSQL database
createdb konnect

# Configure application
# Edit src/main/resources/application.yml with your database credentials

# Build and run
mvn clean install
mvn spring-boot:run
```

Backend will start on `http://localhost:8080`

See [backend/README.md](./backend/README.md) for detailed setup instructions.

#### 2. Setup Mobile App

```bash
cd mobile

# Install dependencies
npm install

# Configure API URL
# Edit app.json and update the apiUrl in extra section

# Start Expo
npm start

# Run on iOS (Mac only)
npm run ios

# Run on Android
npm run android
```

See [mobile/README.md](./mobile/README.md) for detailed setup instructions.
   
   # Stripe
   STRIPE_SECRET_KEY="your-secret-key"
   STRIPE_PUBLISHABLE_KEY="your-publishable-key"
   
   # Google Maps
   NEXT_PUBLIC_GOOGLE_MAPS_API_KEY="your-api-key"
   ```

4. **Set up the database**
   ```bash
   # Generate Prisma client
   npx prisma generate
   
   # Run migrations
   npx prisma migrate dev
   
   # Seed the database (optional)
   npx prisma db seed
   ```

5. **Start the development server**
   ```bash
   npm run dev
   # or
   yarn dev
   # or
   pnpm dev
   ```

6. **Open your browser**
   
   Navigate to [http://localhost:3000](http://localhost:3000)

### Using Docker (Alternative)

```bash
# Build and start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down
```

## 🧪 Testing

```bash
# Run unit tests
npm run test

# Run integration tests
npm run test:integration

# Run e2e tests
npm run test:e2e

# Run all tests with coverage
npm run test:coverage
```

## 📦 Building for Production

```bash
# Build the application
npm run build

# Start production server
npm run start
```

## 🔧 Development Workflow

1. **Create a feature branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```

2. **Make your changes**
   - Write code
   - Add tests
   - Update documentation

3. **Run tests and linting**
   ```bash
   npm run lint
   npm run test
   ```

4. **Commit your changes**
   ```bash
   git add .
   git commit -m "feat: add your feature description"
   ```

5. **Push and create a pull request**
   ```bash
   git push origin feature/your-feature-name
   ```

## 📊 Project Structure

```
konnect/
├── app/                    # Next.js app directory
│   ├── (auth)/            # Authentication pages
│   ├── (dashboard)/       # Dashboard pages
│   ├── api/               # API routes
│   └── layout.tsx         # Root layout
├── components/            # React components
│   ├── ui/               # shadcn/ui components
│   ├── forms/            # Form components
│   └── layouts/          # Layout components
├── lib/                   # Utility functions
│   ├── db/               # Database utilities
│   ├── auth/             # Authentication utilities
│   └── utils/            # General utilities
├── prisma/               # Prisma schema and migrations
│   ├── schema.prisma     # Database schema
│   └── migrations/       # Database migrations
├── public/               # Static assets
├── docs/                 # Documentation
├── tests/                # Test files
│   ├── unit/            # Unit tests
│   ├── integration/     # Integration tests
│   └── e2e/             # End-to-end tests
├── .env.example          # Environment variables template
├── docker-compose.yml    # Docker compose configuration
├── package.json          # Dependencies and scripts
└── README.md            # This file
```

## 🤝 Contributing

We welcome contributions! Please see our [Contributing Guide](./CONTRIBUTING.md) for details.

1. Fork the repository
2. Create your feature branch
3. Commit your changes
4. Push to the branch
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](./LICENSE) file for details.

## 🙏 Acknowledgments

- Next.js team for the amazing framework
- Vercel for hosting and deployment
- shadcn for the beautiful UI components
- All contributors and supporters

## 📞 Contact

- **Website**: [https://konnect.sg](https://konnect.sg)
- **Email**: hello@konnect.sg
- **Twitter**: [@KonnectSG](https://twitter.com/KonnectSG)
- **LinkedIn**: [Konnect Singapore](https://linkedin.com/company/konnect-sg)

## 🗺️ Roadmap

### Phase 1: MVP (Q1 2024) ✅
- [x] User authentication
- [x] Job posting and search
- [x] Application management
- [x] Basic notifications

### Phase 2: Growth (Q2 2024) 🚧
- [ ] Multi-language support
- [ ] WhatsApp integration
- [ ] AI-powered matching
- [ ] PWA launch

### Phase 3: Scale (Q3-Q4 2024) 📋
- [ ] Premium features
- [ ] Advanced analytics
- [ ] Enterprise solutions
- [ ] Regional expansion

### Phase 4: Expansion (2025+) 🔮
- [ ] SEA market expansion
- [ ] Additional services
- [ ] Community features
- [ ] AI automation

---

Made with ❤️ in Singapore 🇸🇬

