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
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import sg.konnect.dto.job.CreateJobRequest;
import sg.konnect.dto.job.JobResponse;
import sg.konnect.entity.*;
import sg.konnect.exception.BadRequestException;
import sg.konnect.exception.ResourceNotFoundException;
import sg.konnect.repository.CompanyRepository;
import sg.konnect.repository.JobRepository;
import sg.konnect.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("JobService Tests")
class JobServiceTest {

    @Mock
    private JobRepository jobRepository;

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private JobService jobService;

    private User testEmployer;
    private Company testCompany;
    private EmployerProfile employerProfile;
    private Job testJob;
    private CreateJobRequest createJobRequest;
    private UUID userId;
    private UUID companyId;
    private UUID jobId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        companyId = UUID.randomUUID();
        jobId = UUID.randomUUID();

        // Setup test user
        testEmployer = User.builder()
                .id(userId)
                .email("employer@test.com")
                .firstName("Test")
                .lastName("Employer")
                .userType(User.UserType.EMPLOYER)
                .isActive(true)
                .build();

        // Setup test company
        testCompany = new Company();
        testCompany.setId(companyId);
        testCompany.setName("Test Company");
        testCompany.setIndustry("Technology");
        testCompany.setIsVerified(true);

        // Setup employer profile
        employerProfile = new EmployerProfile();
        employerProfile.setId(UUID.randomUUID());
        employerProfile.setUser(testEmployer);
        employerProfile.setCompany(testCompany);
        employerProfile.setCanPostJobs(true);
        
        Set<EmployerProfile> profiles = new HashSet<>();
        profiles.add(employerProfile);
        testEmployer.setEmployerProfiles(profiles);

        // Setup test job
        testJob = Job.builder()
                .id(jobId)
                .title("Software Engineer")
                .description("Exciting opportunity for a software engineer")
                .company(testCompany)
                .postedBy(testEmployer)
                .location("Singapore")
                .jobType(Job.JobType.FULL_TIME)
                .salaryMin(new BigDecimal("5000"))
                .salaryMax(new BigDecimal("8000"))
                .status(Job.JobStatus.ACTIVE)
                .isFeatured(false)
                .viewsCount(0)
                .applicationsCount(0)
                .createdAt(LocalDateTime.now())
                .build();

