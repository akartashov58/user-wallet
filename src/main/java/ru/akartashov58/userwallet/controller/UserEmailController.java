package ru.akartashov58.userwallet.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.akartashov58.userwallet.entity.UserEmail;
import ru.akartashov58.userwallet.service.email.UserEmailService;
import ru.akartashov58.userwallet.service.email.dto.CreateEmailRequest;
import ru.akartashov58.userwallet.service.email.dto.UpdateEmailRequest;
import ru.akartashov58.userwallet.util.SecurityUtil;

import java.util.List;

import static ru.akartashov58.userwallet.Constants.API_VERSION;

@Validated
@RestController
@RequestMapping(API_VERSION + "/users/current/emails")
@RequiredArgsConstructor
public class UserEmailController {

    private final UserEmailService userEmailService;

    @GetMapping
    public List<String> getUserEmails() {
        Long userId = SecurityUtil.getUserIdBySecurityContext();
        return userEmailService.findEmailsByUserId(userId);
    }

    @PostMapping()
    public ResponseEntity<String> create(@Valid @RequestBody CreateEmailRequest request) {
        Long userId = SecurityUtil.getUserIdBySecurityContext();
        UserEmail userEmail = userEmailService.create(userId, request.email());
        return ResponseEntity.status(HttpStatus.CREATED).body(userEmail.getEmail());
    }

    @PutMapping()
    public ResponseEntity<String> update(@Valid @RequestBody UpdateEmailRequest request) {
        Long userId = SecurityUtil.getUserIdBySecurityContext();
        UserEmail userEmail = userEmailService.update(userId, request.from(), request.to());
        return ResponseEntity.ok(userEmail.getEmail());
    }

    @DeleteMapping()
    public ResponseEntity<Void> delete(@RequestParam("email")
                                       @NotBlank(message = "Email is required")
                                       @Email(message = "Invalid email format")
                                       String email) {
        Long userId = SecurityUtil.getUserIdBySecurityContext();
        userEmailService.delete(userId, email);
        return ResponseEntity.noContent().build();
    }
}
