package com.scoopsmart.dto;

import jakarta.validation.constraints.*;
import java.util.Map;

public record OrderRequest(
        @NotBlank @Size(max = 80) String name,
        @NotNull @Pattern(regexp = "[0-9]{10}", message = "must be 10 digits") String phone,
        @NotBlank @Size(max = 250) String address,
        @NotEmpty @Size(max = 20) Map<@NotBlank String, @NotNull @Min(1) @Max(50) Integer> items) {}
