package co.edu.uniminuto.dao;

import co.edu.uniminuto.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CollectionRequestRepository
        extends JpaRepository<CollectionRequest, Long> {

    List<CollectionRequest> findByUserIdOrderByRequestedAtDesc(
        Long userId
    );

    List<CollectionRequest> findByCompanyIdOrderByRequestedAtDesc(
        Long companyId
    );

    List<CollectionRequest> findByCompanyIdAndStatus(
        Long companyId,
        RequestStatus status
    );

    Optional<CollectionRequest> findByIdAndUserId(
        Long id,
        Long userId
    );

    Optional<CollectionRequest> findByIdAndCompanyId(
        Long id,
        Long companyId
    );
    
}
