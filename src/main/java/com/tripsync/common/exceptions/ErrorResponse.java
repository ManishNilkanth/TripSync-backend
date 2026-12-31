package com.tripsync.common.exceptions;

import lombok.*;
import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ErrorResponse {

    private Boolean success;
    private String timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
}