package com.tripsync.auth.service;

import com.tripsync.auth.dto.LoginRequest;
import com.tripsync.auth.dto.LoginResponse;

public interface AuthService {

    LoginResponse loginUser(LoginRequest request);
}
