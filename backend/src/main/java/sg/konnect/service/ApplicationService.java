package sg.konnect.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sg.konnect.dto.application.ApplicationResponse;
import sg.konnect.dto.application.CreateApplicationRequest;
import sg.konnect.entity.Application;
import sg.konnect.entity.Job;
import sg.konnect.entity.User;
import sg.konnect.exception.BadRequestException;
import sg.konnect.exception.ResourceNotFoundException;
import sg.konnect.repository.ApplicationRepository;
import sg.konnect.repository.JobRepository;
import sg.konnect.repository.UserRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApplicationService {
    
    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public ApplicationResponse createApplication(CreateApplicationRequest request, UUID userId) {
        User jobSeeker = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Job job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        
        // Check if already applied
        if (applicationRepository.existsByJobIdAndJobSeekerId(request.getJobId(), userId)) {
            throw new BadRequestException("You have already applied to this job");
        }
        
        // Check if job is active
        if (job.getStatus() != Job.JobStatus.ACTIVE) {
            throw new BadRequestException("This job is not accepting applications");
        }
        
        Application application = Application.builder()
                .job(job)
                .jobSeeker(jobSeeker)
                .status(Application.ApplicationStatus.SUBMITTED)
                .coverLetter(request.getCoverLetter())
                .resumeUrl(request.getResumeUrl())
                .expectedSalary(request.getExpectedSalary())
                .availableFrom(request.getAvailableFrom())
                .build();
        
        Application savedApplication = applicationRepository.save(application);
        
        // Increment job application count
        job.incrementApplicationCount();
        jobRepository.save(job);
        
        log.info("Application created for job: {} by user: {}", job.getTitle(), jobSeeker.getEmail());
        
        return mapToResponse(savedApplication);
    }
    
    @Transactional(readOnly = true)
    public ApplicationResponse getApplicationById(UUID applicationId, UUID userId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        
        // Check if user has permission to view
        if (!application.getJobSeeker().getId().equals(userId) && 
            !application.getJob().getPostedBy().getId().equals(userId)) {
            throw new BadRequestException("You don't have permission to view this application");
        }
        
        return mapToResponse(application);
    }
    
    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getMyApplications(UUID userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return applicationRepository.findByJobSeekerId(userId, pageable)
                .map(this::mapToResponse);
    }
    
    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getApplicationsForJob(UUID jobId, UUID userId, int page, int size) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        
        // Check if user has permission to view applications
        if (!job.getPostedBy().getId().equals(userId)) {
            throw new BadRequestException("You don't have permission to view applications for this job");
        }
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return applicationRepository.findByJobId(jobId, pageable)
                .map(this::mapToResponse);
    }
    
    @Transactional
    public ApplicationResponse updateApplicationStatus(UUID applicationId, String status, UUID userId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        
        // Check if user has permission to update
        if (!application.getJob().getPostedBy().getId().equals(userId)) {
            throw new BadRequestException("You don't have permission to update this application");
        }
        
        Application.ApplicationStatus newStatus = Application.ApplicationStatus.valueOf(status);
        application.setStatus(newStatus);
        
        if (newStatus == Application.ApplicationStatus.SHORTLISTED) {
            application.shortlist();
        } else if (newStatus == Application.ApplicationStatus.REJECTED) {
            application.reject();
        }
        
        Application updatedApplication = applicationRepository.save(application);
        log.info("Application status updated to: {} for application: {}", status, applicationId);
        
        return mapToResponse(updatedApplication);
    }
    
    @Transactional
    public ApplicationResponse withdrawApplication(UUID applicationId, UUID userId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        
        // Check if user has permission to withdraw
        if (!application.getJobSeeker().getId().equals(userId)) {
            throw new BadRequestException("You don't have permission to withdraw this application");
        }
        
        application.setStatus(Application.ApplicationStatus.WITHDRAWN);
        Application updatedApplication = applicationRepository.save(application);
        
        log.info("Application withdrawn: {}", applicationId);
        
        return mapToResponse(updatedApplication);
    }
    
    private ApplicationResponse mapToResponse(Application application) {
        return ApplicationResponse.builder()
                .id(application.getId())
                .jobId(application.getJob().getId())
                .jobTitle(application.getJob().getTitle())
                .companyName(application.getJob().getCompany().getName())
                .companyLogo(application.getJob().getCompany().getLogoUrl())
                .jobSeekerId(application.getJobSeeker().getId())
                .jobSeekerName(application.getJobSeeker().getFirstName() + " " + 
                        application.getJobSeeker().getLastName())
                .jobSeekerEmail(application.getJobSeeker().getEmail())
                .status(application.getStatus().name())
                .coverLetter(application.getCoverLetter())
                .resumeUrl(application.getResumeUrl())
                .expectedSalary(application.getExpectedSalary())
                .availableFrom(application.getAvailableFrom())
                .notes(application.getNotes())
                .viewedAt(application.getViewedAt())
                .shortlistedAt(application.getShortlistedAt())
                .rejectedAt(application.getRejectedAt())
                .createdAt(application.getCreatedAt())
                .updatedAt(application.getUpdatedAt())
                .build();
    }
}

