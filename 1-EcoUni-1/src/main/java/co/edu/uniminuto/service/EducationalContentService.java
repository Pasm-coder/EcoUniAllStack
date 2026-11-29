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
public class EducationalContentService {

    private final EducationalContentRepository repository;
    private final ServiceSupport support;

    public EducationalContentService(
            EducationalContentRepository repository,
            ServiceSupport support) {

        this.repository = repository;
        this.support = support;
    }

    public EducationalContent create(Long adminId, EducationalContentRequest dto) {

        support.requireRole(adminId, "ADMIN");

        

        EducationalContent entity = new EducationalContent();

        entity.setActive(true);

        apply(entity, dto);

        return repository.save(entity);
    }

    @Transactional(readOnly = true)
    public List<EducationalContent> findAll(Long adminId) {

        support.requireRole(adminId, "ADMIN");

        return repository.findByActiveTrue();
    }

    @Transactional(readOnly = true)
    public List<EducationalContent> findPublic() {

        return repository.findByActiveTrue()
            .stream()
            .filter(entity -> entity.getMaterial() != null && entity.getMaterial().isActive())
            .toList();
    }

    @Transactional(readOnly = true)
    public EducationalContent findById(Long id, Long adminId) {

        support.requireRole(adminId, "ADMIN");

        return activeEntity(id);
    }

    private EducationalContent activeEntity(Long id) {

        return repository.findByIdAndActiveTrue(id)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Registro no encontrado"));
    }

    public EducationalContent update(
            Long id,
            Long adminId,
            EducationalContentRequest dto) {

        support.requireRole(adminId, "ADMIN");

        EducationalContent entity = activeEntity(id);

        

        apply(entity, dto);

        return repository.save(entity);
    }

    public void delete(Long id, Long adminId) {

        support.requireRole(adminId, "ADMIN");

        EducationalContent entity = activeEntity(id);

        entity.setActive(false);

        repository.save(entity);
    }

    private void apply(EducationalContent entity, EducationalContentRequest dto) {

        
        entity.setMaterial(
            support.material(dto.materialId()));

        entity.setTitle(dto.title());
        entity.setDescription(dto.description());
        entity.setInstructions(dto.instructions());
        entity.setEnvironmentalImpact(
            dto.environmentalImpact());
        
    }

    
    @Transactional(readOnly = true)
    public List<EducationalContent> findByMaterial(Long materialId) {

        support.material(materialId);

        return repository
            .findByMaterialIdAndActiveTrue(materialId);
    }

}
