package com.example.spring.service.interfaces;

import com.example.spring.dto.user.UpdateUserRequest;
import com.example.spring.dto.user.UserRequest;
import com.example.spring.dto.user.UserResponse;

import java.util.List;

public interface UserService {
     List<UserResponse> index();

     UserResponse show(Integer id);

     UserResponse store(UserRequest request);

     UserResponse update(Integer id, UpdateUserRequest request);

     void destroy(Integer id);
}
