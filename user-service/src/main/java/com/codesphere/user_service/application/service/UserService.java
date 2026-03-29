package com.codesphere.user_service.application.service;

import com.codesphere.user_service.application.dto.request.CreateUserRequest;
import com.codesphere.user_service.application.dto.request.UpdateUserRequest;
import com.codesphere.user_service.application.dto.response.UserResponse;

import java.util.List;

public interface UserService {

    UserResponse createUser(CreateUserRequest request);

    UserResponse getUserById(Long id);

    UserResponse getUserByUsername(String username);

    UserResponse getUserByEmail(String email);

    List<UserResponse> getAllUsers();

    UserResponse updateUser(Long id, UpdateUserRequest request);

    void deleteUser(Long id);

    UserResponse updateUserStatus(Long id, String status);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    long getActiveUserCount();
}