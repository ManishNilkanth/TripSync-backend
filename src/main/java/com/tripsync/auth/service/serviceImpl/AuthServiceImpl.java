package com.tripsync.auth.service.serviceImpl;

import com.tripsync.auth.dto.LoginRequest;
import com.tripsync.auth.dto.LoginResponse;
import com.tripsync.auth.security.JwtService;
import com.tripsync.auth.service.AuthService;
import com.tripsync.exceptions.BusinessException;
import com.tripsync.exceptions.UserNotFoundException;
import com.tripsync.user.entity.User;
import com.tripsync.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    @Override
    public LoginResponse loginUser(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        User user = (User) authentication.getPrincipal();

        String accessToken = jwtService.generateToken(user);
        return new LoginResponse(accessToken,"bearer");
    }
}
