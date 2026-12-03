package ru.akartashov58.userwallet.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.akartashov58.userwallet.service.wallet.AccountService;
import ru.akartashov58.userwallet.service.wallet.dto.UserTransferRequest;
import ru.akartashov58.userwallet.util.SecurityUtil;

import static ru.akartashov58.userwallet.Constants.API_VERSION;

@Slf4j
@RestController
@RequestMapping(API_VERSION + "/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final AccountService accountService;

    @PostMapping("/transfer")
    public ResponseEntity<Void> transfer(@Valid @RequestBody UserTransferRequest request) {
        Long userId = SecurityUtil.getUserIdBySecurityContext();
        accountService.transfer(userId, request.to(), request.value());

        return ResponseEntity.ok().build();
    }
}
