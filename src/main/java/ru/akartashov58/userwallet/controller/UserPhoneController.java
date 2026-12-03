package ru.akartashov58.userwallet.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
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
import ru.akartashov58.userwallet.entity.UserPhone;
import ru.akartashov58.userwallet.service.phone.UserPhoneService;
import ru.akartashov58.userwallet.service.phone.dto.CreatePhoneRequest;
import ru.akartashov58.userwallet.service.phone.dto.UpdatePhoneRequest;
import ru.akartashov58.userwallet.util.SecurityUtil;

import java.util.List;

import static ru.akartashov58.userwallet.Constants.API_VERSION;

@Validated
@RestController
@RequestMapping(API_VERSION + "/users/current/phones")
@RequiredArgsConstructor
public class UserPhoneController {

    private final UserPhoneService userPhoneService;

    @GetMapping
    public List<String> getUserPhones() {
        Long userId = SecurityUtil.getUserIdBySecurityContext();
        return userPhoneService.findPhonesByUserId(userId);
    }

    @PostMapping()
    public ResponseEntity<String> create(@Valid @RequestBody CreatePhoneRequest request) {
        Long userId = SecurityUtil.getUserIdBySecurityContext();
        UserPhone userPhone = userPhoneService.create(userId, request.phone());
        return ResponseEntity.status(HttpStatus.CREATED).body(userPhone.getPhone());
    }

    @PutMapping()
    public ResponseEntity<String> update(@Valid @RequestBody UpdatePhoneRequest request) {
        Long userId = SecurityUtil.getUserIdBySecurityContext();
        UserPhone userPhone = userPhoneService.update(userId, request.from(), request.to());
        return ResponseEntity.ok(userPhone.getPhone());
    }

    @DeleteMapping()
    public ResponseEntity<Void> delete(@RequestParam("phone")
                                       @NotBlank(message = "Phone is required")
                                       @Pattern(
                                               regexp = "^7\\d{10}$",
                                               message = "Invalid phone format. Expected 79207865432 format"
                                       )
                                       String phone) {
        Long userId = SecurityUtil.getUserIdBySecurityContext();
        userPhoneService.delete(userId, phone);
        return ResponseEntity.noContent().build();
    }
}
