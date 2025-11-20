-- Migration for Blue-Collar Job Market Features
-- Version: 2
-- Description: Adds fields and tables specific to non-white collar jobs

-- ============================================
-- Update Jobs Table with Blue-Collar Fields
-- ============================================

ALTER TABLE jobs ADD COLUMN IF NOT EXISTS shift_type VARCHAR(20);
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS shift_start_time VARCHAR(10);
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS shift_end_time VARCHAR(10);
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS hourly_rate_min DECIMAL(10,2);
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS hourly_rate_max DECIMAL(10,2);
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS immediate_hire BOOLEAN DEFAULT FALSE;
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS same_day_pay BOOLEAN DEFAULT FALSE;
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS transportation_provided BOOLEAN DEFAULT FALSE;
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS uniform_provided BOOLEAN DEFAULT FALSE;
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS meals_provided BOOLEAN DEFAULT FALSE;
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS accommodation_provided BOOLEAN DEFAULT FALSE;
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS overtime_available BOOLEAN DEFAULT FALSE;
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS overtime_rate_multiplier DECIMAL(3,2) DEFAULT 1.5;
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS physical_demands VARCHAR(50);
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS language_requirements TEXT;
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS quick_apply_enabled BOOLEAN DEFAULT TRUE;

-- Add indexes for blue-collar search
CREATE INDEX IF NOT EXISTS idx_job_shift_type ON jobs(shift_type);
CREATE INDEX IF NOT EXISTS idx_job_hourly_rate ON jobs(hourly_rate_min, hourly_rate_max);
CREATE INDEX IF NOT EXISTS idx_job_immediate_hire ON jobs(immediate_hire);
CREATE INDEX IF NOT EXISTS idx_job_physical_demands ON jobs(physical_demands);

-- ============================================
-- Update Job Seeker Profiles with Blue-Collar Fields
-- ============================================

ALTER TABLE job_seeker_profiles ADD COLUMN IF NOT EXISTS has_transportation BOOLEAN DEFAULT FALSE;
ALTER TABLE job_seeker_profiles ADD COLUMN IF NOT EXISTS preferred_distance_km INTEGER DEFAULT 10;
ALTER TABLE job_seeker_profiles ADD COLUMN IF NOT EXISTS preferred_shifts TEXT;
ALTER TABLE job_seeker_profiles ADD COLUMN IF NOT EXISTS available_days TEXT;
ALTER TABLE job_seeker_profiles ADD COLUMN IF NOT EXISTS languages_spoken TEXT;
ALTER TABLE job_seeker_profiles ADD COLUMN IF NOT EXISTS preferred_hourly_rate DECIMAL(10,2);
ALTER TABLE job_seeker_profiles ADD COLUMN IF NOT EXISTS can_start_immediately BOOLEAN DEFAULT FALSE;
ALTER TABLE job_seeker_profiles ADD COLUMN IF NOT EXISTS profile_photo_url VARCHAR(255);
ALTER TABLE job_seeker_profiles ADD COLUMN IF NOT EXISTS id_photo_url VARCHAR(255);
ALTER TABLE job_seeker_profiles ADD COLUMN IF NOT EXISTS phone_verified BOOLEAN DEFAULT FALSE;
ALTER TABLE job_seeker_profiles ADD COLUMN IF NOT EXISTS profile_completeness INTEGER DEFAULT 0;

-- Add indexes for job seeker search
CREATE INDEX IF NOT EXISTS idx_profile_distance ON job_seeker_profiles(preferred_distance_km);
CREATE INDEX IF NOT EXISTS idx_profile_hourly_rate ON job_seeker_profiles(preferred_hourly_rate);
CREATE INDEX IF NOT EXISTS idx_profile_immediate ON job_seeker_profiles(can_start_immediately);
CREATE INDEX IF NOT EXISTS idx_profile_phone_verified ON job_seeker_profiles(phone_verified);

-- ============================================
-- Update Certifications Table
-- ============================================

ALTER TABLE certifications ADD COLUMN IF NOT EXISTS certification_type VARCHAR(50);
ALTER TABLE certifications ADD COLUMN IF NOT EXISTS photo_url VARCHAR(255);

CREATE INDEX IF NOT EXISTS idx_cert_type ON certifications(certification_type);
CREATE INDEX IF NOT EXISTS idx_cert_expiry ON certifications(expiry_date);

-- ============================================
-- Create Ratings Table
-- ============================================

