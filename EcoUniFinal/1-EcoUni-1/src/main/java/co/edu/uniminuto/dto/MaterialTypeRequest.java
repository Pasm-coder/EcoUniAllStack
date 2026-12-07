package co.edu.uniminuto.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;



public record MaterialTypeRequest(
@NotBlank
    @Size(max = 50)
    String name,

    @Size(max = 255)
    String description,

    @NotNull
    @Positive
    @Digits(integer = 8, fraction = 2)
    BigDecimal pointsPerKg
) {
}
