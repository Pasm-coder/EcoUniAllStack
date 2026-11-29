package co.edu.uniminuto.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

import java.util.Set;



public record CompanyRequest(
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

    @NotBlank
    @Size(max = 100)
    String firstName,

    @Size(max = 100)
    String lastName,

    @NotBlank(message = "La razón social es obligatoria")
    @Size(max = 150)
    String businessName,

    @NotBlank(message = "El NIT es obligatorio")
    @Size(max = 25)
    @Pattern(
        regexp = "[0-9]+(-[0-9])?",
        message = "El formato del NIT es inválido"
    )
    String nit,

    @NotBlank
    @Size(max = 255)
    String address,

    @NotNull
    @DecimalMin("-90")
    @DecimalMax("90")
    @Digits(integer = 3, fraction = 7)
    BigDecimal latitude,

    @NotNull
    @DecimalMin("-180")
    @DecimalMax("180")
    @Digits(integer = 3, fraction = 7)
    BigDecimal longitude,


    
    @Size(max = 20)
    @Pattern(
        regexp = "^\\+?[1-9]\\d{6,14}$",
        message = "Número de teléfono inválido"
    )
    String phone
,

    @NotBlank
    @Email
    @Size(max = 100)
    String contactEmail,

    @NotEmpty(message = "Seleccione al menos un material")
    Set<@NotNull @Positive Long> materialIds
) {
}
