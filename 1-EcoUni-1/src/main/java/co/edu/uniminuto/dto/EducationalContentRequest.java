package co.edu.uniminuto.dto;

import jakarta.validation.constraints.*;



public record EducationalContentRequest(
@NotNull
    @Positive
    Long materialId,

    @NotBlank
    @Size(max = 150)
    String title,

    @NotBlank
    @Size(max = 10000)
    String description,

    @Size(max = 10000)
    String instructions,

    @Size(max = 10000)
    String environmentalImpact
) {
}
