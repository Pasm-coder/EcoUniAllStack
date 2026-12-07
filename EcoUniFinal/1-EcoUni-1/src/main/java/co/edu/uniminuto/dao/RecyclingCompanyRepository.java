package co.edu.uniminuto.dao;

import co.edu.uniminuto.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RecyclingCompanyRepository
        extends JpaRepository<RecyclingCompany, Long> {

    boolean existsByNit(String nit);

    boolean existsByNitAndIdNot(String nit, Long id);

    Optional<RecyclingCompany> findByUserId(Long userId);

    List<RecyclingCompany> findByActiveTrue();

    List<RecyclingCompany> findByStatusAndActiveTrue(
        CompanyStatus status
    );

    Optional<RecyclingCompany> findByIdAndActiveTrue(Long id);

    @Query("""
        SELECT DISTINCT cm.company
        FROM CompanyMaterial cm
        WHERE cm.material.id = :materialId
        AND cm.material.active = true
        AND cm.company.active = true
        AND cm.company.status = :status
        """)
    List<RecyclingCompany> findByMaterial(
        @Param("materialId") Long materialId,
        @Param("status") CompanyStatus status
    );
    
}
