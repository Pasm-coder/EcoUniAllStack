package co.edu.uniminuto.entity;


import java.io.Serializable;
import java.util.Objects;

public class RequestMaterialId implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long request;
    private Long material;

    public RequestMaterialId() {}

    public Long getRequest() {
        return request;
    }

    public void setRequest(Long request) {
        this.request = request;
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
        if (!(obj instanceof RequestMaterialId other)) return false;
        return Objects.equals(request, other.request) && Objects.equals(material, other.material);
    }

    @Override
    public int hashCode() {
        return Objects.hash(request, material);
    }
}
