package ru.akartashov58.userwallet.service.user.dto;

import jakarta.validation.constraints.Min;

import java.time.LocalDate;

public record UserFilterRequest(

        LocalDate birthday,
        String email,
        String phone,
        String name,
        @Min(0)
        Integer page,
        @Min(1)
        Integer size
) {
    public UserFilterRequest {
        page = page == null ? 0 : page;
        size = size == null ? 10 : size;
    }
}
