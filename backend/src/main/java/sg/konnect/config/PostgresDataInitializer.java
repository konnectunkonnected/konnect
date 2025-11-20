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
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Component
@Profile("!h2") // Run for all profiles except H2
@RequiredArgsConstructor
@Slf4j
public class PostgresDataInitializer {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final PasswordEncoder passwordEncoder;

    @PostConstruct
    @Transactional
    public void init() {
        log.info("Starting PostgreSQL data initialization...");

        try {
            // Initialize roles if they don't exist
            initializeRoles();

            // Initialize sample data
            initializeSampleData();

            log.info("PostgreSQL data initialization completed successfully");
        } catch (Exception e) {
            log.error("Error during data initialization", e);
        }
    }

    private void initializeRoles() {
        if (roleRepository.count() == 0) {
            Role userRole = new Role();
            userRole.setName(Role.RoleName.ROLE_USER);
            roleRepository.save(userRole);

            Role employerRole = new Role();
            employerRole.setName(Role.RoleName.ROLE_EMPLOYER);
            roleRepository.save(employerRole);

            Role adminRole = new Role();
            adminRole.setName(Role.RoleName.ROLE_ADMIN);
            roleRepository.save(adminRole);

            log.info("Created 3 roles");
        }
    }

    private void initializeSampleData() {
        // Only initialize if no companies exist
        if (companyRepository.count() > 0) {
            log.info("Sample data already exists, skipping initialization");
            return;
        }

        Role userRole = roleRepository.findByName(Role.RoleName.ROLE_USER)
                .orElseThrow(() -> new RuntimeException("ROLE_USER not found"));
        Role employerRole = roleRepository.findByName(Role.RoleName.ROLE_EMPLOYER)
                .orElseThrow(() -> new RuntimeException("ROLE_EMPLOYER not found"));

        // Create companies
        Company techCorp = createCompany(
                "TechCorp Solutions",
                "techcorp-solutions",
                "Leading technology solutions provider in Singapore",
                "Information Technology",
                "51-200",
                "https://techcorp.sg",
                "1 Raffles Place, Singapore 048616"
        );

        Company foodHub = createCompany(
                "FoodHub Restaurant Group",
                "foodhub-restaurant-group",
                "Premier restaurant chain serving authentic Asian cuisine",
                "Food & Beverage",
                "201-500",
                "https://foodhub.sg",
                "100 Orchard Road, Singapore 238840"
        );

        Company buildPro = createCompany(
                "BuildPro Construction",
                "buildpro-construction",
                "Trusted construction company with 20+ years of experience",
                "Construction",
                "501-1000",
                "https://buildpro.sg",
                "50 Jurong Gateway Road, Singapore 608549"
        );

        log.info("Created 3 companies");

        // Create employer users
        User techEmployer = createEmployer("sarah.lim@techcorp.sg", "Sarah", "Lim", "+6591234567", techCorp, employerRole);
        User foodEmployer = createEmployer("john.tan@foodhub.sg", "John", "Tan", "+6591234568", foodHub, employerRole);
        User buildEmployer = createEmployer("mary.wong@buildpro.sg", "Mary", "Wong", "+6591234569", buildPro, employerRole);

        log.info("Created 3 employer users");

        // Create jobs
        createJob(
                techCorp,
                techEmployer,
                "Software Developer",
                "We are looking for a talented Software Developer to join our growing team",
                "Full-time",
                "Intermediate",
                new BigDecimal("4000"),
                new BigDecimal("6000"),
                "Raffles Place",
                "Develop and maintain web applications,Collaborate with cross-functional teams,Write clean and maintainable code",
                "Bachelor's degree in Computer Science,2+ years of experience in software development,Proficiency in Java and Spring Boot",
                "Health insurance,Annual leave,Performance bonus"
        );

        createJob(
                techCorp,
                techEmployer,
                "Data Analyst",
                "Join our data team to help drive business decisions through data analysis",
                "Full-time",
                "Entry",
                new BigDecimal("3500"),
                new BigDecimal("5000"),
                "Raffles Place",
                "Analyze business data and create reports,Develop dashboards and visualizations,Collaborate with stakeholders",
                "Bachelor's degree in Statistics or related field,Experience with SQL and data visualization tools,Strong analytical skills",
                "Health insurance,Training opportunities,Flexible hours"
        );

        createJob(
                foodHub,
                foodEmployer,
                "Restaurant Server",
                "Friendly and customer-oriented server needed for our busy restaurant",
                "Full-time",
                "Entry",
                new BigDecimal("2000"),
                new BigDecimal("2500"),
                "Orchard",
                "Serve customers and take orders,Maintain cleanliness of dining area,Handle customer inquiries",
                "Good communication skills,Customer service experience preferred,Able to work shifts including weekends",
                "Meal allowance,Service charge,Medical benefits"
        );

        createJob(
                foodHub,
                foodEmployer,
                "Kitchen Helper",
                "Assist our kitchen team in food preparation and maintaining kitchen hygiene",
                "Full-time",
                "Entry",
                new BigDecimal("1800"),
                new BigDecimal("2200"),
                "Orchard",
                "Assist in food preparation,Maintain kitchen cleanliness,Follow food safety guidelines",
                "Basic food handling knowledge,Able to work in fast-paced environment,Team player",
                "Meal provided,Medical benefits,Overtime pay"
        );

        createJob(
                buildPro,
                buildEmployer,
                "Construction Worker",
                "Experienced construction worker needed for various building projects",
                "Full-time",
                "Intermediate",
                new BigDecimal("2200"),
                new BigDecimal("2800"),
                "Jurong",
                "Perform construction work as directed,Operate basic construction tools,Maintain safety standards",
                "Previous construction experience,Physically fit,Safety certification preferred",
                "Accommodation provided,Medical insurance,Transport allowance"
        );

        createJob(
                buildPro,
                buildEmployer,
                "Site Supervisor",
                "Supervise construction site operations and ensure project timelines are met",
                "Full-time",
                "Senior",
                new BigDecimal("3500"),
                new BigDecimal("4500"),
                "Jurong",
                "Supervise construction workers,Ensure safety compliance,Coordinate with project managers",
                "5+ years of construction experience,Leadership skills,Safety certification required",
                "Accommodation provided,Medical insurance,Performance bonus"
        );

        log.info("Created 6 jobs");
    }

