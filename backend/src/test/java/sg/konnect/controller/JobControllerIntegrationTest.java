package sg.konnect.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import sg.konnect.dto.job.CreateJobRequest;
import sg.konnect.entity.Company;
import sg.konnect.entity.EmployerProfile;
import sg.konnect.entity.Role;
import sg.konnect.entity.User;
import sg.konnect.repository.CompanyRepository;
import sg.konnect.repository.EmployerProfileRepository;
import sg.konnect.repository.RoleRepository;
import sg.konnect.repository.UserRepository;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("JobController Integration Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class JobControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private EmployerProfileRepository employerProfileRepository;

    private UUID testCompanyId;
    private UUID testUserId;

    @BeforeEach
    void setUp() {
        // Create test data
        Company company = new Company();
        company.setName("Test Company");
        company.setIndustry("Technology");
        company.setIsVerified(true);
        company = companyRepository.save(company);
        testCompanyId = company.getId();

        User user = User.builder()
                .email("testemployer@test.com")
                .passwordHash("$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG") // password123
                .firstName("Test")
                .lastName("Employer")
                .userType(User.UserType.EMPLOYER)
                .isActive(true)
                .build();

        // Add roles
        Role userRole = roleRepository.findByName(Role.RoleName.ROLE_USER).orElseThrow();
        Role employerRole = roleRepository.findByName(Role.RoleName.ROLE_EMPLOYER).orElseThrow();
        Set<Role> roles = new HashSet<>();
        roles.add(userRole);
        roles.add(employerRole);
        user.setRoles(roles);

        user = userRepository.save(user);
        testUserId = user.getId();

        // Create employer profile
        EmployerProfile profile = new EmployerProfile();
        profile.setUser(user);
        profile.setCompany(company);
        profile.setCanPostJobs(true);
        employerProfileRepository.save(profile);
    }

    @Nested
    @DisplayName("Public Endpoints Tests")
    class PublicEndpointsTests {

        @Test
        @Order(1)
        @DisplayName("Should get all jobs without authentication")
        void getAllJobs_NoAuth_Success() throws Exception {
            mockMvc.perform(get("/api/jobs")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.totalElements").isNumber());
        }

        @Test
        @Order(2)
        @DisplayName("Should get featured jobs without authentication")
        void getFeaturedJobs_NoAuth_Success() throws Exception {
            mockMvc.perform(get("/api/jobs/featured")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray());
        }

        @Test
        @Order(3)
        @DisplayName("Should search jobs with keyword")
        void searchJobs_WithKeyword_Success() throws Exception {
            mockMvc.perform(get("/api/jobs")
                            .param("keyword", "engineer")
                            .param("page", "0")
                            .param("size", "20")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray());
        }
    }

    @Nested
    @DisplayName("Authenticated Endpoints Tests")
    class AuthenticatedEndpointsTests {

        @Test
        @Order(4)
        @WithMockUser(username = "testemployer@test.com", roles = {"USER", "EMPLOYER"})
        @DisplayName("Should create job with authentication")
        void createJob_WithAuth_Success() throws Exception {
            CreateJobRequest request = new CreateJobRequest();
            request.setTitle("Senior Software Engineer");
            request.setDescription("Exciting opportunity for experienced engineer");
            request.setCompanyId(testCompanyId);
            request.setLocation("Singapore");
            request.setJobType("FULL_TIME");
            request.setSalaryMin(new BigDecimal("6000"));
            request.setSalaryMax(new BigDecimal("10000"));

            mockMvc.perform(post("/api/jobs")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.title").value("Senior Software Engineer"))
                    .andExpect(jsonPath("$.location").value("Singapore"))
                    .andExpect(jsonPath("$.jobType").value("FULL_TIME"));
        }

        @Test
        @Order(5)
        @DisplayName("Should return 401 when creating job without authentication")
        void createJob_NoAuth_Unauthorized() throws Exception {
            CreateJobRequest request = new CreateJobRequest();
            request.setTitle("Test Job");
            request.setDescription("Test Description");
            request.setCompanyId(testCompanyId);

            mockMvc.perform(post("/api/jobs")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @Order(6)
        @WithMockUser(username = "testemployer@test.com", roles = {"USER", "EMPLOYER"})
        @DisplayName("Should return 400 for invalid job data")
        void createJob_InvalidData_BadRequest() throws Exception {
            CreateJobRequest request = new CreateJobRequest();
            // Missing required fields

            mockMvc.perform(post("/api/jobs")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("Validation Tests")
    class ValidationTests {

        @Test
        @Order(7)
        @WithMockUser(username = "testemployer@test.com", roles = {"USER", "EMPLOYER"})
        @DisplayName("Should validate required fields")
        void createJob_MissingRequiredFields_BadRequest() throws Exception {
            CreateJobRequest request = new CreateJobRequest();
            request.setCompanyId(testCompanyId);
            // Missing title and description

            mockMvc.perform(post("/api/jobs")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @Order(8)
        @WithMockUser(username = "testemployer@test.com", roles = {"USER", "EMPLOYER"})
        @DisplayName("Should validate salary range")
        void createJob_InvalidSalaryRange_BadRequest() throws Exception {
            CreateJobRequest request = new CreateJobRequest();
            request.setTitle("Test Job");
            request.setDescription("Test Description");
            request.setCompanyId(testCompanyId);
            request.setLocation("Singapore");
            request.setJobType("FULL_TIME");
            request.setSalaryMin(new BigDecimal("10000"));
            request.setSalaryMax(new BigDecimal("5000")); // Max less than Min

            mockMvc.perform(post("/api/jobs")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("Search and Filter Tests")
    class SearchAndFilterTests {

        @Test
        @Order(9)
        @DisplayName("Should filter jobs by location")
        void searchJobs_ByLocation_Success() throws Exception {
            mockMvc.perform(get("/api/jobs")
                            .param("location", "Singapore")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray());
        }

        @Test
        @Order(10)
        @DisplayName("Should filter jobs by job type")
        void searchJobs_ByJobType_Success() throws Exception {
            mockMvc.perform(get("/api/jobs")
                            .param("jobType", "FULL_TIME")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray());
        }

        @Test
        @Order(11)
        @DisplayName("Should get jobs by company")
        void getJobsByCompany_Success() throws Exception {
            mockMvc.perform(get("/api/jobs/company/" + testCompanyId)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray());
        }
    }

    @Nested
    @DisplayName("Pagination Tests")
    class PaginationTests {

        @Test
        @Order(12)
        @DisplayName("Should paginate results correctly")
        void searchJobs_WithPagination_Success() throws Exception {
            mockMvc.perform(get("/api/jobs")
                            .param("page", "0")
                            .param("size", "5")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.size").value(5))
                    .andExpect(jsonPath("$.number").value(0));
        }

        @Test
        @Order(13)
        @DisplayName("Should handle empty page")
        void searchJobs_EmptyPage_Success() throws Exception {
            mockMvc.perform(get("/api/jobs")
                            .param("page", "999")
                            .param("size", "20")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isEmpty());
        }
    }
}

