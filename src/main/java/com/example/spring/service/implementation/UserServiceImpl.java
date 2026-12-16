package com.example.spring.service.implementation;

import com.example.spring.dto.user.UpdateUserRequest;
import com.example.spring.dto.user.UserRequest;
import com.example.spring.dto.user.UserResponse;
import com.example.spring.model.User;
import com.example.spring.exception.DuplicateResourceException;
import com.example.spring.exception.ResourceNotFoundException;
import com.example.spring.repository.UserRepository;
import com.example.spring.service.interfaces.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public List<UserResponse> index() {
        return userRepository
                .findAll()
                .stream()
                .map(UserResponse::fromEntity)
                .toList();
    }

    @Override
    public UserResponse show(Integer id) {
        return UserResponse.fromEntity(findOrFail(id));
    }

    @Override
    public UserResponse store(UserRequest request) {
        checkDuplicateResourceOnCreation(request);

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(request.email().toLowerCase().trim());
        user.setPhoneNumber(request.phoneNumber().trim());

        return UserResponse.fromEntity(userRepository.save(user));
    }

    @Override
    public UserResponse update(Integer id, UpdateUserRequest request) {
        checkDuplicateResourceOnUpdate(request, id);

        final User existingUser = findOrFail(id);

        if (request.fullName() != null) {
            existingUser.setFullName(request.fullName().trim());
        }

        if (request.email() != null) {
            existingUser.setEmail(request.email().toLowerCase().trim());
        }

        if (request.phoneNumber() != null) {
            existingUser.setPhoneNumber(request.phoneNumber().trim());
        }

        return UserResponse.fromEntity(userRepository.save(existingUser));
    }

    @Override
    public void destroy(Integer id) {
        final User existingUser = findOrFail(id);

        userRepository.delete(existingUser);
    }

    private User findOrFail(Integer id) {
        return userRepository
                .findById(id)
                .orElseThrow(
                        () -> new ResourceNotFoundException("User with id " + id + " was not found")
                );
    }

    private void checkDuplicateResourceOnCreation(UserRequest request) {
        if (userRepository.existsByEmail(request.email().toLowerCase().trim())) {
            throw new DuplicateResourceException(request.email() + " is already taken");
        } else if (userRepository.existsByPhoneNumber(request.phoneNumber().trim())) {
            throw new DuplicateResourceException(request.phoneNumber() + " is already taken");
        }
    }

    private void checkDuplicateResourceOnUpdate(UpdateUserRequest request, Integer id) {
        if (request.email() != null && userRepository.existsByEmailAndIdNot(request.email().toLowerCase().trim(), id )) {
            throw new DuplicateResourceException(request.email() + " is already taken");
        }

        if (request.phoneNumber() != null && userRepository.existsByPhoneNumberAndIdNot(request.phoneNumber().trim(), id)) {
            throw new DuplicateResourceException(request.phoneNumber() + " is already taken");
        }
    }
}
