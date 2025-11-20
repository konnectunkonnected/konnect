package sg.konnect.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import sg.konnect.entity.*;
import sg.konnect.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Component
@Profile("h2")
@RequiredArgsConstructor
@Slf4j
public class SampleDataInitializer {
    
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final PasswordEncoder passwordEncoder;
    
    @PostConstruct
    @Transactional
    public void initSampleData() {
        log.info("Initializing sample data for demo...");
        
        try {
            // Create sample companies
            Company techCorp = createCompany(
                "TechCorp Solutions",
                "techcorp",
                "Technology",
                "Leading technology solutions provider in Singapore",
                "contact@techcorp.sg",
                "+6562345678",
                "1 Raffles Place, Singapore 048616"
            );
            
            Company foodHub = createCompany(
                "FoodHub Restaurant Group",
                "foodhub",
                "Food & Beverage",
                "Premium dining experiences across Singapore",
                "hr@foodhub.sg",
                "+6563456789",
                "100 Orchard Road, Singapore 238840"
            );
            
            Company buildPro = createCompany(
                "BuildPro Construction",
                "buildpro",
                "Construction",
                "Award-winning construction and engineering firm",
                "jobs@buildpro.sg",
                "+6564567890",
                "50 Jurong Gateway Road, Singapore 608549"
            );
            
            // Create sample employers
            User employer1 = createEmployer("Sarah", "Lim", "sarah.lim@techcorp.sg", "+6591234567");
            User employer2 = createEmployer("David", "Tan", "david.tan@foodhub.sg", "+6592345678");
            User employer3 = createEmployer("Michelle", "Wong", "michelle.wong@buildpro.sg", "+6593456789");
            
            // Create sample jobs
            createJob(
                techCorp,
                employer1,
                "Software Developer",
                "software-developer-techcorp",
                "We are looking for a talented Software Developer to join our growing team.",
                "- Develop and maintain web applications\n- Collaborate with cross-functional teams\n- Write clean, maintainable code\n- Participate in code reviews",
                "- Bachelor's degree in Computer Science or related field\n- 2+ years of experience in software development\n- Proficiency in Java, Spring Boot, React\n- Strong problem-solving skills",
                "Central Business District",
                "Technology",
                Job.JobType.FULL_TIME,
                new BigDecimal("4000"),
                new BigDecimal("6000"),
                "MONTHLY",
                2,
                "Diploma",
                "S_PASS,EMPLOYMENT_PASS",
                "- Competitive salary\n- Health insurance\n- Annual leave\n- Professional development opportunities"
            );
            
            createJob(
                foodHub,
                employer2,
                "Restaurant Server",
                "restaurant-server-foodhub",
                "Join our award-winning restaurant team as a Server. Provide exceptional dining experiences to our guests.",
                "- Greet and seat customers\n- Take orders and serve food and beverages\n- Handle customer inquiries and complaints\n- Maintain cleanliness of dining area",
                "- Minimum 1 year experience in F&B service\n- Excellent communication skills\n- Customer-oriented attitude\n- Able to work shifts, weekends, and public holidays",
                "Orchard Road",
                "Food & Beverage",
                Job.JobType.FULL_TIME,
                new BigDecimal("2000"),
                new BigDecimal("2500"),
                "MONTHLY",
                1,
                "Secondary",
                "WORK_PERMIT,S_PASS",
                "- Service charge\n- Meal provided\n- Medical benefits\n- Staff discounts"
            );
            
            createJob(
                foodHub,
                employer2,
                "Kitchen Helper",
                "kitchen-helper-foodhub",
                "We are seeking a reliable Kitchen Helper to support our culinary team.",
                "- Assist chefs in food preparation\n- Maintain kitchen cleanliness\n- Wash dishes and utensils\n- Organize kitchen supplies",
                "- No experience required, training provided\n- Physically fit\n- Able to work in fast-paced environment\n- Team player",
                "Orchard Road",
                "Food & Beverage",
                Job.JobType.FULL_TIME,
                new BigDecimal("1800"),
                new BigDecimal("2200"),
                "MONTHLY",
                0,
                "Primary",
                "WORK_PERMIT",
                "- Meal provided\n- Medical benefits\n- Overtime pay\n- Annual bonus"
            );
            
            createJob(
                buildPro,
                employer3,
                "Construction Worker",
                "construction-worker-buildpro",
                "Experienced construction workers needed for ongoing projects across Singapore.",
                "- Perform general construction tasks\n- Operate basic construction equipment\n- Follow safety protocols\n- Work as part of a team",
                "- Minimum 2 years construction experience\n- Valid safety certification\n- Physically fit\n- Able to work outdoors",
                "Jurong",
                "Construction",
                Job.JobType.FULL_TIME,
                new BigDecimal("2200"),
                new BigDecimal("2800"),
                "MONTHLY",
                2,
                "Primary",
                "WORK_PERMIT",
                "- Accommodation provided\n- Medical insurance\n- Safety equipment provided\n- Performance bonus"
            );
            
            createJob(
                buildPro,
                employer3,
                "Site Supervisor",
                "site-supervisor-buildpro",
                "Seeking an experienced Site Supervisor to oversee construction projects.",
                "- Supervise construction workers\n- Ensure project timelines are met\n- Maintain safety standards\n- Coordinate with project managers",
                "- Minimum 5 years construction experience\n- 2+ years supervisory experience\n- Strong leadership skills\n- Knowledge of safety regulations",
                "Jurong",
                "Construction",
                Job.JobType.FULL_TIME,
                new BigDecimal("3500"),
                new BigDecimal("4500"),
                "MONTHLY",
                5,
                "Diploma",
                "S_PASS,EMPLOYMENT_PASS",
                "- Accommodation allowance\n- Medical insurance\n- Annual leave\n- Performance bonus"
            );
            
            createJob(
                techCorp,
                employer1,
                "Data Analyst",
                "data-analyst-techcorp",
                "Join our data team to help drive business insights through data analysis.",
                "- Analyze large datasets\n- Create reports and dashboards\n- Identify trends and patterns\n- Present findings to stakeholders",
                "- Bachelor's degree in Statistics, Mathematics, or related field\n- 1-3 years experience in data analysis\n- Proficiency in SQL, Python, Excel\n- Strong analytical skills",
                "Central Business District",
                "Technology",
                Job.JobType.FULL_TIME,
                new BigDecimal("3500"),
                new BigDecimal("5000"),
                "MONTHLY",
                1,
                "Bachelor",
                "S_PASS,EMPLOYMENT_PASS",
                "- Competitive salary\n- Health insurance\n- Learning budget\n- Flexible work arrangements"
            );
            
            log.info("Sample data initialization completed successfully");
            log.info("Created {} companies", companyRepository.count());
            log.info("Created {} jobs", jobRepository.count());
            log.info("Created {} users", userRepository.count());
            
        } catch (Exception e) {
            log.error("Error initializing sample data", e);
        }
    }
    
