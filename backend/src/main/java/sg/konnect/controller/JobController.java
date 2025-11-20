package sg.konnect.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import sg.konnect.dto.job.CreateJobRequest;
import sg.konnect.dto.job.JobResponse;
import sg.konnect.security.UserPrincipal;
import sg.konnect.service.JobService;

import java.util.UUID;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@Tag(name = "Jobs", description = "Job management endpoints")
public class JobController {
    
    private final JobService jobService;
    
    @PostMapping
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Create a new job posting")
    public ResponseEntity<JobResponse> createJob(
            @Valid @RequestBody CreateJobRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        JobResponse response = jobService.createJob(request, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PutMapping("/{jobId}")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Update a job posting")
    public ResponseEntity<JobResponse> updateJob(
            @PathVariable UUID jobId,
            @Valid @RequestBody CreateJobRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        JobResponse response = jobService.updateJob(jobId, request, currentUser.getId());
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{jobId}/publish")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Publish a job posting")
    public ResponseEntity<JobResponse> publishJob(
            @PathVariable UUID jobId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        JobResponse response = jobService.publishJob(jobId, currentUser.getId());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{jobId}")
    @Operation(summary = "Get job by ID")
    public ResponseEntity<JobResponse> getJobById(@PathVariable UUID jobId) {
        JobResponse response = jobService.getJobByIdAndIncrementView(jobId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    @Operation(summary = "Search jobs")
    public ResponseEntity<Page<JobResponse>> searchJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String jobType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<JobResponse> jobs = jobService.searchJobs(keyword, location, jobType, page, size);
        return ResponseEntity.ok(jobs);
    }
    
    @GetMapping("/featured")
    @Operation(summary = "Get featured jobs")
    public ResponseEntity<Page<JobResponse>> getFeaturedJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<JobResponse> jobs = jobService.getFeaturedJobs(page, size);
        return ResponseEntity.ok(jobs);
    }
    
    @GetMapping("/company/{companyId}")
    @Operation(summary = "Get jobs by company")
    public ResponseEntity<Page<JobResponse>> getJobsByCompany(
            @PathVariable UUID companyId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<JobResponse> jobs = jobService.getJobsByCompany(companyId, page, size);
        return ResponseEntity.ok(jobs);
    }
    
    @DeleteMapping("/{jobId}")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Delete a job posting")
    public ResponseEntity<Void> deleteJob(
            @PathVariable UUID jobId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        jobService.deleteJob(jobId, currentUser.getId());
        return ResponseEntity.noContent().build();
    }
}

