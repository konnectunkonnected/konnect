package sg.konnect.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sg.konnect.dto.job.CreateJobRequest;
import sg.konnect.dto.job.JobResponse;
import sg.konnect.entity.Company;
import sg.konnect.entity.Job;
import sg.konnect.entity.User;
import sg.konnect.exception.BadRequestException;
import sg.konnect.exception.ResourceNotFoundException;
import sg.konnect.repository.CompanyRepository;
import sg.konnect.repository.JobRepository;
import sg.konnect.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobService {
    
    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public JobResponse createJob(CreateJobRequest request, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        
        Job job = Job.builder()
                .company(company)
                .postedBy(user)
                .title(request.getTitle())
                .description(request.getDescription())
                .requirements(request.getRequirements())
                .responsibilities(request.getResponsibilities())
                .benefits(request.getBenefits())
                .jobType(Job.JobType.valueOf(request.getJobType()))
                .industry(request.getIndustry())
                .category(request.getCategory())
                .location(request.getLocation())
                .postalCode(request.getPostalCode())
                .salaryMin(request.getSalaryMin())
                .salaryMax(request.getSalaryMax())
                .salaryCurrency(request.getSalaryCurrency())
                .salaryPeriod(request.getSalaryPeriod() != null ? 
                        Job.SalaryPeriod.valueOf(request.getSalaryPeriod()) : null)
                .workPermitSponsorship(request.getWorkPermitSponsorship())
                .requiredWorkPermitTypes(arrayToString(request.getRequiredWorkPermitTypes()))
                .experienceRequired(request.getExperienceRequired())
                .educationLevel(request.getEducationLevel())
                .positionsAvailable(request.getPositionsAvailable())
                .applicationDeadline(request.getApplicationDeadline())
                .status(Job.JobStatus.DRAFT)
                .isFeatured(request.getIsFeatured())
                .isUrgent(request.getIsUrgent())
                .viewsCount(0)
                .applicationsCount(0)
                .build();
        
        Job savedJob = jobRepository.save(job);
        log.info("Job created: {} by user: {}", savedJob.getTitle(), user.getEmail());
        
        return mapToResponse(savedJob);
    }
    
    @Transactional
    public JobResponse updateJob(UUID jobId, CreateJobRequest request, UUID userId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        
        // Check if user has permission to update
        if (!job.getPostedBy().getId().equals(userId)) {
            throw new BadRequestException("You don't have permission to update this job");
        }
        
        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setRequirements(request.getRequirements());
        job.setResponsibilities(request.getResponsibilities());
        job.setBenefits(request.getBenefits());
        job.setJobType(Job.JobType.valueOf(request.getJobType()));
        job.setIndustry(request.getIndustry());
        job.setCategory(request.getCategory());
        job.setLocation(request.getLocation());
        job.setPostalCode(request.getPostalCode());
        job.setSalaryMin(request.getSalaryMin());
        job.setSalaryMax(request.getSalaryMax());
        job.setSalaryCurrency(request.getSalaryCurrency());
        job.setSalaryPeriod(request.getSalaryPeriod() != null ? 
                Job.SalaryPeriod.valueOf(request.getSalaryPeriod()) : null);
        job.setWorkPermitSponsorship(request.getWorkPermitSponsorship());
        job.setRequiredWorkPermitTypes(arrayToString(request.getRequiredWorkPermitTypes()));
        job.setExperienceRequired(request.getExperienceRequired());
        job.setEducationLevel(request.getEducationLevel());
        job.setPositionsAvailable(request.getPositionsAvailable());
        job.setApplicationDeadline(request.getApplicationDeadline());
        job.setIsFeatured(request.getIsFeatured());
        job.setIsUrgent(request.getIsUrgent());
        
        Job updatedJob = jobRepository.save(job);
        log.info("Job updated: {}", updatedJob.getTitle());
        
        return mapToResponse(updatedJob);
    }
    
    @Transactional
    public JobResponse publishJob(UUID jobId, UUID userId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        
        if (!job.getPostedBy().getId().equals(userId)) {
            throw new BadRequestException("You don't have permission to publish this job");
        }
        
        job.setStatus(Job.JobStatus.ACTIVE);
        job.setPublishedAt(LocalDateTime.now());
        job.setExpiresAt(LocalDateTime.now().plusDays(30)); // Default 30 days
        
        Job publishedJob = jobRepository.save(job);
        log.info("Job published: {}", publishedJob.getTitle());
        
        return mapToResponse(publishedJob);
    }
    
    @Transactional(readOnly = true)
    public JobResponse getJobById(UUID jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        
        return mapToResponse(job);
    }
    
    @Transactional
    public JobResponse getJobByIdAndIncrementView(UUID jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        
        job.incrementViewCount();
        jobRepository.save(job);
        
        return mapToResponse(job);
    }
    
    @Transactional(readOnly = true)
    public Page<JobResponse> searchJobs(String keyword, String location, String jobType, 
                                        int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("publishedAt").descending());
        
        Page<Job> jobs;
        if (keyword != null && !keyword.isEmpty()) {
            jobs = jobRepository.searchByKeyword(keyword, Job.JobStatus.ACTIVE, pageable);
        } else if (location != null && !location.isEmpty()) {
            jobs = jobRepository.findActiveJobsByLocation(location, pageable);
        } else {
            jobs = jobRepository.findByStatus(Job.JobStatus.ACTIVE, pageable);
        }
        
        return jobs.map(this::mapToResponse);
    }
    
    @Transactional(readOnly = true)
    public Page<JobResponse> getFeaturedJobs(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return jobRepository.findFeaturedJobs(pageable).map(this::mapToResponse);
    }
    
    @Transactional(readOnly = true)
    public Page<JobResponse> getJobsByCompany(UUID companyId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("publishedAt").descending());
        return jobRepository.findByCompanyId(companyId, pageable).map(this::mapToResponse);
    }
    
    @Transactional
    public void deleteJob(UUID jobId, UUID userId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        
        if (!job.getPostedBy().getId().equals(userId)) {
            throw new BadRequestException("You don't have permission to delete this job");
        }
        
        jobRepository.delete(job);
        log.info("Job deleted: {}", job.getTitle());
    }
    
    private JobResponse mapToResponse(Job job) {
        return JobResponse.builder()
                .id(job.getId())
                .title(job.getTitle())
                .slug(job.getSlug())
                .description(job.getDescription())
                .requirements(job.getRequirements())
                .responsibilities(job.getResponsibilities())
                .benefits(job.getBenefits())
                .jobType(job.getJobType() != null ? job.getJobType().name() : null)
                .industry(job.getIndustry())
                .category(job.getCategory())
                .location(job.getLocation())
                .postalCode(job.getPostalCode())
                .salaryMin(job.getSalaryMin())
                .salaryMax(job.getSalaryMax())
                .salaryCurrency(job.getSalaryCurrency())
                .salaryPeriod(job.getSalaryPeriod() != null ? job.getSalaryPeriod().name() : null)
                .workPermitSponsorship(job.getWorkPermitSponsorship())
                .requiredWorkPermitTypes(stringToArray(job.getRequiredWorkPermitTypes()))
                .experienceRequired(job.getExperienceRequired())
                .educationLevel(job.getEducationLevel())
                .positionsAvailable(job.getPositionsAvailable())
                .applicationDeadline(job.getApplicationDeadline())
                .status(job.getStatus() != null ? job.getStatus().name() : null)
                .isFeatured(job.getIsFeatured())
                .isUrgent(job.getIsUrgent())
                .viewsCount(job.getViewsCount())
                .applicationsCount(job.getApplicationsCount())
                .createdAt(job.getCreatedAt())
                .publishedAt(job.getPublishedAt())
                .expiresAt(job.getExpiresAt())
                .companyId(job.getCompany().getId())
                .companyName(job.getCompany().getName())
                .companyLogo(job.getCompany().getLogoUrl())
                .companyIndustry(job.getCompany().getIndustry())
                .build();
    }

    // Helper methods for converting between String[] and String (comma-separated)
    private String arrayToString(String[] array) {
        if (array == null || array.length == 0) {
            return null;
        }
        return String.join(",", array);
    }

    private String[] stringToArray(String str) {
        if (str == null || str.trim().isEmpty()) {
            return new String[0];
        }
        return str.split(",");
    }
}

