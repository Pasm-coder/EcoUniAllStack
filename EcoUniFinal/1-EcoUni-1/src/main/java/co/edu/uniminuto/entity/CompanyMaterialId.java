package co.edu.uniminuto.entity;


import java.io.Serializable;
import java.util.Objects;

public class CompanyMaterialId implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long company;
    private Long material;

    public CompanyMaterialId() {}

    public Long getCompany() {
        return company;
    }

    public void setCompany(Long company) {
        this.company = company;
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
        if (!(obj instanceof CompanyMaterialId other)) return false;
        return Objects.equals(company, other.company) && Objects.equals(material, other.material);
    }

    @Override
    public int hashCode() {
        return Objects.hash(company, material);
    }
}
