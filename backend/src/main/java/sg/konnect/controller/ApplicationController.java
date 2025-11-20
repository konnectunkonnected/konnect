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
import sg.konnect.dto.application.ApplicationResponse;
import sg.konnect.dto.application.CreateApplicationRequest;
import sg.konnect.security.UserPrincipal;
import sg.konnect.service.ApplicationService;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Applications", description = "Job application management endpoints")
public class ApplicationController {
    
    private final ApplicationService applicationService;
    
    @PostMapping
    @Operation(summary = "Apply for a job")
    public ResponseEntity<ApplicationResponse> createApplication(
            @Valid @RequestBody CreateApplicationRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        ApplicationResponse response = applicationService.createApplication(request, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{applicationId}")
    @Operation(summary = "Get application by ID")
    public ResponseEntity<ApplicationResponse> getApplicationById(
            @PathVariable UUID applicationId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        ApplicationResponse response = applicationService.getApplicationById(applicationId, currentUser.getId());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/my-applications")
    @Operation(summary = "Get my applications")
    public ResponseEntity<Page<ApplicationResponse>> getMyApplications(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<ApplicationResponse> applications = applicationService.getMyApplications(
                currentUser.getId(), page, size);
        return ResponseEntity.ok(applications);
    }
    
    @GetMapping("/job/{jobId}")
    @Operation(summary = "Get applications for a job (employer only)")
    public ResponseEntity<Page<ApplicationResponse>> getApplicationsForJob(
            @PathVariable UUID jobId,
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<ApplicationResponse> applications = applicationService.getApplicationsForJob(
                jobId, currentUser.getId(), page, size);
        return ResponseEntity.ok(applications);
    }
    
    @PatchMapping("/{applicationId}/status")
    @Operation(summary = "Update application status (employer only)")
    public ResponseEntity<ApplicationResponse> updateApplicationStatus(
            @PathVariable UUID applicationId,
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        String status = request.get("status");
        ApplicationResponse response = applicationService.updateApplicationStatus(
                applicationId, status, currentUser.getId());
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{applicationId}/withdraw")
    @Operation(summary = "Withdraw application")
    public ResponseEntity<ApplicationResponse> withdrawApplication(
            @PathVariable UUID applicationId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        ApplicationResponse response = applicationService.withdrawApplication(
                applicationId, currentUser.getId());
        return ResponseEntity.ok(response);
    }
}

