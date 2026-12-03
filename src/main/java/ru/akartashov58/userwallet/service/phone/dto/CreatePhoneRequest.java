package ru.akartashov58.userwallet.service.phone.dto;

import jakarta.validation.constraints.Pattern;

public record CreatePhoneRequest(
        @Pattern(
                regexp = "^7\\d{10}$",
                message = "Invalid phone format. Expected 79207865432 format"
        )
        String phone
) { }
