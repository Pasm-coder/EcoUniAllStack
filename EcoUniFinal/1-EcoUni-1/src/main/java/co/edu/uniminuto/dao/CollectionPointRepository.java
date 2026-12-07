package co.edu.uniminuto.dao;

import co.edu.uniminuto.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;


@Repository
public interface CollectionPointRepository
        extends JpaRepository<CollectionPoint, Long> {

    List<CollectionPoint> findByActiveTrue();

    List<CollectionPoint> findByCompanyIdAndActiveTrue(Long companyId);

    Optional<CollectionPoint> findByIdAndCompanyIdAndActiveTrue(
        Long id,
        Long companyId
    );

    List<CollectionPoint> findByActiveTrueAndCompanyActiveTrueAndCompanyStatus(
        CompanyStatus status
    );
    
}
