package co.edu.uniminuto.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;



public record RequestMaterialDto(
@NotNull
    @Positive
    Long materialId,

    @NotNull
    @Positive
    @Digits(integer = 8, fraction = 2)
    BigDecimal estimatedQuantity
) {
}
