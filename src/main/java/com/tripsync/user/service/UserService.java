package com.tripsync.user.service;

import com.tripsync.common.response.ApiResponse;
import com.tripsync.user.dto.ChangePasswordRequest;
import com.tripsync.user.dto.RegisterRequest;
import com.tripsync.user.dto.UpdateUserRequest;
import com.tripsync.user.dto.UserResponse;
import com.tripsync.user.entity.AccountStatus;

import java.util.List;

public interface UserService {

    UserResponse register(RegisterRequest request);

    List<UserResponse> getAllUsers();

    UserResponse getUserById(Long id);

    ApiResponse changePassword(String email, ChangePasswordRequest request);

    ApiResponse resetPassword(Long id,String newPassword);

    UserResponse updateUser(Long id, UpdateUserRequest request);

    UserResponse updateUserStatus(Long id, AccountStatus status);

    ApiResponse deleteUser(Long id);


}
