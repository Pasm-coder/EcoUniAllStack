package co.edu.uniminuto.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.Set;

public record CompanyUpdateRequest(

    @NotBlank
    @Size(max = 150)
    String businessName,

    @NotBlank
    @Size(max = 25)
    @Pattern(regexp = "[0-9]+(-[0-9])?")
    String nit,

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


    @Size(max = 20)
    @Pattern(regexp = "^\\+?[1-9]\\d{6,14}$")
    String phone,

    @NotBlank
    @Email
    @Size(max = 100)
    String contactEmail,

    @NotEmpty
    Set<@NotNull @Positive Long> materialIds

) {}
