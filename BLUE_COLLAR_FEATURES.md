# Blue-Collar Job Market Features - Implementation Guide

**Date**: November 20, 2024  
**Focus**: Non-White Collar Jobs (Skilled Trades, Service Workers, Manual Labor)  
**Status**: 🚧 IN PROGRESS

---

## 🎯 Vision

Transform Konnect into Singapore's leading platform for connecting **blue-collar workers** with employers through:
- **Mobile-first** experience
- **Quick apply** functionality
- **Location-based** job matching
- **Shift-based** scheduling
- **Hourly wage** transparency
- **Skills verification**
- **Trust through ratings**

---

## ✅ Completed Features

### 1. Database Schema Enhancements

#### Job Entity - New Fields
```java
// Shift Management
- shiftType: MORNING, AFTERNOON, NIGHT, SPLIT, FLEXIBLE, ROTATING
- shiftStartTime: "06:00"
- shiftEndTime: "14:00"

// Compensation
- hourlyRateMin: $15.00
- hourlyRateMax: $25.00
- overtimeAvailable: true
- overtimeRateMultiplier: 1.5x
- sameDayPay: false

// Benefits & Conditions
- transportationProvided: false
- uniformProvided: true
- mealsProvided: true
- accommodationProvided: false

// Requirements
- physicalDemands: LIGHT, MODERATE, HEAVY, VERY_HEAVY
- languageRequirements: "ENGLISH,MANDARIN,MALAY"
- immediateHire: true
- quickApplyEnabled: true
```

#### Job Seeker Profile - New Fields
```java
// Preferences
- hasTransportation: false
- preferredDistanceKm: 10
- preferredShifts: "MORNING,AFTERNOON"
- availableDays: "MON,TUE,WED,THU,FRI"
- languagesSpoken: "ENGLISH,MANDARIN"
- preferredHourlyRate: $18.00
- canStartImmediately: true

// Profile Enhancement
- profilePhotoUrl: URL
- idPhotoUrl: URL (for verification)
- phoneVerified: true
- profileCompleteness: 85%
```

####Certification Entity - Enhanced
```java
- certificationType: 
  * Construction: FORKLIFT, CRANE_OPERATOR, WELDING, SCAFFOLDING
  * Transportation: DRIVING_LICENSE_CLASS_3, COMMERCIAL_VEHICLE
  * Healthcare: FIRST_AID, CPR, CNA
  * F&B: FOOD_HANDLER, FOOD_SAFETY, HACCP
  * Security: SECURITY_LICENSE, CROWD_CONTROL
- photoUrl: Certificate photo upload
- expiryDate: Tracking expiration
- isVerified: Verification status
```

### 2. New Entities Created

#### Rating System
```java
Rating {
  - rater: User (giving rating)
  - ratedUser: User (receiving rating)
  - application: Related job application
  - ratingType: EMPLOYER_TO_WORKER | WORKER_TO_EMPLOYER
  - overallRating: 1-5 stars
  
  // Worker Ratings (by employers)
  - punctuality: 1-5
  - workQuality: 1-5
  - communication: 1-5
  - reliability: 1-5
  - professionalism: 1-5
  - wouldHireAgain: boolean
  
  // Employer Ratings (by workers)
  - paymentOnTime: 1-5
  - workEnvironment: 1-5
  - jobDescriptionAccuracy: 1-5
  - wouldWorkAgain: boolean
}
```

#### Quick Apply
```java
QuickApply {
  - user: Job seeker
  - job: Job posting
  - phoneNumber: Contact number
  - availableStartDate: "Immediately", "1 week", etc.
  - hasRequiredSkills: boolean
  - hasTransportation: boolean
  - additionalNotes: Optional message
  - status: SUBMITTED, VIEWED, SHORTLISTED, CONTACTED, REJECTED
  - viewedByEmployer: boolean
  - convertedToFullApplication: boolean
}
```

#### Job Views Analytics
```java
JobView {
  - job: Job posting
  - user: Viewer (nullable for anonymous)
  - ipAddress: IP tracking
  - deviceType: MOBILE, TABLET, DESKTOP
  - viewDurationSeconds: Time spent viewing
  - scrolledToBottom: Engagement metric
  - clickedApply: Conversion tracking
  - sessionId: Session tracking
}
```

### 3. Services Implemented

#### LocationService
```java
- calculateDistance(lat1, lon1, lat2, lon2): Haversine formula
- estimateCommuteTime(distanceKm): Minutes based on Singapore context
- isWithinRange(distance, maxDistance): Boolean check
- getDistanceCategory(distanceKm): "Very Close", "Nearby", etc.
- formatDistance(distanceKm): "2.3km" or "850m"
```

### 4. Repositories Created

- **RatingRepository**: Query ratings, calculate averages, find top-rated users
- **QuickApplyRepository**: Manage quick applications, track conversions
- **JobViewRepository**: Analytics, trending jobs, conversion rates

