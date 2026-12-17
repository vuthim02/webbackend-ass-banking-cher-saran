package com.example.spring.service.implementation;

import com.example.spring.dto.account.AccountRequest;
import com.example.spring.dto.account.AccountResponse;
import com.example.spring.exception.BusinessException;
import com.example.spring.exception.DuplicateResourceException;
import com.example.spring.exception.ResourceNotFoundException;
import com.example.spring.model.Account;
import com.example.spring.repository.AccountRepository;
import com.example.spring.service.interfaces.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {
    private final AccountRepository accountRepository;

    @Override
    public List<AccountResponse> getAccounts() {
        return accountRepository.findAll().stream().map(AccountResponse::fromEntity).toList();
    }

    @Override
    public AccountResponse getAccountById(Integer id) {
        return AccountResponse.fromEntity(findAccountOrThrow(id));
    }

    @Override
    public AccountResponse createAccount(AccountRequest request) {
        String accountName = request.accountName().trim();
        if (accountRepository.existsByAccountName(accountName)) {
            throw new DuplicateResourceException("Account name already exists: " + accountName);
        }

        Account account = new Account();
        account.setAccountName(accountName);
        account.setBalance(request.balance());

        return AccountResponse.fromEntity(accountRepository.save(account));
    }

    @Override
    public AccountResponse updateAccount(Integer id, AccountRequest request) {
        Account existingAccount = findAccountOrThrow(id);
        String accountName = request.accountName().trim();

        if (accountRepository.existsByAccountNameAndIdNot(accountName, id)) {
            throw new DuplicateResourceException("Account name already exists: " + accountName);
        }
        existingAccount.setAccountName(accountName);
        existingAccount.setBalance(request.balance());

        return AccountResponse.fromEntity(accountRepository.save(existingAccount));
    }

    @Override
    public void deleteAccount(Integer id) {
        Account existingAccount = findAccountOrThrow(id);

        if (existingAccount.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException("Your account still have balance. You cannot do delete account operation!");
        }

        accountRepository.delete(existingAccount);
    }

    private Account findAccountOrThrow(Integer id) {
        return accountRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Account with id " + id + " was not found")
        );
    }
}
