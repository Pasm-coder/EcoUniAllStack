
package co.edu.uniminuto.config;

import co.edu.uniminuto.dao.UserRepository;
import co.edu.uniminuto.entity.User;
import co.edu.uniminuto.service.ServiceSupport;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;

import jakarta.validation.Validator;

@Component
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository users;
    private final ServiceSupport support;
    private final Validator validator;

    @Value("${app.admin.email:}")
    private String email;

    @Value("${app.admin.password:}")
    private String password;

    public AdminInitializer(
            UserRepository users,
            ServiceSupport support,
            Validator validator) {

        this.users = users;
        this.support = support;
        this.validator = validator;
    }

    @Override
    @Transactional
    public void run(String... args) {

        if (email.isBlank() || password.isBlank()) {
            return;
        }

        String normalizedEmail =
            support.normalizeEmail(email);

        var existing =
            users.findByEmail(normalizedEmail);

        if (existing.isPresent()) {

            if (!"ADMIN".equals(
                    existing.get().getRole().getName())) {

                throw new IllegalStateException(
                    "El correo ya pertenece a otro rol");
            }

            System.out.println(
                "Administrador previamente configurado");

            return;
        }

        var dto = new co.edu.uniminuto.dto.RegisterRequest(
            "Administrador",
            "EcoUni",
            normalizedEmail,
            password,
            null,
            null
        );

        if (!validator.validate(dto).isEmpty()) {
            throw new IllegalStateException(
                "Las credenciales del administrador no son válidas");
        }

        User admin = new User();

        admin.setFirstName("Administrador");
        admin.setLastName("EcoUni");
        admin.setEmail(normalizedEmail);
        admin.setPassword(
            support.encodePassword(password));

        admin.setRole(support.role("ADMIN"));
        admin.setActive(true);

        users.save(admin);

        System.out.println(
            "Administrador EcoUni creado correctamente");
    }
}
