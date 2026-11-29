package co.edu.uniminuto.dao;

import co.edu.uniminuto.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.math.BigDecimal;

@Repository
public interface DeliveryDetailRepository
        extends JpaRepository<DeliveryDetail, DeliveryDetailId> {

    List<DeliveryDetail> findByDeliveryId(Long deliveryId);

    @Query("""
        SELECT COALESCE(SUM(d.earnedPoints), 0)
        FROM DeliveryDetail d
        WHERE d.delivery.user.id = :userId
        """)
    BigDecimal sumEarnedPointsByUserId(
        @Param("userId") Long userId
    );
    
}