### 5. Database Migration
- **V2__Add_Blue_Collar_Features.sql**: Complete migration script
- All new columns with proper indexes
- Foreign key constraints
- Data validation constraints

---

## 🚧 In Progress Features

### 1. Location-Based Job Search
**Implementation Status**: Repositories created, service layer next

**Requirements**:
- Search jobs within X km radius
- Calculate distance from user's location
- Sort by distance
- Show commute time estimates
- Filter by maximum distance preference

**API Endpoint** (to be created):
```
GET /api/jobs/search-nearby
Parameters:
  - latitude: User's latitude
  - longitude: User's longitude
  - maxDistance: Maximum distance in km
  - page, size: Pagination
Response:
  - jobs: List with distance calculations
  - distanceKm: Distance from user
  - commuteTimeMinutes: Estimated time
```

### 2. Shift-Based Job Management
**Implementation Status**: Entity fields added, CRUD operations next

**Requirements**:
- Create jobs with specific shift times
- Filter jobs by shift preference
- Display shift information prominently
- Handle rotating shifts
- Overtime availability indication

### 3. Quick Apply Feature
**Implementation Status**: Entity and repository done, controller/service next

**User Flow**:
1. Job seeker clicks "Quick Apply"
2. Pre-filled form with profile data
3. Confirms phone number, availability
4. Optional 2-3 screening questions
5. Instant submission
6. Employer gets notification

### 4. Rating System
**Implementation Status**: Entity and repository done, API endpoints next

**Features**:
- Post-job completion rating prompts
- Mutual rating system
- Average rating display on profiles
- Rating breakdown (punctuality, quality, etc.)
- Verified ratings only from completed jobs
- Report inappropriate ratings

### 5. SMS Notification Service
**Implementation Status**: Not started

**Integration Options**:
- Twilio
- AWS SNS
- MessageBird (Singapore-focused)

**Notifications**:
- New job matches
- Application status changes
- Interview invitations
- Quick apply received
- Payment reminders (for employers)
- Shift reminders

---

## 📱 Mobile-First Features

### Priority Optimizations:

#### 1. Simplified Job Cards
```
┌─────────────────────────────────────┐
│ 🍔 F&B Crew                         │
│ McDonald's Jurong Point             │
│                                      │
│ $12-15/hr  📍 2.3km  ⏰ Morning     │
│ • Meals provided                     │
│ • Uniform provided                   │
│                                      │
│ [Quick Apply]  [Save]              │
└─────────────────────────────────────┘
```

#### 2. Quick Apply Form (3 Steps)
```
Step 1: Confirm Details
  - Name: [Pre-filled]
  - Phone: [Pre-filled, editable]
  - Available to start: [Dropdown]

Step 2: Screening (Optional)
  - Do you have F&B experience? [Yes/No]
  - Can work weekends? [Yes/No]

Step 3: Confirm & Submit
  - Review and submit
```

#### 3. Job Search Filters
```
Location: Within 5km 📍
Shift: Morning ☀️
Pay: $12-20/hr 💰
Start: Immediate 🚀
Benefits: Transport, Meals 🍽️
```

---

## 🎨 UI/UX Recommendations

### Job Listing Page
```
Priority Information Display:
1. Hourly rate (large, bold)
2. Distance from user
3. Shift times
4. Quick apply button
5. Benefits icons
6. Employer rating
```

### Job Detail Page Sections
```
1. Quick Facts (Rate, Location, Shift)
2. What You'll Do (Simple bullet points)
3. Requirements (Skills checklist)
4. Benefits (Visual icons)
5. About the Employer (Rating, reviews)
6. [Quick Apply] Button (sticky at bottom)
```

### Profile Completion Wizard
```
Step 1: Basic Info (Name, Phone, Location)
Step 2: Work Preferences (Shifts, Distance, Pay)
Step 3: Skills & Certifications (Checkboxes)
Step 4: Upload ID/Certificates
Step 5: Profile Photo
```

---

## 🔧 Technical Implementation Status

### Completed ✅
- [x] Database schema design
- [x] Entity classes with validation
- [x] Flyway migration scripts
- [x] Basic repositories
- [x] Location calculation service

### In Progress 🚧
- [ ] Quick Apply service layer
- [ ] Rating service layer
- [ ] Location-based search API
- [ ] Mobile-optimized DTOs

### Pending ⏳
- [ ] SMS notification integration
- [ ] Quick Apply API endpoints
- [ ] Rating API endpoints
- [ ] Job search with distance filtering
- [ ] Frontend mobile components
- [ ] Certification verification workflow
- [ ] Rating dashboard for users
- [ ] Analytics dashboard for employers

---

## 🚀 Next Steps (Immediate)

### 1. Complete Service Layer (Current Focus)
```java
QuickApplyService:
  - createQuickApply()
  - convertToFullApplication()
  - markAsViewed()
  - updateStatus()
  
RatingService:
  - createRating()
  - getAverageRating()
  - getRatingBreakdown()
  - reportRating()
  
JobSearchService (Enhanced):
  - searchNearbyJobs()
  - searchByShift()
  - searchByHourlyRate()
  - getJobRecommendations()
```

