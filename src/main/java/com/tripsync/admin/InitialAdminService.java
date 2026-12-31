package com.tripsync.admin;

import com.tripsync.common.exceptions.BusinessException;
import com.tripsync.user.entity.AccountStatus;
import com.tripsync.user.entity.Role;
import com.tripsync.user.entity.User;
import com.tripsync.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class InitialAdminService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Value("${application.bootstrap.admin.enabled:false}")
    private boolean enabled;
    
    @Value("${application.bootstrap.admin.name}")
    private String name;
    
    @Value("${application.bootstrap.admin.email}")
    private String email;
    
    @Value("${application.bootstrap.admin.password}")
    private String password;
    
    
    @Transactional
    public void createInitialAdmin()
    {
        if(!enabled)
        {
            log.info("Initial admin creation is disabled");
            return;
        }
        
        if(userRepository.existsByRole(Role.ADMIN))
        {
            log.info("Admin already exists. skipping creation.");
            return;
        }
        
        validateAdminConfiguration();

        User admin = User.builder()
                .fullName(name)
                .email(email)
                .password(passwordEncoder.encode(password))
                .role(Role.ADMIN)
                .status(AccountStatus.ACTIVE)
                .build();
        userRepository.save(admin);
        log.info("Initial admin created successfully.");
    }

    private void validateAdminConfiguration() {

        if (name == null || name.isBlank()
                || email == null || email.isBlank()
                || password == null || password.isBlank()) {
            log.error("Initial admin configuration is incomplete");
            throw new BusinessException(
                    "Initial admin configuration is incomplete.",
                    HttpStatus.BAD_REQUEST
            );
        }
    }
}
