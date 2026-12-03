package ru.akartashov58.userwallet.service.email.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UpdateEmailRequest(
        @NotBlank(message = "Email from is required")
        @Email(message = "Invalid email from format")
        String from,

        @NotBlank(message = "Email to is required")
        @Email(message = "Invalid email to format")
        String to
) { }
