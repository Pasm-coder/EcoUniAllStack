
package co.edu.uniminuto.service;

import co.edu.uniminuto.dao.UserRepository;
import co.edu.uniminuto.entity.User;
import co.edu.uniminuto.dto.*;
import co.edu.uniminuto.exception.UnauthorizedException;
import co.edu.uniminuto.security.JwtService;

import org.springframework.security.crypto.password
    .PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;
    private final ServiceSupport support;

    public AuthService(
            UserRepository users,
            PasswordEncoder encoder,
            JwtService jwtService,
            ServiceSupport support) {

        this.users = users;
        this.encoder = encoder;
        this.jwtService = jwtService;
        this.support = support;
    }

    public AuthResponse login(LoginRequest dto) {

        String email =
            support.normalizeEmail(dto.email());

        User user = users
            .findByEmailAndActiveTrue(email)
            .orElseThrow(() ->
                new UnauthorizedException(
                    "Correo o contraseña incorrectos"));

        if (!encoder.matches(
                dto.password(), user.getPassword())) {

            throw new UnauthorizedException(
                "Correo o contraseña incorrectos");
        }

        String token =
            jwtService.generateToken(
                user.getId(), user.getPassword());

        return new AuthResponse(
            token,
            "Bearer",
            user.getId(),
            user.getEmail(),
            user.getRole().getName()
        );
    }
}
