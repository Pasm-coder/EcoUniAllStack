package co.edu.uniminuto.entity;


import java.io.Serializable;
import java.util.Objects;

public class DeliveryDetailId implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long delivery;
    private Long material;

    public DeliveryDetailId() {}

    public Long getDelivery() {
        return delivery;
    }

    public void setDelivery(Long delivery) {
        this.delivery = delivery;
    }

    public Long getMaterial() {
        return material;
    }

    public void setMaterial(Long material) {
        this.material = material;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof DeliveryDetailId other)) return false;
        return Objects.equals(delivery, other.delivery) && Objects.equals(material, other.material);
    }

    @Override
    public int hashCode() {
        return Objects.hash(delivery, material);
    }
}
