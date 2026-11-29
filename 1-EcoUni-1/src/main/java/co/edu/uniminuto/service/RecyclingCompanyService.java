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
public class RecyclingCompanyService {

    private final RecyclingCompanyRepository repository;
    private final UserRepository users;
    private final CompanyMaterialRepository companyMaterials;
    private final ServiceSupport support;

    public RecyclingCompanyService(
            RecyclingCompanyRepository repository,
            UserRepository users,
            CompanyMaterialRepository companyMaterials,
            ServiceSupport support) {

        this.repository = repository;
        this.users = users;
        this.companyMaterials = companyMaterials;
        this.support = support;
    }

    public RecyclingCompany create(CompanyRequest dto) {

        String email = support.normalizeEmail(dto.email());

        if (users.existsByEmail(email)) {
            throw new DuplicateResourceException(
                "El correo ya está registrado");
        }

        if (repository.existsByNit(dto.nit())) {
            throw new DuplicateResourceException(
                "El NIT ya está registrado");
        }

        List<MaterialType> materials = dto.materialIds()
            .stream()
            .map(support::material)
            .toList();

        User user = new User();

        user.setFirstName(dto.firstName());
        user.setLastName(dto.lastName());
        user.setEmail(email);
        user.setPassword(
            support.encodePassword(dto.password()));
        user.setPhone(dto.phone());
        user.setAddress(dto.address());
        user.setRole(support.role("COMPANY"));
        user.setActive(true);

        user = users.save(user);

        RecyclingCompany company = new RecyclingCompany();

        company.setUser(user);
        company.setBusinessName(dto.businessName());
        company.setNit(dto.nit());
        company.setAddress(dto.address());
        company.setLatitude(dto.latitude());
        company.setLongitude(dto.longitude());
        company.setPhone(dto.phone());
        company.setContactEmail(dto.contactEmail());
        company.setStatus(CompanyStatus.PENDING);
        company.setActive(true);

        company = repository.save(company);

        for (MaterialType material : materials) {

            CompanyMaterial relation = new CompanyMaterial();

            relation.setCompany(company);
            relation.setMaterial(material);

            companyMaterials.save(relation);
        }

        return company;
    }

    @Transactional(readOnly = true)
    public List<RecyclingCompany> findAll() {

        return repository
            .findByStatusAndActiveTrue(CompanyStatus.APPROVED)
            .stream()
            .filter(c -> c.getUser().isActive())
            .toList();
    }

    @Transactional(readOnly = true)
    public RecyclingCompany findById(Long id) {
        return support.approvedCompany(id);
    }

    @Transactional(readOnly = true)
    public List<RecyclingCompany> findPending(Long adminId) {

        support.requireRole(adminId, "ADMIN");

        return repository.findByStatusAndActiveTrue(
            CompanyStatus.PENDING);
    }

    @Transactional(readOnly = true)
    public List<RecyclingCompany> findByMaterial(Long materialId) {

        support.material(materialId);

        return repository.findByMaterial(
            materialId,
            CompanyStatus.APPROVED
        ).stream()
         .filter(c -> c.getUser().isActive())
         .toList();
    }

    public RecyclingCompany validate(
            Long id,
            Long adminId,
            CompanyValidationRequest dto) {

        User admin = support.requireRole(adminId, "ADMIN");

        RecyclingCompany company = support.company(id);

        if (company.getStatus() != CompanyStatus.PENDING) {
            throw new BusinessException(
                "La empresa ya fue evaluada");
        }

        if (dto.status() != CompanyStatus.APPROVED
                && dto.status() != CompanyStatus.REJECTED) {

            throw new BusinessException(
                "Solo puede aprobar o rechazar la empresa");
        }

        company.setStatus(dto.status());
        company.setValidatedBy(admin);
        company.setValidatedAt(LocalDateTime.now());

        return repository.save(company);
    }

    public RecyclingCompany update(
            Long id,
            Long actorId,
            CompanyUpdateRequest dto) {

        RecyclingCompany company = support.company(id);

        authorize(company, actorId);

        if (repository.existsByNitAndIdNot(dto.nit(), id)) {
            throw new DuplicateResourceException(
                "El NIT ya está registrado");
        }

        List<MaterialType> materials = dto.materialIds()
            .stream()
            .map(support::material)
            .toList();

        boolean identityChanged =
            !company.getNit().equals(dto.nit())
            || !company.getBusinessName().equals(
                dto.businessName());

        company.setBusinessName(dto.businessName());
        company.setNit(dto.nit());
        company.setAddress(dto.address());
        company.setLatitude(dto.latitude());
        company.setLongitude(dto.longitude());
        company.setPhone(dto.phone());
        company.setContactEmail(dto.contactEmail());

        if (identityChanged) {
            company.setStatus(CompanyStatus.PENDING);
            company.setValidatedBy(null);
            company.setValidatedAt(null);
        }

        List<CompanyMaterial> existing =
            companyMaterials.findByCompanyId(id);

        for (CompanyMaterial relation : existing) {

            if (!dto.materialIds().contains(
                    relation.getMaterial().getId())) {

                companyMaterials.delete(relation);
            }
        }

        for (MaterialType material : materials) {

            if (!companyMaterials.existsByCompanyIdAndMaterialId(
                    id, material.getId())) {

                CompanyMaterial relation = new CompanyMaterial();

                relation.setCompany(company);
                relation.setMaterial(material);

                companyMaterials.save(relation);
            }
        }

        return repository.save(company);
    }

    public void delete(Long id, Long actorId) {

        RecyclingCompany company = support.company(id);

        authorize(company, actorId);

        company.setActive(false);
        company.getUser().setActive(false);

        users.save(company.getUser());
        repository.save(company);
    }

    private void authorize(
            RecyclingCompany company,
            Long actorId) {

        User actor = support.user(actorId);

        if (!company.getUser().getId().equals(actorId)
                && !"ADMIN".equals(actor.getRole().getName())) {

            throw new ForbiddenException(
                "No puede modificar esta empresa");
        }
    }

    @Transactional(readOnly = true)
    public RecyclingCompany findMine(Long actorId) {

        support.requireRole(actorId, "COMPANY");

        RecyclingCompany company =
            repository.findByUserId(actorId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Empresa no encontrada"));

        if (!company.isActive()) {
            throw new ResourceNotFoundException(
                "Empresa inactiva");
        }

        return company;
    }

    public record MaterialSummary(
        Long id,
        String name,
        java.math.BigDecimal pointsPerKg
    ) {}

    @Transactional(readOnly = true)
    public List<MaterialSummary> findMaterials(Long id) {

        support.approvedCompany(id);

        return companyMaterials.findByCompanyId(id)
            .stream()
            .map(CompanyMaterial::getMaterial)
            .filter(MaterialType::isActive)
            .map(m -> new MaterialSummary(
                m.getId(),
                m.getName(),
                m.getPointsPerKg()
            ))
            .toList();
    }

}
