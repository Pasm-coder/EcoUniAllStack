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
public class RewardService {

    private final RewardRepository repository;
    private final ServiceSupport support;

    public RewardService(
            RewardRepository repository,
            ServiceSupport support) {

        this.repository = repository;
        this.support = support;
    }

    public Reward create(Long adminId, RewardRequest dto) {

        support.requireRole(adminId, "ADMIN");

        

        Reward entity = new Reward();

        entity.setActive(true);

        apply(entity, dto);

        return repository.save(entity);
    }

    @Transactional(readOnly = true)
    public List<Reward> findAll(Long adminId) {

        support.requireRole(adminId, "ADMIN");

        return repository.findByActiveTrue();
    }

    @Transactional(readOnly = true)
    public List<Reward> findPublic() {

        return repository.findByActiveTrue()
            .stream()
            .filter(entity -> entity.getStock() > 0)
            .toList();
    }

    @Transactional(readOnly = true)
    public Reward findById(Long id, Long adminId) {

        support.requireRole(adminId, "ADMIN");

        return activeEntity(id);
    }

    private Reward activeEntity(Long id) {

        return repository.findByIdAndActiveTrue(id)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Registro no encontrado"));
    }

    public Reward update(
            Long id,
            Long adminId,
            RewardRequest dto) {

        support.requireRole(adminId, "ADMIN");

        Reward entity = lockedReward(id);

        

        apply(entity, dto);

        return repository.save(entity);
    }

    public void delete(Long id, Long adminId) {

        support.requireRole(adminId, "ADMIN");

        Reward entity = lockedReward(id);

        entity.setActive(false);

        repository.save(entity);
    }

    private void apply(Reward entity, RewardRequest dto) {

        
        entity.setName(dto.name());
        entity.setDescription(dto.description());
        entity.setPointsCost(dto.pointsCost());
        entity.setStock(dto.stock());
        
    }

    
    @Transactional(readOnly = true)
    public List<Reward> findAvailable() {

        return repository
            .findByActiveTrueAndStockGreaterThan(0);
    }


    private Reward lockedReward(Long id) {

        Reward reward = repository.findByIdForUpdate(id)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Recompensa no encontrada"));

        if (!reward.isActive()) {
            throw new ResourceNotFoundException(
                "Recompensa inactiva");
        }

        return reward;
    }

}