    private Company createCompany(String name, String slug, String industry, String description, 
                                   String email, String phone, String address) {
        Company company = Company.builder()
                .name(name)
                .slug(slug)
                .industry(industry)
                .description(description)
                .email(email)
                .phone(phone)
                .address(address)
                .isVerified(true)
                .companySize("50-200")
                .build();
        return companyRepository.save(company);
    }
    
    private User createEmployer(String firstName, String lastName, String email, String phone) {
        Set<Role> roles = new HashSet<>();
        roles.add(roleRepository.findByName(Role.RoleName.ROLE_USER)
                .orElseThrow(() -> new RuntimeException("Role not found")));
        roles.add(roleRepository.findByName(Role.RoleName.ROLE_EMPLOYER)
                .orElseThrow(() -> new RuntimeException("Role not found")));
        
        User user = User.builder()
                .email(email)
                .firstName(firstName)
                .lastName(lastName)
                .phone(phone)
                .passwordHash(passwordEncoder.encode("Demo123!"))
                .userType(User.UserType.EMPLOYER)
                .isVerified(true)
                .isActive(true)
                .roles(roles)
                .build();
        return userRepository.save(user);
    }
    
    private Job createJob(Company company, User postedBy, String title, String slug, 
                          String description, String responsibilities, String requirements,
                          String location, String category, Job.JobType jobType,
                          BigDecimal salaryMin, BigDecimal salaryMax, String salaryPeriod,
                          int experienceRequired, String educationLevel, 
                          String requiredWorkPermitTypes, String benefits) {
        Job job = Job.builder()
                .company(company)
                .postedBy(postedBy)
                .title(title)
                .slug(slug)
                .description(description)
                .responsibilities(responsibilities)
                .requirements(requirements)
                .location(location)
                .category(category)
                .jobType(jobType)
                .salaryMin(salaryMin)
                .salaryMax(salaryMax)
                .salaryCurrency("SGD")
                .salaryPeriod(Job.SalaryPeriod.valueOf(salaryPeriod))
                .experienceRequired(experienceRequired)
                .educationLevel(educationLevel)
                // .requiredWorkPermitTypes(requiredWorkPermitTypes) // Temporarily commented out
                .benefits(benefits)
                .status(Job.JobStatus.ACTIVE)
                .publishedAt(LocalDateTime.now())
                .positionsAvailable(1)
                .workPermitSponsorship(true)
                .isFeatured(false)
                .isUrgent(false)
                .viewsCount(0)
                .applicationsCount(0)
                .build();
        return jobRepository.save(job);
    }
}

