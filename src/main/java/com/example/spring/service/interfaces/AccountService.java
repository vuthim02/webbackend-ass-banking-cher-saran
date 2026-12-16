package com.example.spring.service.interfaces;

import java.util.List;

import com.example.spring.dto.account.AccountRequest;
import com.example.spring.dto.account.AccountResponse;

public interface AccountService {
    List<AccountResponse> getAccounts();

    AccountResponse getAccountById(Integer id);

    AccountResponse createAccount(AccountRequest request);

    AccountResponse updateAccount(Integer id, AccountRequest request);

    void deleteAccount(Integer id);
}
