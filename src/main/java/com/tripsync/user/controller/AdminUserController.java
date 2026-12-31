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

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('admin:read')")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id){
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('admin:update')")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id,
                                                   @Valid @RequestBody UpdateUserRequest request){
        return ResponseEntity.ok(userService.updateUser(id,request));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('admin:update')")
    public ResponseEntity<UserResponse> updateUserStatus(@PathVariable Long id,
                                                         @Valid @RequestBody UpdateUserStatusRequest request){
        return ResponseEntity.ok(userService.updateUserStatus(id,request.status()));

    }
    @PatchMapping("/{id}/reset-password")
    @PreAuthorize("hasAuthority('admin:update')")
    public ResponseEntity<ApiResponse> resetPassword(@PathVariable Long id,
                                                     @Valid @RequestBody AdminResetPasswordRequest request){
        ApiResponse response = userService.resetPassword(id,request.newPassword());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('admin:delete')")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable Long id){
        ApiResponse response = userService.deleteUser(id);
        return ResponseEntity.ok(response);
    }
}