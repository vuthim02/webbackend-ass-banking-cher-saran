package com.example.spring.repository;

import com.example.spring.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Integer> {
    Optional<Account> findById(Integer id);

    boolean existsByAccountName(String name);

    boolean existsByAccountNameAndIdNot(String name, Integer id);
}
