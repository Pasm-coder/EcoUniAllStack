package co.edu.uniminuto.dao;

import co.edu.uniminuto.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;
import java.util.List;


@Repository
public interface RequestMaterialRepository
        extends JpaRepository<RequestMaterial, RequestMaterialId> {

    List<RequestMaterial> findByRequestId(Long requestId);

    boolean existsByRequestIdAndMaterialId(
        Long requestId,
        Long materialId
    );
    
}
