package co.edu.uniminuto.dto;

import jakarta.validation.constraints.*;



public record RedemptionRequest(
@NotNull
    @Positive
    Long rewardId
) {
}
