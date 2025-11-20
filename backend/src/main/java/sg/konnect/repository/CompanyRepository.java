package sg.konnect.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sg.konnect.entity.Company;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CompanyRepository extends JpaRepository<Company, UUID> {
    
    Optional<Company> findBySlug(String slug);
    
    Optional<Company> findByUen(String uen);
    
    Boolean existsByUen(String uen);
}

