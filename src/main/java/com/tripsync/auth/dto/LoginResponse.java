package com.tripsync.auth.dto;
public record LoginResponse(

        String accessToken,
        String tokenType
) {
}