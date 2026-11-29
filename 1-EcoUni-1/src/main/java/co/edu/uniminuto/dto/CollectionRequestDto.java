package co.edu.uniminuto.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;



public record CollectionRequestDto(
@NotNull
    @Positive
    Long companyId,

    @Positive
    Long pointId,

    @NotBlank
    @Size(max = 255)
    String address,

    @Size(max = 2000)
    String notes,

    @NotEmpty
    List<@NotNull @Valid RequestMaterialDto> materials
) {
}
