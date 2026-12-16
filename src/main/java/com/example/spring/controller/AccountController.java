package com.example.spring.controller;

import com.example.spring.dto.account.AccountRequest;
import com.example.spring.dto.account.AccountResponse;
import com.example.spring.service.interfaces.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountService accountService;

    @GetMapping
    public List<AccountResponse> fetch() {
        return accountService.getAccounts();
    }

    @GetMapping("/{id}")
    public AccountResponse fetchById(@PathVariable Integer id) {
        return accountService.getAccountById(id);
    }

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse createAccount(@Valid @RequestBody AccountRequest request) {
        return accountService.createAccount(request);
    }

    @PutMapping("/{id}/update")
    public AccountResponse updateAccount(@PathVariable Integer id, @Valid @RequestBody AccountRequest request) {
        return accountService.updateAccount(id, request);
    }

    @DeleteMapping("/{id}/delete")
    public Map<String, String> deleteAccount(@PathVariable Integer id) {
        accountService.deleteAccount(id);

        return Map.of(
                "status", "success",
                "message", "Account deleted successfully!"
        );
    }
}
