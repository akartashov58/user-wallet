package ru.akartashov58.userwallet.service.auth;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.akartashov58.userwallet.service.user.UserService;
import ru.akartashov58.userwallet.service.auth.dto.LoginRequest;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoginService {

    private final UserService userService;
    private final JwtService jwtService;

    public String login(LoginRequest loginRequest) {
        log.info("Login request: {}", loginRequest);
        Long userId = userService.findUserIdByPasswordAndEmail(loginRequest.email(), loginRequest.password())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return jwtService.generateToken(userId);
    }

}
