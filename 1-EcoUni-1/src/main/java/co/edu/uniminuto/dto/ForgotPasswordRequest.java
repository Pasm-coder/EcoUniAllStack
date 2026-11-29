package co.edu.uniminuto.dto;

import jakarta.validation.constraints.*;



public record ForgotPasswordRequest(
@NotBlank(message = "El correo es obligatorio")
    @Email(message = "Correo electrónico inválido")
    @Size(min = 5, max = 50)
    String email
) {
}
