package co.edu.uniminuto.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;



public record CollectionPointRequest(
@NotBlank
    @Size(max = 150)
    String name,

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

    @NotBlank
    @Size(max = 150)
    String openingHours
) {
}
