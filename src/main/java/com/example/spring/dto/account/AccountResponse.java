package com.example.spring.dto.account;

import com.example.spring.model.Account;

import java.math.BigDecimal;

public record AccountResponse(
        Integer id,
        String accountName,
        BigDecimal balance) {

    public static AccountResponse fromEntity(Account account) {
        return new AccountResponse(account.getId(), account.getAccountName(), account.getBalance());
    }
}
