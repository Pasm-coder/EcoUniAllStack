package co.edu.uniminuto.dto;

import jakarta.validation.constraints.*;

import co.edu.uniminuto.entity.CompanyStatus;


public record CompanyValidationRequest(
@NotNull
    CompanyStatus status
) {
}
