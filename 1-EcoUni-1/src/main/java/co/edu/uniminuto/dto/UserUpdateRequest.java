package co.edu.uniminuto.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import co.edu.uniminuto.entity.CompanyStatus;
import co.edu.uniminuto.entity.RequestStatus;


public record UserUpdateRequest(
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
