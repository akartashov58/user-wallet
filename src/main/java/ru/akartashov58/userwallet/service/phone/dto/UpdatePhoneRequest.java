package ru.akartashov58.userwallet.service.phone.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdatePhoneRequest(
        @NotBlank(message = "Phone from is required")
        @Pattern(
                regexp = "^7\\d{10}$",
                message = "Invalid phone format. Expected 79207865432 format"
        )
        String from,

        @NotBlank(message = "Phone to is required")
        @Pattern(
                regexp = "^7\\d{10}$",
                message = "Invalid phone format. Expected 79207865432 format"
        )
        String to
) { }