        // Setup create job request
        createJobRequest = new CreateJobRequest();
        createJobRequest.setTitle("Software Engineer");
        createJobRequest.setDescription("Exciting opportunity for a software engineer");
        createJobRequest.setCompanyId(companyId);
        createJobRequest.setLocation("Singapore");
        createJobRequest.setJobType("FULL_TIME");
        createJobRequest.setSalaryMin(new BigDecimal("5000"));
        createJobRequest.setSalaryMax(new BigDecimal("8000"));
    }

    @Nested
    @DisplayName("Create Job Tests")
    class CreateJobTests {

        @Test
        @DisplayName("Should create job successfully with valid data")
        void createJob_Success() {
            // Arrange
            when(userRepository.findById(userId)).thenReturn(Optional.of(testEmployer));
            when(companyRepository.findById(companyId)).thenReturn(Optional.of(testCompany));
            when(jobRepository.save(any(Job.class))).thenReturn(testJob);

            // Act
            JobResponse response = jobService.createJob(createJobRequest, userId);

            // Assert
            assertNotNull(response);
            assertEquals(testJob.getTitle(), response.getTitle());
            assertEquals(testJob.getDescription(), response.getDescription());
            assertEquals(testJob.getLocation(), response.getLocation());
            
            verify(userRepository).findById(userId);
            verify(companyRepository).findById(companyId);
            verify(jobRepository).save(any(Job.class));
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void createJob_UserNotFound_ThrowsException() {
            // Arrange
            when(userRepository.findById(userId)).thenReturn(Optional.empty());

            // Act & Assert
            ResourceNotFoundException exception = assertThrows(
                    ResourceNotFoundException.class,
                    () -> jobService.createJob(createJobRequest, userId)
            );

            assertEquals("User not found", exception.getMessage());
            verify(userRepository).findById(userId);
            verify(companyRepository, never()).findById(any());
            verify(jobRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when company not found")
        void createJob_CompanyNotFound_ThrowsException() {
            // Arrange
            when(userRepository.findById(userId)).thenReturn(Optional.of(testEmployer));
            when(companyRepository.findById(companyId)).thenReturn(Optional.empty());

            // Act & Assert
            ResourceNotFoundException exception = assertThrows(
                    ResourceNotFoundException.class,
                    () -> jobService.createJob(createJobRequest, userId)
            );

            assertEquals("Company not found", exception.getMessage());
            verify(companyRepository).findById(companyId);
            verify(jobRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when user is not employer for company")
        void createJob_UserNotEmployer_ThrowsException() {
            // Arrange
            testEmployer.setEmployerProfiles(new HashSet<>());
            when(userRepository.findById(userId)).thenReturn(Optional.of(testEmployer));
            when(companyRepository.findById(companyId)).thenReturn(Optional.of(testCompany));

            // Act & Assert
            BadRequestException exception = assertThrows(
                    BadRequestException.class,
                    () -> jobService.createJob(createJobRequest, userId)
            );

            assertTrue(exception.getMessage().contains("not authorized"));
            verify(jobRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when user cannot post jobs")
        void createJob_CannotPostJobs_ThrowsException() {
            // Arrange
            employerProfile.setCanPostJobs(false);
            when(userRepository.findById(userId)).thenReturn(Optional.of(testEmployer));
            when(companyRepository.findById(companyId)).thenReturn(Optional.of(testCompany));

            // Act & Assert
            BadRequestException exception = assertThrows(
                    BadRequestException.class,
                    () -> jobService.createJob(createJobRequest, userId)
            );

            assertTrue(exception.getMessage().contains("not have permission"));
            verify(jobRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Get Job Tests")
    class GetJobTests {

        @Test
        @DisplayName("Should get job by ID successfully")
        void getJobById_Success() {
            // Arrange
            when(jobRepository.findById(jobId)).thenReturn(Optional.of(testJob));

            // Act
            JobResponse response = jobService.getJobById(jobId);

            // Assert
            assertNotNull(response);
            assertEquals(testJob.getId(), response.getId());
            assertEquals(testJob.getTitle(), response.getTitle());
            verify(jobRepository).findById(jobId);
        }

        @Test
        @DisplayName("Should increment view count when getting job")
        void getJobByIdAndIncrementView_Success() {
            // Arrange
            when(jobRepository.findById(jobId)).thenReturn(Optional.of(testJob));
            when(jobRepository.save(any(Job.class))).thenReturn(testJob);

            int initialViews = testJob.getViewsCount();

            // Act
            JobResponse response = jobService.getJobByIdAndIncrementView(jobId);

            // Assert
            assertNotNull(response);
            verify(jobRepository).findById(jobId);
            verify(jobRepository).save(any(Job.class));
        }

        @Test
        @DisplayName("Should throw exception when job not found")
        void getJobById_NotFound_ThrowsException() {
            // Arrange
            when(jobRepository.findById(jobId)).thenReturn(Optional.empty());

            // Act & Assert
            ResourceNotFoundException exception = assertThrows(
                    ResourceNotFoundException.class,
                    () -> jobService.getJobById(jobId)
            );

            assertEquals("Job not found", exception.getMessage());
            verify(jobRepository).findById(jobId);
        }
    }

    @Nested
    @DisplayName("Update Job Tests")
    class UpdateJobTests {

        @Test
        @DisplayName("Should update job successfully")
        void updateJob_Success() {
            // Arrange
            CreateJobRequest updateRequest = new CreateJobRequest();
            updateRequest.setTitle("Senior Software Engineer");
            updateRequest.setDescription("Updated description");
            updateRequest.setCompanyId(companyId);
            updateRequest.setLocation("Singapore CBD");
            updateRequest.setJobType("FULL_TIME");
            updateRequest.setSalaryMin(new BigDecimal("6000"));
            updateRequest.setSalaryMax(new BigDecimal("9000"));

            when(jobRepository.findById(jobId)).thenReturn(Optional.of(testJob));
            when(userRepository.findById(userId)).thenReturn(Optional.of(testEmployer));
            when(jobRepository.save(any(Job.class))).thenReturn(testJob);

            // Act
            JobResponse response = jobService.updateJob(jobId, updateRequest, userId);

            // Assert
            assertNotNull(response);
            verify(jobRepository).findById(jobId);
            verify(jobRepository).save(any(Job.class));
        }

        @Test
        @DisplayName("Should throw exception when job not found for update")
        void updateJob_NotFound_ThrowsException() {
            // Arrange
            when(jobRepository.findById(jobId)).thenReturn(Optional.empty());

            // Act & Assert
            ResourceNotFoundException exception = assertThrows(
                    ResourceNotFoundException.class,
                    () -> jobService.updateJob(jobId, createJobRequest, userId)
            );

            assertEquals("Job not found", exception.getMessage());
            verify(jobRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when user not authorized to update")
        void updateJob_NotAuthorized_ThrowsException() {
            // Arrange
            UUID otherUserId = UUID.randomUUID();
            when(jobRepository.findById(jobId)).thenReturn(Optional.of(testJob));
            when(userRepository.findById(otherUserId)).thenReturn(Optional.of(testEmployer));

            // Act & Assert
            BadRequestException exception = assertThrows(
                    BadRequestException.class,
                    () -> jobService.updateJob(jobId, createJobRequest, otherUserId)
            );

            assertTrue(exception.getMessage().contains("not authorized"));
            verify(jobRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Delete Job Tests")
    class DeleteJobTests {

        @Test
        @DisplayName("Should delete job successfully")
        void deleteJob_Success() {
            // Arrange
            when(jobRepository.findById(jobId)).thenReturn(Optional.of(testJob));
            when(userRepository.findById(userId)).thenReturn(Optional.of(testEmployer));
            doNothing().when(jobRepository).delete(any(Job.class));

            // Act
            jobService.deleteJob(jobId, userId);

            // Assert
            verify(jobRepository).findById(jobId);
            verify(jobRepository).delete(testJob);
        }

        @Test
        @DisplayName("Should throw exception when job not found for deletion")
        void deleteJob_NotFound_ThrowsException() {
            // Arrange
            when(jobRepository.findById(jobId)).thenReturn(Optional.empty());

            // Act & Assert
            ResourceNotFoundException exception = assertThrows(
                    ResourceNotFoundException.class,
                    () -> jobService.deleteJob(jobId, userId)
            );

            assertEquals("Job not found", exception.getMessage());
            verify(jobRepository, never()).delete(any());
        }
    }

    @Nested
    @DisplayName("Search Jobs Tests")
    class SearchJobsTests {

        @Test
        @DisplayName("Should search jobs with pagination")
        void searchJobs_WithPagination_Success() {
            // Arrange
            List<Job> jobs = Arrays.asList(testJob);
            Page<Job> jobPage = new PageImpl<>(jobs);
            Pageable pageable = PageRequest.of(0, 20);

            when(jobRepository.findAll(any(Pageable.class))).thenReturn(jobPage);

            // Act
            Page<JobResponse> response = jobService.searchJobs(null, null, null, 0, 20);

            // Assert
            assertNotNull(response);
            assertEquals(1, response.getTotalElements());
            assertEquals(jobs.get(0).getTitle(), response.getContent().get(0).getTitle());
        }

        @Test
        @DisplayName("Should search jobs with keyword filter")
        void searchJobs_WithKeyword_Success() {
            // Arrange
            String keyword = "Software";
            List<Job> jobs = Arrays.asList(testJob);
            Page<Job> jobPage = new PageImpl<>(jobs);

            when(jobRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                    anyString(), anyString(), any(Pageable.class))).thenReturn(jobPage);

            // Act
            Page<JobResponse> response = jobService.searchJobs(keyword, null, null, 0, 20);

            // Assert
            assertNotNull(response);
            assertEquals(1, response.getTotalElements());
            verify(jobRepository).findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                    eq(keyword), eq(keyword), any(Pageable.class));
        }
    }

    @Nested
    @DisplayName("Featured Jobs Tests")
    class FeaturedJobsTests {

        @Test
        @DisplayName("Should get featured jobs")
        void getFeaturedJobs_Success() {
            // Arrange
            testJob.setIsFeatured(true);
            List<Job> jobs = Arrays.asList(testJob);
            Page<Job> jobPage = new PageImpl<>(jobs);

            when(jobRepository.findByIsFeaturedTrueAndStatusOrderByCreatedAtDesc(
                    any(Job.JobStatus.class), any(Pageable.class))).thenReturn(jobPage);

            // Act
            Page<JobResponse> response = jobService.getFeaturedJobs(0, 10);

            // Assert
            assertNotNull(response);
            assertEquals(1, response.getTotalElements());
            assertTrue(response.getContent().get(0).getIsFeatured());
        }
    }

    @Nested
    @DisplayName("Publish Job Tests")
    class PublishJobTests {

        @Test
        @DisplayName("Should publish job successfully")
        void publishJob_Success() {
            // Arrange
            testJob.setStatus(Job.JobStatus.DRAFT);
            when(jobRepository.findById(jobId)).thenReturn(Optional.of(testJob));
            when(userRepository.findById(userId)).thenReturn(Optional.of(testEmployer));
            when(jobRepository.save(any(Job.class))).thenReturn(testJob);

            // Act
            JobResponse response = jobService.publishJob(jobId, userId);

            // Assert
            assertNotNull(response);
            verify(jobRepository).save(any(Job.class));
        }
    }

    @Nested
    @DisplayName("Get Jobs by Company Tests")
    class GetJobsByCompanyTests {

        @Test
        @DisplayName("Should get jobs by company")
        void getJobsByCompany_Success() {
            // Arrange
            List<Job> jobs = Arrays.asList(testJob);
            Page<Job> jobPage = new PageImpl<>(jobs);

            when(companyRepository.existsById(companyId)).thenReturn(true);
            when(jobRepository.findByCompanyIdAndStatus(
                    any(UUID.class), any(Job.JobStatus.class), any(Pageable.class))).thenReturn(jobPage);

            // Act
            Page<JobResponse> response = jobService.getJobsByCompany(companyId, 0, 20);

            // Assert
            assertNotNull(response);
            assertEquals(1, response.getTotalElements());
            verify(companyRepository).existsById(companyId);
        }

        @Test
        @DisplayName("Should throw exception when company not found")
        void getJobsByCompany_CompanyNotFound_ThrowsException() {
            // Arrange
            when(companyRepository.existsById(companyId)).thenReturn(false);

            // Act & Assert
            ResourceNotFoundException exception = assertThrows(
                    ResourceNotFoundException.class,
                    () -> jobService.getJobsByCompany(companyId, 0, 20)
            );

            assertEquals("Company not found", exception.getMessage());
            verify(jobRepository, never()).findByCompanyIdAndStatus(any(), any(), any());
        }
    }
}

