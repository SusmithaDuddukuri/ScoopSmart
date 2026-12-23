package com.scoopsmart.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank @Size(max = 60) String name,
        @NotBlank @Email String email,
        @NotNull @Size(min = 6, max = 64, message = "must be 6 to 64 characters") String password) {}