CREATE TABLE IF NOT EXISTS ratings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    rater_id UUID NOT NULL,
    rated_user_id UUID NOT NULL,
    application_id UUID NOT NULL,
    rating_type VARCHAR(20) NOT NULL,
    overall_rating INTEGER NOT NULL CHECK (overall_rating >= 1 AND overall_rating <= 5),
    
    -- Worker ratings (given by employers)
    punctuality INTEGER CHECK (punctuality >= 1 AND punctuality <= 5),
    work_quality INTEGER CHECK (work_quality >= 1 AND work_quality <= 5),
    communication INTEGER CHECK (communication >= 1 AND communication <= 5),
    reliability INTEGER CHECK (reliability >= 1 AND reliability <= 5),
    professionalism INTEGER CHECK (professionalism >= 1 AND professionalism <= 5),
    
    -- Employer ratings (given by workers)
    payment_on_time INTEGER CHECK (payment_on_time >= 1 AND payment_on_time <= 5),
    work_environment INTEGER CHECK (work_environment >= 1 AND work_environment <= 5),
    job_description_accuracy INTEGER CHECK (job_description_accuracy >= 1 AND job_description_accuracy <= 5),
    
    comment TEXT,
    would_hire_again BOOLEAN,
    would_work_again BOOLEAN,
    is_verified BOOLEAN DEFAULT FALSE,
    is_reported BOOLEAN DEFAULT FALSE,
    report_reason TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_rating_rater FOREIGN KEY (rater_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_rating_rated FOREIGN KEY (rated_user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_rating_application FOREIGN KEY (application_id) REFERENCES applications(id) ON DELETE CASCADE,
    CONSTRAINT uk_one_rating_per_application UNIQUE (rater_id, application_id)
);

CREATE INDEX idx_rating_rater ON ratings(rater_id);
CREATE INDEX idx_rating_rated ON ratings(rated_user_id);
CREATE INDEX idx_rating_application ON ratings(application_id);
CREATE INDEX idx_rating_overall ON ratings(overall_rating);
CREATE INDEX idx_rating_type ON ratings(rating_type);

-- ============================================
-- Create Quick Applies Table
-- ============================================

CREATE TABLE IF NOT EXISTS quick_applies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    job_id UUID NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    available_start_date VARCHAR(50),
    has_required_skills BOOLEAN,
    has_transportation BOOLEAN,
    additional_notes TEXT,
    status VARCHAR(20) DEFAULT 'SUBMITTED',
    viewed_by_employer BOOLEAN DEFAULT FALSE,
    viewed_at TIMESTAMP,
    converted_to_full_application BOOLEAN DEFAULT FALSE,
    application_id UUID,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_quick_apply_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_quick_apply_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    CONSTRAINT uk_one_quick_apply_per_job UNIQUE (user_id, job_id)
);

CREATE INDEX idx_quick_apply_job ON quick_applies(job_id);
CREATE INDEX idx_quick_apply_user ON quick_applies(user_id);
CREATE INDEX idx_quick_apply_status ON quick_applies(status);
CREATE INDEX idx_quick_apply_created ON quick_applies(created_at);

-- ============================================
-- Create Job Views Table
-- ============================================

CREATE TABLE IF NOT EXISTS job_views (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    job_id UUID NOT NULL,
    user_id UUID,
    ip_address VARCHAR(45),
    user_agent TEXT,
    device_type VARCHAR(20),
    referrer TEXT,
    session_id VARCHAR(100),
    view_duration_seconds INTEGER,
    scrolled_to_bottom BOOLEAN DEFAULT FALSE,
    clicked_apply BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_job_view_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    CONSTRAINT fk_job_view_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_job_view_job ON job_views(job_id);
CREATE INDEX idx_job_view_user ON job_views(user_id);
CREATE INDEX idx_job_view_created ON job_views(created_at);
CREATE INDEX idx_job_view_device ON job_views(device_type);

-- ============================================
-- Insert Common Blue-Collar Job Categories
-- ============================================

-- This is a sample, adjust based on your needs
COMMENT ON COLUMN jobs.shift_type IS 'MORNING, AFTERNOON, NIGHT, SPLIT, FLEXIBLE, ROTATING';
COMMENT ON COLUMN jobs.physical_demands IS 'LIGHT, MODERATE, HEAVY, VERY_HEAVY';
COMMENT ON COLUMN certifications.certification_type IS 'FORKLIFT, CRANE_OPERATOR, DRIVING_LICENSE, FOOD_HANDLER, FIRST_AID, etc.';
COMMENT ON COLUMN ratings.rating_type IS 'EMPLOYER_TO_WORKER or WORKER_TO_EMPLOYER';

-- ============================================
-- Data Quality Checks
-- ============================================

-- Ensure hourly rates are reasonable
ALTER TABLE jobs ADD CONSTRAINT chk_hourly_rate CHECK (
    hourly_rate_min IS NULL OR 
    hourly_rate_max IS NULL OR 
    hourly_rate_min <= hourly_rate_max
);

-- Ensure overtime multiplier is reasonable
ALTER TABLE jobs ADD CONSTRAINT chk_overtime_multiplier CHECK (
    overtime_rate_multiplier IS NULL OR 
    overtime_rate_multiplier >= 1.0 AND overtime_rate_multiplier <= 3.0
);

-- Ensure preferred distance is reasonable
ALTER TABLE job_seeker_profiles ADD CONSTRAINT chk_preferred_distance CHECK (
    preferred_distance_km >= 0 AND preferred_distance_km <= 200
);

-- Ensure profile completeness is percentage
ALTER TABLE job_seeker_profiles ADD CONSTRAINT chk_profile_completeness CHECK (
    profile_completeness >= 0 AND profile_completeness <= 100
);

