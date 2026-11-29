package co.edu.uniminuto.dao;

import co.edu.uniminuto.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

@Repository
public interface RewardRepository
        extends JpaRepository<Reward, Long> {

    List<Reward> findByActiveTrue();

    List<Reward> findByActiveTrueAndStockGreaterThan(Integer stock);

    Optional<Reward> findByIdAndActiveTrue(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Reward r WHERE r.id = :id")
    Optional<Reward> findByIdForUpdate(@Param("id") Long id);
    
}
