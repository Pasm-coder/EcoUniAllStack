
package co.edu.uniminuto.controller;

import co.edu.uniminuto.dto.*;
import co.edu.uniminuto.service.AuthService;
import co.edu.uniminuto.service.UserService;
import co.edu.uniminuto.service.PasswordResetService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final PasswordResetService passwordReset;

    public AuthController(
            AuthService authService,
            UserService userService,
            PasswordResetService passwordReset) {

        this.authService = authService;
        this.userService = userService;
        this.passwordReset = passwordReset;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody RegisterRequest dto) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(userService.create(dto));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest dto) {

        return ResponseEntity.ok(
            authService.login(dto));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest dto) {

        passwordReset.requestReset(dto);

        return ResponseEntity.ok(
            Map.of(
                "message",
                "Si el correo está registrado, "
                + "recibirá las instrucciones de recuperación"
            )
        );
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest dto) {

        passwordReset.resetPassword(dto);

        return ResponseEntity.ok(
            Map.of(
                "message",
                "Contraseña actualizada correctamente"
            )
        );
    }
}
