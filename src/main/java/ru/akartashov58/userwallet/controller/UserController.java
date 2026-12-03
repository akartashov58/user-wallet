package ru.akartashov58.userwallet.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.akartashov58.userwallet.service.user.UserService;
import ru.akartashov58.userwallet.service.user.dto.UserFilterRequest;
import ru.akartashov58.userwallet.service.user.dto.UserFilterResponse;

import static ru.akartashov58.userwallet.Constants.API_VERSION;

@RestController
@RequestMapping(API_VERSION + "/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/filter")
    public Page<UserFilterResponse> findUsers(@Valid @RequestBody UserFilterRequest request) {
        return userService.findUsersByFilter(request);
    }
}
