package co.edu.uniminuto.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;


@Entity
@Table(name = "delivery_detail")
@IdClass(DeliveryDetailId.class)
public class DeliveryDetail {
    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "delivery_id", nullable = false)
    private Delivery delivery;

    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "material_id", nullable = false)
    private MaterialType material;

    @NotNull
    @Positive
    @Column(name = "weight_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal weightKg;

    @NotNull
    @Positive
    @Column(name = "points_per_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal pointsPerKg;

    @NotNull
    @Positive
    @Column(name = "earned_points", nullable = false, precision = 18, scale = 4)
    private BigDecimal earnedPoints;

    public DeliveryDetail() {}

    public Delivery getDelivery() {
        return delivery;
    }

    public void setDelivery(Delivery delivery) {
        this.delivery = delivery;
    }

    public MaterialType getMaterial() {
        return material;
    }

    public void setMaterial(MaterialType material) {
        this.material = material;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(BigDecimal weightKg) {
        this.weightKg = weightKg;
    }

    public BigDecimal getPointsPerKg() {
        return pointsPerKg;
    }

    public void setPointsPerKg(BigDecimal pointsPerKg) {
        this.pointsPerKg = pointsPerKg;
    }

    public BigDecimal getEarnedPoints() {
        return earnedPoints;
    }

    public void setEarnedPoints(BigDecimal earnedPoints) {
        this.earnedPoints = earnedPoints;
    }
}
