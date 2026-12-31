package com.tripsync.user.controller;

import com.tripsync.common.response.ApiResponse;
import com.tripsync.user.dto.AdminResetPasswordRequest;
import com.tripsync.user.dto.UpdateUserRequest;
import com.tripsync.user.dto.UpdateUserStatusRequest;
import com.tripsync.user.dto.UserResponse;
import com.tripsync.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/users")
public class AdminUserController {
    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasAuthority('admin:read')")
    public ResponseEntity<List<UserResponse>> getAllUsers(){
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasAuthority('admin:read')")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long userId){
        return ResponseEntity.ok(userService.getUserById(userId));
    }

    @PatchMapping("/{userId}")
    @PreAuthorize("hasAuthority('admin:update')")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long userId,
                                                   @Valid @RequestBody UpdateUserRequest request){
        return ResponseEntity.ok(userService.updateUser(userId,request));
    }

    @PatchMapping("/{userId}/status")
    @PreAuthorize("hasAuthority('admin:update')")
    public ResponseEntity<UserResponse> updateUserStatus(@PathVariable Long userId,
                                                         @Valid @RequestBody UpdateUserStatusRequest request){
        return ResponseEntity.ok(userService.updateUserStatus(userId,request.status()));

    }
    @PatchMapping("/{userId}/reset-password")
    @PreAuthorize("hasAuthority('admin:update')")
    public ResponseEntity<ApiResponse> resetPassword(@PathVariable Long userId,
                                                     @Valid @RequestBody AdminResetPasswordRequest request){
        ApiResponse response = userService.resetPassword(userId,request.newPassword());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasAuthority('admin:delete')")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable Long userId){
        ApiResponse response = userService.deleteUser(userId);
        return ResponseEntity.ok(response);
    }
}