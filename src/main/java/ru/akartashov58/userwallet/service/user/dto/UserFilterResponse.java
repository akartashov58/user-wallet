package ru.akartashov58.userwallet.service.user.dto;

import java.time.LocalDate;
import java.util.Set;

public record UserFilterResponse (
        Long id,
        String name,
        LocalDate birthday,
        Set<String> emails,
        Set<String> phones
) { }
