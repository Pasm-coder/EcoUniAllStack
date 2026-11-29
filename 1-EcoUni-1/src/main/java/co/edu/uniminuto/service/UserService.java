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
public class UserService {

    private final UserRepository repository;
    private final ServiceSupport support;

    public UserService(
            UserRepository repository,
            ServiceSupport support) {

        this.repository = repository;
        this.support = support;
    }

    public UserResponse create(RegisterRequest dto) {

        String email = support.normalizeEmail(dto.email());

        if (repository.existsByEmail(email)) {
            throw new DuplicateResourceException(
                "El correo ya está registrado");
        }

        User user = new User();

        user.setFirstName(dto.firstName());
        user.setLastName(dto.lastName());
        user.setEmail(email);
        user.setPassword(
            support.encodePassword(dto.password()));
        user.setPhone(dto.phone());
        user.setAddress(dto.address());
        user.setRole(support.role("USER"));
        user.setActive(true);

        return response(repository.save(user));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAll(Long adminId) {

        support.requireRole(adminId, "ADMIN");

        return repository.findByActiveTrue()
            .stream()
            .map(this::response)
            .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id, Long actorId) {

        authorize(id, actorId);

        return response(support.user(id));
    }

    public UserResponse update(
            Long id,
            Long actorId,
            UserUpdateRequest dto) {

        authorize(id, actorId);

        User user = support.user(id);

        String email = support.normalizeEmail(dto.email());

        if (repository.existsByEmailAndIdNot(email, id)) {
            throw new DuplicateResourceException(
                "El correo ya está registrado");
        }

        user.setFirstName(dto.firstName());
        user.setLastName(dto.lastName());
        user.setEmail(email);
        user.setPhone(dto.phone());
        user.setAddress(dto.address());

        return response(repository.save(user));
    }

    public void delete(Long id, Long actorId) {

        authorize(id, actorId);

        User user = support.user(id);

        if ("ADMIN".equals(user.getRole().getName())) {
            throw new BusinessException(
                "No se permite desactivar administradores");
        }

        user.setActive(false);
        repository.save(user);
    }

    private void authorize(Long id, Long actorId) {

        User actor = support.user(actorId);

        if (!id.equals(actorId)
                && !"ADMIN".equals(actor.getRole().getName())) {

            throw new ForbiddenException(
                "No puede acceder a este usuario");
        }
    }

    public UserResponse response(User user) {

        return new UserResponse(
            user.getId(),
            user.getFirstName(),
            user.getLastName(),
            user.getEmail(),
            user.getPhone(),
            user.getAddress(),
            user.getRole().getName(),
            user.isActive(),
            user.getCreatedAt()
        );
    }
}
