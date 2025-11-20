# Changelog

All notable changes to the Konnect project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- CI/CD pipeline with GitHub Actions
  - Backend testing and build workflow
  - Frontend testing and build workflow
  - Mobile app build workflow
  - Dependency review workflow
- Comprehensive root `.gitignore` file
- Environment variable templates (`.env.example`) for all components
- Security improvements:
  - Rate limiting filter (100 req/min, 1000 req/hour)
  - Security headers filter (CSP, X-Frame-Options, etc.)
  - Fixed JWT secret exposure vulnerability
- Documentation:
  - `CURRENT_STATE.md` - Accurate current implementation state
  - `CONTRIBUTING.md` - Contributor guidelines
  - `LICENSE` - MIT License
  - `CHANGELOG.md` - This file

### Changed
- Updated JWT configuration to require environment variables
- Updated SecurityConfig to include new security filters
- Updated web and mobile `.gitignore` to allow `.env.example` files

### Security
- Fixed hardcoded JWT secret in application.yml
- Added rate limiting to prevent API abuse
- Added security headers to protect against common attacks
- Improved CORS configuration

## [1.0.0] - 2024-11-20

### Added
- Initial MVP release
- User authentication with JWT
- Job posting and management
- Job application system
- Basic job search
- User profiles (Job Seekers & Employers)
- Company management
- PostgreSQL database with Flyway migrations
- React web frontend with Vite
- React Native mobile app with Expo
- Spring Boot backend API
- Docker support with multi-stage builds
- Swagger/OpenAPI documentation
- Spring Boot Actuator for health checks
- Basic E2E tests with Playwright

### Backend Features
- User registration and login
- JWT-based authentication with refresh tokens
- Role-based access control (RBAC)
- Job CRUD operations
- Application management
- Job search with filtering
- Featured jobs
- Company profiles
- Skills management

### Frontend Features (Web)
- User authentication flows
- Job browsing and search
- Job details page
- Application submission
- User profile management
- Responsive design with Tailwind CSS
- Protected routes

### Mobile Features
- User authentication
- Job browsing
- Application management
- Profile management
- Native navigation with React Navigation

## [0.1.0] - 2024-11-01

### Added
- Project initialization
- Basic project structure
- Documentation setup

---

## Version History Summary

- **1.0.0** (2024-11-20): Initial MVP release
- **Unreleased**: Phase 1 improvements (CI/CD, security, documentation)

---

## Types of Changes

- **Added** for new features
- **Changed** for changes in existing functionality
- **Deprecated** for soon-to-be removed features
- **Removed** for now removed features
- **Fixed** for any bug fixes
- **Security** for vulnerability fixes

---

For more details on each release, see the [Releases](https://github.com/your-org/konnect/releases) page.

