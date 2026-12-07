package co.edu.uniminuto.entity;

import jakarta.persistence.*;


@Entity
@Table(name = "company_material")
@IdClass(CompanyMaterialId.class)
public class CompanyMaterial {
    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private RecyclingCompany company;

    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "material_id", nullable = false)
    private MaterialType material;

    public CompanyMaterial() {}

    public RecyclingCompany getCompany() {
        return company;
    }

    public void setCompany(RecyclingCompany company) {
        this.company = company;
    }

    public MaterialType getMaterial() {
        return material;
    }

    public void setMaterial(MaterialType material) {
        this.material = material;
    }
}
