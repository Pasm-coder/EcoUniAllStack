package co.edu.uniminuto.dto;

import jakarta.validation.constraints.*;


public record RewardRequest(
@NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100)
    String name,

    @Size(max = 200)
    String description,

    @NotNull
    @Positive(message = "El costo debe ser mayor a cero")
    Integer pointsCost,

    @NotNull
    @PositiveOrZero(message = "Las existencias no pueden ser negativas")
    Integer stock
) {
}
