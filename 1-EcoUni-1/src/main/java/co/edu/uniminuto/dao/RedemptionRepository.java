package co.edu.uniminuto.dao;

import co.edu.uniminuto.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RedemptionRepository
        extends JpaRepository<Redemption, Long> {

    List<Redemption> findByUserIdOrderByRedeemedAtDesc(Long userId);

    @Query("""
        SELECT COALESCE(SUM(r.spentPoints), 0)
        FROM Redemption r
        WHERE r.user.id = :userId
        """)
    Long sumSpentPointsByUserId(
        @Param("userId") Long userId
    );
    
}
