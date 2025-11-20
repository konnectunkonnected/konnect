package sg.konnect.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import sg.konnect.entity.Role;
import sg.konnect.repository.RoleRepository;

/**
 * Data initializer for H2 database
 * Seeds initial roles required for the application
 */
@Component
@Profile("h2")
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final RoleRepository roleRepository;

    @PostConstruct
    @Transactional
    public void init() {
        log.info("Initializing H2 database with default data...");
        
        // Check if roles already exist
        if (roleRepository.count() > 0) {
            log.info("Roles already exist, skipping initialization");
            return;
        }

        // Create default roles
        createRole(Role.RoleName.ROLE_USER);
        createRole(Role.RoleName.ROLE_EMPLOYER);
        createRole(Role.RoleName.ROLE_ADMIN);

        log.info("H2 database initialization completed successfully");
    }

    private void createRole(Role.RoleName roleName) {
        Role role = new Role();
        role.setName(roleName);
        roleRepository.save(role);
        log.info("Created role: {}", roleName);
    }
}

