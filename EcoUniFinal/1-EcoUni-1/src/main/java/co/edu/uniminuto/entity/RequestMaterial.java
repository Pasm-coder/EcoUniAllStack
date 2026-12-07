package co.edu.uniminuto.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;


@Entity
@Table(name = "request_material")
@IdClass(RequestMaterialId.class)
public class RequestMaterial {
    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "request_id", nullable = false)
    private CollectionRequest request;

    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "material_id", nullable = false)
    private MaterialType material;

    @NotNull
    @Positive
    @Column(name = "estimated_quantity", nullable = false, precision = 10, scale = 2)
    private BigDecimal estimatedQuantity;

    public RequestMaterial() {}

    public CollectionRequest getRequest() {
        return request;
    }

    public void setRequest(CollectionRequest request) {
        this.request = request;
    }

    public MaterialType getMaterial() {
        return material;
    }

    public void setMaterial(MaterialType material) {
        this.material = material;
    }

    public BigDecimal getEstimatedQuantity() {
        return estimatedQuantity;
    }

    public void setEstimatedQuantity(BigDecimal estimatedQuantity) {
        this.estimatedQuantity = estimatedQuantity;
    }
}
