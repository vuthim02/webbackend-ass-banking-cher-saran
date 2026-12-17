package com.example.spring.controller;

import com.example.spring.dto.user.UpdateUserRequest;
import com.example.spring.dto.user.UserRequest;
import com.example.spring.dto.user.UserResponse;
import com.example.spring.service.interfaces.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping
    public List<UserResponse> fetchAllUsers() {
        return userService.index();
    }

    @GetMapping("/{id}")
    public UserResponse getUserById(@PathVariable Integer id) {
        return userService.show(id);
    }

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@Valid @RequestBody UserRequest request) {
        return userService.store(request);
    }

    @PatchMapping("/{id}/update")
    public UserResponse updateUser(@PathVariable Integer id, @Valid @RequestBody UpdateUserRequest request) {
        return userService.update(id, request);
    }

    @DeleteMapping("/{id}/delete")
    public Map<String, String> deleteUser(@PathVariable Integer id) {
        userService.destroy(id);

        return Map.of(
                "status", "Success",
                "message", "User has been deleted successfully!"
        );
    }
}
