package com.tripsync.auth.security;

import com.tripsync.user.entity.User;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;


@NoArgsConstructor
public class SecurityUtils {

    private static User getCurrentUser()
    {
        Authentication authentication = SecurityContextHolder
                .getContext().getAuthentication();

        if(authentication == null ||
                !authentication.isAuthenticated() ||
                !(authentication.getPrincipal() instanceof User))
        {
            throw new IllegalStateException("No authenticated user found");
        }

        return (User) authentication.getPrincipal();
    }

    public static Long getCurrentUserId()
    {
        return getCurrentUser().getId();
    }

    public static String getCurrentUserEmail()
    {
        return getCurrentUser().getEmail();
    }
}
