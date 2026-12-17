package com.example.spring.repository;

import com.example.spring.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {
     boolean existsByEmail(String email);
     boolean existsByPhoneNumber(String phoneNumber);
     boolean existsByEmailAndIdNot(String email, Integer id);
     boolean existsByPhoneNumberAndIdNot(String phoneNumber, Integer id);
}
