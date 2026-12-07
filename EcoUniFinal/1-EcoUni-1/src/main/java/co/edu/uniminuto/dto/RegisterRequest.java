package co.edu.uniminuto.dto;

import jakarta.validation.constraints.*;



public record RegisterRequest(
@NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100)
    String firstName,

    @Size(max = 100)
    String lastName,

    
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Correo electrónico inválido")
    @Size(min = 5, max = 50)
    String email
,

    
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, max = 64)
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[^a-zA-Z0-9\\s])\\S+$",
        message = "La contraseña debe incluir mayúsculas, minúsculas y caracteres especiales"
    )
    String password
,

    
    @Size(max = 20)
    @Pattern(
        regexp = "^\\+?[1-9]\\d{6,14}$",
        message = "Número de teléfono inválido"
    )
    String phone
,

    @Size(max = 255)
    String address
) {
}
