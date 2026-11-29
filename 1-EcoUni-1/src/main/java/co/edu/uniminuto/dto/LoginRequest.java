package co.edu.uniminuto.dto;

import jakarta.validation.constraints.*;



public record LoginRequest(
@NotBlank(message = "El correo es obligatorio")
    @Email(message = "Correo electrónico inválido")
    @Size(min = 5, max = 50)
    String email
,

    @NotBlank(message = "La contraseña es obligatoria")
    String password
) {
}
