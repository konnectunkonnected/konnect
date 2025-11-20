package sg.konnect.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import sg.konnect.dto.application.ApplicationResponse;
import sg.konnect.dto.application.CreateApplicationRequest;
import sg.konnect.entity.*;
import sg.konnect.exception.BadRequestException;
import sg.konnect.exception.ResourceNotFoundException;
import sg.konnect.repository.ApplicationRepository;
import sg.konnect.repository.JobRepository;
import sg.konnect.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ApplicationService Tests")
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private JobRepository jobRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ApplicationService applicationService;

    private User jobSeeker;
    private User employer;
    private Company company;
    private Job job;
    private Application application;
    private CreateApplicationRequest createRequest;
    private UUID jobSeekerId;
    private UUID employerId;
    private UUID jobId;
    private UUID applicationId;

    @BeforeEach
    void setUp() {
        jobSeekerId = UUID.randomUUID();
        employerId = UUID.randomUUID();
        jobId = UUID.randomUUID();
        applicationId = UUID.randomUUID();

        // Setup job seeker
        jobSeeker = User.builder()
                .id(jobSeekerId)
                .email("jobseeker@test.com")
                .firstName("John")
                .lastName("Doe")
                .userType(User.UserType.JOB_SEEKER)
                .isActive(true)
                .build();

        JobSeekerProfile profile = new JobSeekerProfile();
        profile.setUser(jobSeeker);
        profile.setExpectedSalaryMin(new BigDecimal("4000"));
        profile.setExpectedSalaryMax(new BigDecimal("6000"));
        jobSeeker.setJobSeekerProfile(profile);

        // Setup employer
        employer = User.builder()
                .id(employerId)
                .email("employer@test.com")
                .firstName("Jane")
                .lastName("Smith")
                .userType(User.UserType.EMPLOYER)
                .isActive(true)
                .build();

        // Setup company
        company = new Company();
        company.setId(UUID.randomUUID());
        company.setName("Test Company");
        company.setIndustry("Technology");

        // Setup job
        job = Job.builder()
                .id(jobId)
                .title("Software Engineer")
                .description("Great opportunity")
                .company(company)
                .postedBy(employer)
                .status(Job.JobStatus.ACTIVE)
                .salaryMin(new BigDecimal("5000"))
                .salaryMax(new BigDecimal("8000"))
                .applicationsCount(0)
                .build();

        // Setup application
        application = Application.builder()
                .id(applicationId)
                .job(job)
                .jobSeeker(jobSeeker)
                .status(Application.ApplicationStatus.SUBMITTED)
                .coverLetter("I am interested in this position")
                .expectedSalary(new BigDecimal("6000"))
                .availableFrom(LocalDate.now().plusDays(30))
                .createdAt(LocalDateTime.now())
                .build();

        // Setup create request
        createRequest = new CreateApplicationRequest();
        createRequest.setJobId(jobId);
        createRequest.setCoverLetter("I am interested in this position");
        createRequest.setExpectedSalary(new BigDecimal("6000"));
        createRequest.setAvailableFrom(LocalDate.now().plusDays(30));
    }

    @Nested
    @DisplayName("Create Application Tests")
    class CreateApplicationTests {

        @Test
        @DisplayName("Should create application successfully")
        void createApplication_Success() {
            // Arrange
            when(userRepository.findById(jobSeekerId)).thenReturn(Optional.of(jobSeeker));
            when(jobRepository.findById(jobId)).thenReturn(Optional.of(job));
            when(applicationRepository.existsByJobIdAndJobSeekerId(jobId, jobSeekerId))
                    .thenReturn(false);
            when(applicationRepository.save(any(Application.class))).thenReturn(application);
            when(jobRepository.save(any(Job.class))).thenReturn(job);

            // Act
            ApplicationResponse response = applicationService.createApplication(createRequest, jobSeekerId);

            // Assert
            assertNotNull(response);
            assertEquals(application.getId(), response.getId());
            assertEquals(Application.ApplicationStatus.SUBMITTED, response.getStatus());
            
            verify(userRepository).findById(jobSeekerId);
            verify(jobRepository).findById(jobId);
            verify(applicationRepository).existsByJobIdAndJobSeekerId(jobId, jobSeekerId);
            verify(applicationRepository).save(any(Application.class));
            verify(jobRepository).save(any(Job.class));
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void createApplication_UserNotFound_ThrowsException() {
            // Arrange
            when(userRepository.findById(jobSeekerId)).thenReturn(Optional.empty());

            // Act & Assert
            ResourceNotFoundException exception = assertThrows(
                    ResourceNotFoundException.class,
                    () -> applicationService.createApplication(createRequest, jobSeekerId)
            );

            assertEquals("User not found", exception.getMessage());
            verify(jobRepository, never()).findById(any());
            verify(applicationRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when job not found")
        void createApplication_JobNotFound_ThrowsException() {
            // Arrange
            when(userRepository.findById(jobSeekerId)).thenReturn(Optional.of(jobSeeker));
            when(jobRepository.findById(jobId)).thenReturn(Optional.empty());

            // Act & Assert
            ResourceNotFoundException exception = assertThrows(
                    ResourceNotFoundException.class,
                    () -> applicationService.createApplication(createRequest, jobSeekerId)
            );

            assertEquals("Job not found", exception.getMessage());
            verify(applicationRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when job is not active")
        void createApplication_JobNotActive_ThrowsException() {
            // Arrange
            job.setStatus(Job.JobStatus.CLOSED);
            when(userRepository.findById(jobSeekerId)).thenReturn(Optional.of(jobSeeker));
            when(jobRepository.findById(jobId)).thenReturn(Optional.of(job));

            // Act & Assert
            BadRequestException exception = assertThrows(
                    BadRequestException.class,
                    () -> applicationService.createApplication(createRequest, jobSeekerId)
            );

            assertTrue(exception.getMessage().contains("not accepting applications"));
            verify(applicationRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when user is not job seeker")
        void createApplication_UserNotJobSeeker_ThrowsException() {
            // Arrange
            jobSeeker.setUserType(User.UserType.EMPLOYER);
            when(userRepository.findById(jobSeekerId)).thenReturn(Optional.of(jobSeeker));
            when(jobRepository.findById(jobId)).thenReturn(Optional.of(job));

            // Act & Assert
            BadRequestException exception = assertThrows(
                    BadRequestException.class,
                    () -> applicationService.createApplication(createRequest, jobSeekerId)
            );

            assertTrue(exception.getMessage().contains("Only job seekers"));
            verify(applicationRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when already applied")
        void createApplication_AlreadyApplied_ThrowsException() {
            // Arrange
            when(userRepository.findById(jobSeekerId)).thenReturn(Optional.of(jobSeeker));
            when(jobRepository.findById(jobId)).thenReturn(Optional.of(job));
            when(applicationRepository.existsByJobIdAndJobSeekerId(jobId, jobSeekerId))
                    .thenReturn(true);

            // Act & Assert
            BadRequestException exception = assertThrows(
                    BadRequestException.class,
                    () -> applicationService.createApplication(createRequest, jobSeekerId)
            );

            assertTrue(exception.getMessage().contains("already applied"));
            verify(applicationRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Get Application Tests")
    class GetApplicationTests {

        @Test
        @DisplayName("Should get my applications successfully")
        void getMyApplications_Success() {
            // Arrange
            List<Application> applications = Arrays.asList(application);
            Page<Application> page = new PageImpl<>(applications);
            
            when(applicationRepository.findByJobSeekerIdOrderByCreatedAtDesc(
                    eq(jobSeekerId), any(Pageable.class))).thenReturn(page);

            // Act
            Page<ApplicationResponse> response = applicationService.getMyApplications(jobSeekerId, 0, 20);

            // Assert
            assertNotNull(response);
            assertEquals(1, response.getTotalElements());
            assertEquals(application.getId(), response.getContent().get(0).getId());
            verify(applicationRepository).findByJobSeekerIdOrderByCreatedAtDesc(eq(jobSeekerId), any(Pageable.class));
        }

        @Test
        @DisplayName("Should get applications for job successfully")
        void getApplicationsForJob_Success() {
            // Arrange
            List<Application> applications = Arrays.asList(application);
            Page<Application> page = new PageImpl<>(applications);
            
            when(jobRepository.findById(jobId)).thenReturn(Optional.of(job));
            when(applicationRepository.findByJobIdOrderByCreatedAtDesc(
                    eq(jobId), any(Pageable.class))).thenReturn(page);

            // Act
            Page<ApplicationResponse> response = applicationService.getApplicationsForJob(
                    jobId, employerId, 0, 20);

            // Assert
            assertNotNull(response);
            assertEquals(1, response.getTotalElements());
            verify(jobRepository).findById(jobId);
            verify(applicationRepository).findByJobIdOrderByCreatedAtDesc(eq(jobId), any(Pageable.class));
        }

        @Test
        @DisplayName("Should throw exception when job not found for applications")
        void getApplicationsForJob_JobNotFound_ThrowsException() {
            // Arrange
            when(jobRepository.findById(jobId)).thenReturn(Optional.empty());

            // Act & Assert
            ResourceNotFoundException exception = assertThrows(
                    ResourceNotFoundException.class,
                    () -> applicationService.getApplicationsForJob(jobId, employerId, 0, 20)
            );

            assertEquals("Job not found", exception.getMessage());
            verify(applicationRepository, never()).findByJobIdOrderByCreatedAtDesc(any(), any());
        }

        @Test
        @DisplayName("Should throw exception when user not authorized to view applications")
        void getApplicationsForJob_NotAuthorized_ThrowsException() {
            // Arrange
            UUID otherUserId = UUID.randomUUID();
            when(jobRepository.findById(jobId)).thenReturn(Optional.of(job));

            // Act & Assert
            BadRequestException exception = assertThrows(
                    BadRequestException.class,
                    () -> applicationService.getApplicationsForJob(jobId, otherUserId, 0, 20)
            );

            assertTrue(exception.getMessage().contains("not authorized"));
            verify(applicationRepository, never()).findByJobIdOrderByCreatedAtDesc(any(), any());
        }
    }

    @Nested
    @DisplayName("Update Application Status Tests")
    class UpdateApplicationStatusTests {

        @Test
        @DisplayName("Should update application status successfully")
        void updateApplicationStatus_Success() {
            // Arrange
            Application.ApplicationStatus newStatus = Application.ApplicationStatus.SHORTLISTED;
            when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(application));
            when(applicationRepository.save(any(Application.class))).thenReturn(application);

            // Act
            ApplicationResponse response = applicationService.updateApplicationStatus(
                    applicationId, newStatus.name(), employerId);

            // Assert
            assertNotNull(response);
            verify(applicationRepository).findById(applicationId);
            verify(applicationRepository).save(any(Application.class));
        }

        @Test
        @DisplayName("Should throw exception when application not found")
        void updateApplicationStatus_NotFound_ThrowsException() {
            // Arrange
            when(applicationRepository.findById(applicationId)).thenReturn(Optional.empty());

            // Act & Assert
            ResourceNotFoundException exception = assertThrows(
                    ResourceNotFoundException.class,
                    () -> applicationService.updateApplicationStatus(
                            applicationId, "SHORTLISTED", employerId)
            );

            assertEquals("Application not found", exception.getMessage());
            verify(applicationRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when not authorized to update status")
        void updateApplicationStatus_NotAuthorized_ThrowsException() {
            // Arrange
            UUID otherUserId = UUID.randomUUID();
            when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(application));

            // Act & Assert
            BadRequestException exception = assertThrows(
                    BadRequestException.class,
                    () -> applicationService.updateApplicationStatus(
                            applicationId, "SHORTLISTED", otherUserId)
            );

            assertTrue(exception.getMessage().contains("not authorized"));
            verify(applicationRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Withdraw Application Tests")
    class WithdrawApplicationTests {

        @Test
        @DisplayName("Should withdraw application successfully")
        void withdrawApplication_Success() {
            // Arrange
            when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(application));
            when(applicationRepository.save(any(Application.class))).thenReturn(application);
            when(jobRepository.save(any(Job.class))).thenReturn(job);

            // Act
            applicationService.withdrawApplication(applicationId, jobSeekerId);

            // Assert
            verify(applicationRepository).findById(applicationId);
            verify(applicationRepository).save(any(Application.class));
            verify(jobRepository).save(any(Job.class));
        }

        @Test
        @DisplayName("Should throw exception when application not found for withdrawal")
        void withdrawApplication_NotFound_ThrowsException() {
            // Arrange
            when(applicationRepository.findById(applicationId)).thenReturn(Optional.empty());

            // Act & Assert
            ResourceNotFoundException exception = assertThrows(
                    ResourceNotFoundException.class,
                    () -> applicationService.withdrawApplication(applicationId, jobSeekerId)
            );

            assertEquals("Application not found", exception.getMessage());
            verify(applicationRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when not authorized to withdraw")
        void withdrawApplication_NotAuthorized_ThrowsException() {
            // Arrange
            UUID otherUserId = UUID.randomUUID();
            when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(application));

            // Act & Assert
            BadRequestException exception = assertThrows(
                    BadRequestException.class,
                    () -> applicationService.withdrawApplication(applicationId, otherUserId)
            );

            assertTrue(exception.getMessage().contains("not authorized"));
            verify(applicationRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when application already processed")
        void withdrawApplication_AlreadyProcessed_ThrowsException() {
            // Arrange
            application.setStatus(Application.ApplicationStatus.OFFERED);
            when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(application));

            // Act & Assert
            BadRequestException exception = assertThrows(
                    BadRequestException.class,
                    () -> applicationService.withdrawApplication(applicationId, jobSeekerId)
            );

            assertTrue(exception.getMessage().contains("cannot withdraw"));
            verify(applicationRepository, never()).save(any());
        }
    }
}

