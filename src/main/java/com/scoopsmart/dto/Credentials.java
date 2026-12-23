package com.scoopsmart.dto;

import jakarta.validation.constraints.*;

public record Credentials(
        @NotBlank @Email String email,
        @NotNull @Size(min = 6, max = 64, message = "must be 6 to 64 characters") String password) {}