### 2. Create DTOs for API Responses
```java
QuickApplyRequest
QuickApplyResponse
RatingRequest
RatingResponse
NearbyJobsRequest
JobWithDistanceResponse
```

### 3. Build REST Controllers
```java
QuickApplyController:
  POST /api/quick-apply
  GET /api/quick-apply/my-applications
  PUT /api/quick-apply/{id}/status
  
RatingController:
  POST /api/ratings
  GET /api/ratings/user/{userId}
  GET /api/ratings/average/{userId}
  
JobController (Enhanced):
  GET /api/jobs/nearby
  GET /api/jobs/by-shift/{shiftType}
  GET /api/jobs/immediate-hire
```

---

## 📊 Success Metrics

### User Engagement
- Quick apply conversion rate: Target 40%+
- Profile completion rate: Target 80%+
- Average time to apply: Target < 2 minutes
- Return user rate: Target 60%+

### Marketplace Health
- Jobs filled within 48 hours: Target 30%+
- Average employer rating: Target 4.0+
- Average worker rating: Target 4.0+
- Repeat hiring rate: Target 50%+

### Platform Growth
- Mobile traffic: Target 85%+
- Jobs posted daily: Track trend
- Active job seekers: Track growth
- Application-to-interview ratio: Target 20%+

---

## 🌍 Singapore Market Context

### Target Job Categories
1. **Food & Beverage** (30%)
   - Kitchen crew, service staff, baristas
   - Dishwashers, food prep, delivery

2. **Retail** (20%)
   - Sales associates, cashiers, stock clerks
   - Visual merchandisers, customer service

3. **Logistics & Transport** (15%)
   - Warehouse workers, forklift operators
   - Delivery drivers, packers, loaders

4. **Construction & Maintenance** (15%)
   - General workers, skilled trades
   - Cleaners, technicians, electricians

5. **Healthcare Support** (10%)
   - CNAs, patient care assistants
   - Medical orderlies, clinic assistants

6. **Security & Hospitality** (10%)
   - Security guards, hotel staff
   - Event staff, ushers, attendants

### Singapore-Specific Considerations
- **Work Permit Types**: Essential for foreign workers
- **MOM Regulations**: Compliance with employment laws
- **CPF Requirements**: For Singaporean/PR workers
- **Levy Payments**: For foreign worker employers
- **Language**: English + Mandarin + Malay + Tamil support
- **Location**: MRT accessibility important
- **Cultural**: Respectful of all job types

---

## 💡 Future Enhancements (Phase 5+)

### Advanced Features
1. **AI Job Matching**
   - Skills-based recommendations
   - Success prediction
   - Optimal shift matching

2. **WhatsApp Integration**
   - Job alerts via WhatsApp
   - Quick apply via WhatsApp
   - Chat with employers

3. **Video Profiles**
   - 30-second self-introduction
   - Skills demonstration videos
   - Employer intro videos

4. **Referral System**
   - Worker referral bonuses
   - Employer referral credits
   - Team hiring features

5. **Gig Economy Features**
   - One-day jobs
   - Event staffing
   - Temporary assignments
   - Instant booking

6. **Financial Services**
   - Early wage access
   - Salary advances
   - Insurance products
   - Banking integration

---

## 📞 Integration Partners (Potential)

### Payment & Payroll
- PayNow, GrabPay, PayLah!
- ADP, Talenox (Payroll)

### Verification Services
- Singpass (ID verification)
- SkillsFuture (Skills verification)
- MOM APIs (Work permit)

### Communication
- Twilio (SMS)
- WhatsApp Business API
- Telegram Bot API

### Maps & Location
- Google Maps API
- OneMap API (Singapore govt)
- HERE Maps

---

## 📝 Documentation Needs

### For Developers
- [ ] API documentation (Swagger/Postman)
- [ ] Database schema diagram
- [ ] Service layer architecture
- [ ] Testing guidelines

### For Users
- [ ] Job seeker guide
- [ ] Employer guide
- [ ] Quick apply tutorial
- [ ] Rating system explanation

### For Operations
- [ ] Moderation guidelines
- [ ] Rating dispute process
- [ ] Verification procedures
- [ ] Support escalation

---

## ⚠️ Important Considerations

### Privacy & Security
- Phone number validation required
- ID photo encryption
- Rating moderation
- Personal data protection (PDPA compliance)

### Fair Employment
- No discrimination in job postings
- Clear wage information
- Accurate job descriptions
- Reasonable working conditions

### Platform Integrity
- Fake profile detection
- Review authenticity
- Job posting verification
- Employer legitimacy checks

---

**Status**: Actively implementing blue-collar features  
**Next Milestone**: Complete service layer and API endpoints  
**ETA for MVP**: 2-3 weeks  
**Target Launch**: Q1 2025

---

**Note**: This document is a living guide and will be updated as features are completed.

