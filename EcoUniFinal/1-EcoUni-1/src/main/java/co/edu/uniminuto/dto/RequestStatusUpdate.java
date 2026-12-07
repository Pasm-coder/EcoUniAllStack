package co.edu.uniminuto.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

import co.edu.uniminuto.entity.RequestStatus;


public record RequestStatusUpdate(
@NotNull
    RequestStatus status,

    @Future
    LocalDateTime scheduledAt,

    @Size(max = 255)
    String rejectionReason
) {
}
