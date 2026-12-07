package co.edu.uniminuto.dao;

import co.edu.uniminuto.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface MaterialTypeRepository
        extends JpaRepository<MaterialType, Long> {

    List<MaterialType> findByActiveTrue();

    Optional<MaterialType> findByIdAndActiveTrue(Long id);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
    
}
