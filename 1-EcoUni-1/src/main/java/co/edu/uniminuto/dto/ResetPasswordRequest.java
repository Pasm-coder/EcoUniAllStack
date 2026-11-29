package co.edu.uniminuto.dto;

import jakarta.validation.constraints.*;



public record ResetPasswordRequest(
@NotBlank(message = "El token es obligatorio")
    @Size(max = 255)
    String token,

    
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, max = 64)
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[^a-zA-Z0-9\\s])\\S+$",
        message = "La contraseña debe incluir mayúsculas, minúsculas y caracteres especiales"
    )
    String password
) {
}
