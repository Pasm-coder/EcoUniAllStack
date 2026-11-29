package co.edu.uniminuto.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;



public record DeliveryItemRequest(
@NotNull
    @Positive
    Long materialId,

    @NotNull
    @Positive
    @Digits(integer = 8, fraction = 2)
    BigDecimal weightKg
) {
}
