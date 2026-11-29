package co.edu.uniminuto.service;

import co.edu.uniminuto.entity.*;
import co.edu.uniminuto.dao.*;
import co.edu.uniminuto.dto.*;
import co.edu.uniminuto.exception.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Locale;
import java.time.LocalDateTime;
import java.nio.charset.StandardCharsets;


@Service
@Transactional
public class MaterialTypeService {

    private final MaterialTypeRepository repository;
    private final ServiceSupport support;

    public MaterialTypeService(
            MaterialTypeRepository repository,
            ServiceSupport support) {

        this.repository = repository;
        this.support = support;
    }

    public MaterialType create(Long adminId, MaterialTypeRequest dto) {

        support.requireRole(adminId, "ADMIN");

        
        if (repository.existsByNameIgnoreCase(dto.name().trim())) {
            throw new DuplicateResourceException(
                "El material ya existe");
        }
        

        MaterialType entity = new MaterialType();

        entity.setActive(true);

        apply(entity, dto);

        return repository.save(entity);
    }

    @Transactional(readOnly = true)
    public List<MaterialType> findAll(Long adminId) {

        support.requireRole(adminId, "ADMIN");

        return repository.findByActiveTrue();
    }

    @Transactional(readOnly = true)
    public List<MaterialType> findPublic() {

        return repository.findByActiveTrue()
            .stream()
            .filter(entity -> true)
            .toList();
    }

    @Transactional(readOnly = true)
    public MaterialType findById(Long id, Long adminId) {

        support.requireRole(adminId, "ADMIN");

        return activeEntity(id);
    }

    private MaterialType activeEntity(Long id) {

        return repository.findByIdAndActiveTrue(id)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Registro no encontrado"));
    }

    public MaterialType update(
            Long id,
            Long adminId,
            MaterialTypeRequest dto) {

        support.requireRole(adminId, "ADMIN");

        MaterialType entity = activeEntity(id);

        
        if (repository.existsByNameIgnoreCaseAndIdNot(
                dto.name().trim(), id)) {

            throw new DuplicateResourceException(
                "El material ya existe");
        }
        

        apply(entity, dto);

        return repository.save(entity);
    }

    public void delete(Long id, Long adminId) {

        support.requireRole(adminId, "ADMIN");

        MaterialType entity = activeEntity(id);

        entity.setActive(false);

        repository.save(entity);
    }

    private void apply(MaterialType entity, MaterialTypeRequest dto) {

        
        entity.setName(dto.name().trim());
        entity.setDescription(dto.description());
        entity.setPointsPerKg(dto.pointsPerKg());
        
    }

    
}