    private Company createCompany(String name, String slug, String description, String industry,
                                   String companySize, String website, String address) {
        Company company = new Company();
        company.setName(name);
        company.setSlug(slug);
        company.setDescription(description);
        company.setIndustry(industry);
        company.setCompanySize(companySize);
        company.setWebsiteUrl(website);
        company.setAddress(address);
        company.setIsVerified(true);
        return companyRepository.save(company);
    }

    private User createEmployer(String email, String firstName, String lastName, String phone,
                                Company company, Role employerRole) {
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode("Demo123!"));
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setPhone(phone);
        user.setUserType(User.UserType.EMPLOYER);
        user.setIsVerified(true);
        user.setIsActive(true);
        user.setRoles(new HashSet<>(Arrays.asList(employerRole)));
        return userRepository.save(user);
    }

    private void createJob(Company company, User postedBy, String title, String description,
                           String jobType, String experienceLevel, BigDecimal salaryMin,
                           BigDecimal salaryMax, String location, String responsibilities,
                           String requirements, String benefits) {
        Job job = new Job();
        job.setCompany(company);
        job.setPostedBy(postedBy);
        job.setTitle(title);
        job.setDescription(description);
        job.setJobType(Job.JobType.valueOf(jobType.toUpperCase().replace("-", "_")));
        job.setExperienceRequired(experienceLevel.equalsIgnoreCase("Entry") ? 0 :
                                   experienceLevel.equalsIgnoreCase("Intermediate") ? 2 : 5);
        job.setSalaryMin(salaryMin);
        job.setSalaryMax(salaryMax);
        job.setSalaryCurrency("SGD");
        job.setLocation(location);
        job.setResponsibilities(responsibilities);
        job.setRequirements(requirements);
        job.setBenefits(benefits);
        job.setStatus(Job.JobStatus.ACTIVE);
        job.setApplicationDeadline(LocalDate.now().plusMonths(2));
        jobRepository.save(job);
    }
}

