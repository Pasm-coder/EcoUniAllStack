package co.edu.uniminuto.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;



public record DeliveryRequest(
@NotNull
    @Positive
    Long userId,

    @Positive
    Long requestId,

    @Positive
    Long pointId,

    @Size(max = 2000)
    String notes,

    @NotEmpty
    List<@NotNull @Valid DeliveryItemRequest> materials
) {
}
