package com.tripsync.user.service.ServiceImpl;

import com.tripsync.common.exceptions.BusinessException;
import com.tripsync.common.exceptions.UserExistsWithEmailException;
import com.tripsync.common.exceptions.UserNotFoundException;
import com.tripsync.common.response.ApiResponse;
import com.tripsync.user.dto.ChangePasswordRequest;
import com.tripsync.user.dto.RegisterRequest;
import com.tripsync.user.dto.UpdateUserRequest;
import com.tripsync.user.dto.UserResponse;
import com.tripsync.user.entity.AccountStatus;
import com.tripsync.user.entity.Role;
import com.tripsync.user.entity.User;
import com.tripsync.user.repository.UserRepository;
import com.tripsync.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponse register(RegisterRequest request){
        String email = request.email().trim();

        if (userRepository.findByEmail(email).isPresent()){
            throw new UserExistsWithEmailException("user already exists with this email : "+ email);
        }

        User user = User.builder()
                .fullName(request.fullName())
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .status(AccountStatus.ACTIVE)
                .build();

        User savedUser = userRepository.save(user);
        return toUserResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers(){
        return userRepository.findAll()
                .stream()
                .map(this::toUserResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id){
        User user = userRepository.findById(id)
                .orElseThrow(()->
                        new UserNotFoundException("User not found with user id : " + id)
                        );
        return toUserResponse(user);
    }

    @Override
    @Transactional
    public ApiResponse changePassword(String email, ChangePasswordRequest request){
        User user = userRepository.findByEmail(email)
                .orElseThrow(()->
                        new UserNotFoundException("User not found with user email : " + email)
                );

        if (user.getStatus()!=AccountStatus.ACTIVE){
            throw new BusinessException("Account is not active" , HttpStatus.FORBIDDEN);
        }

        if (!passwordEncoder.matches(request.currentPassword(),user.getPassword())){
            throw new BusinessException("Current password is incorrect" , HttpStatus.BAD_REQUEST);
        }

        if (passwordEncoder.matches(request.newPassword(), user.getPassword())){
            throw new BusinessException("New password must be different from current password", HttpStatus.BAD_REQUEST);
        }


        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        return ApiResponse.builder()
                .success(true)
                .timestamp(Instant.now().toString())
                .status(HttpStatus.OK.name())
                .statusCode(HttpStatus.OK.value())
                .build();
    }

    @Override
    @Transactional
    public ApiResponse resetPassword(Long id,String newPassword){

        User user = userRepository.findById(id)
                .orElseThrow(()->
                        new UserNotFoundException("User not found with user id : " + id)
                );

        if (user.getRole()==Role.ADMIN){
            throw new BusinessException("Admin password cannot be reset through this endpoint", HttpStatus.FORBIDDEN);
        }

        if (passwordEncoder.matches(newPassword,user.getPassword())){
            throw new BusinessException("New password must be different from current password" , HttpStatus.BAD_REQUEST);
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return ApiResponse.builder()
                .success(true)
                .timestamp(Instant.now().toString())
                .status(HttpStatus.OK.name())
                .statusCode(HttpStatus.OK.value())
                .build();
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request){
        User user = userRepository.findById(id)
                .orElseThrow(()->
                        new UserNotFoundException("User not found with user id : " + id)
                );

        String email = request.email().trim();

        // checking exiting user with the email, which we want to update
        userRepository.findByEmail(email)
                .filter(existingUser->!existingUser.getId().equals(user.getId()))
                .ifPresent(existingUser->{
                    throw new BusinessException("Email is already registered" , HttpStatus.CONFLICT);
                });
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        User savedUser = userRepository.save(user);
        return toUserResponse(savedUser);
    }

    @Override
    @Transactional
    public UserResponse updateUserStatus(Long id, AccountStatus status){
        User user = userRepository.findById(id)
                .orElseThrow(()->
                        new UserNotFoundException("User not found with user id : " + id)
                );

        if (user.getRole()==Role.ADMIN){
            throw new BusinessException("Admin account status cannot be changed here", HttpStatus.FORBIDDEN);
        }
        user.setStatus(status);
        User savedUser = userRepository.save(user);
        return toUserResponse(savedUser);
    }

    @Override
    @Transactional
    public ApiResponse deleteUser(Long id){
        User user = userRepository.findById(id)
                .orElseThrow(()->
                        new UserNotFoundException("User not found with user id : " + id)
                );

        if (user.getRole()==Role.ADMIN){
            throw new BusinessException("Admin accounts cannot be deleted through this endpoint", HttpStatus.FORBIDDEN);
        }
        userRepository.delete(user);
        return ApiResponse.builder()
                .success(true)
                .timestamp(Instant.now().toString())
                .status(HttpStatus.OK.name())
                .statusCode(HttpStatus.OK.value())
                .build();
    }

    private UserResponse toUserResponse(User user){
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus()
        );
    }
}