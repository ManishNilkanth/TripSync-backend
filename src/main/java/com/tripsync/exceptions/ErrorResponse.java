package com.tripsync.exceptions;

import lombok.*;
import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ErrorResponse {

    private Boolean success;
    private Instant timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
}