package com.tripsync.user.controller;

import com.tripsync.auth.security.SecurityUtils;
import com.tripsync.common.response.ApiResponse;
import com.tripsync.user.dto.ChangePasswordRequest;
import com.tripsync.user.dto.UserResponse;
import com.tripsync.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/user")
public class UserController {
    private final UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<UserResponse> getUserProfile(){
        Long currentUserId = SecurityUtils.getCurrentUserId();

        return ResponseEntity.ok(userService.getUserById(currentUserId));
    }

    @PatchMapping("/change-password")
    public ResponseEntity<ApiResponse> changePassword(@Valid @RequestBody ChangePasswordRequest request){
        String email = SecurityUtils.getCurrentUserEmail();
        ApiResponse response = userService.changePassword(email,request);

        return ResponseEntity.ok(response);
    }

}