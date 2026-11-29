package co.edu.uniminuto.dao;

import co.edu.uniminuto.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;
import java.util.List;


@Repository
public interface CompanyMaterialRepository
        extends JpaRepository<CompanyMaterial, CompanyMaterialId> {

    List<CompanyMaterial> findByCompanyId(Long companyId);

    List<CompanyMaterial> findByMaterialId(Long materialId);

    boolean existsByCompanyIdAndMaterialId(
        Long companyId,
        Long materialId
    );
    
}
