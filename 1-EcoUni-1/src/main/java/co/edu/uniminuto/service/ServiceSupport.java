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
@Transactional(readOnly = true)
public class ServiceSupport {

    private final UserRepository users;
    private final RoleRepository roles;
    private final RecyclingCompanyRepository companies;
    private final MaterialTypeRepository materials;

    public ServiceSupport(
            UserRepository users,
            RoleRepository roles,
            RecyclingCompanyRepository companies,
            MaterialTypeRepository materials) {

        this.users = users;
        this.roles = roles;
        this.companies = companies;
        this.materials = materials;
    }

    public User user(Long id) {
        return users.findByIdAndActiveTrue(id)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Usuario no encontrado"));
    }

    public Role role(String name) {
        return roles.findByName(name)
            .orElseThrow(() ->
                new BusinessException("Rol no configurado"));
    }

    public User requireRole(Long id, String role) {

        User user = user(id);

        if (!role.equals(user.getRole().getName())) {
            throw new ForbiddenException(
                "No tiene permisos para esta operación");
        }

        return user;
    }

    public RecyclingCompany company(Long id) {
        return companies.findByIdAndActiveTrue(id)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Empresa no encontrada"));
    }

    public RecyclingCompany approvedCompany(Long id) {

        RecyclingCompany company = company(id);

        if (company.getStatus() != CompanyStatus.APPROVED
                || !company.getUser().isActive()) {

            throw new BusinessException(
                "La empresa no está habilitada");
        }

        return company;
    }

    public RecyclingCompany ownedCompany(Long userId) {

        requireRole(userId, "COMPANY");

        RecyclingCompany company =
            companies.findByUserId(userId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Empresa no encontrada"));

        return approvedCompany(company.getId());
    }

    public MaterialType material(Long id) {

        return materials.findByIdAndActiveTrue(id)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Material no encontrado o inactivo"));
    }

    public String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public String encodePassword(String password) {

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException(
                "La contraseña supera el límite permitido");
        }

        return new BCryptPasswordEncoder().encode(password);
    }
}
