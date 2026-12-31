package com.tripsync.common.response;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ApiResponse {
    private Boolean success;
    private String timestamp;
    private String status;
    private Integer statusCode;
}
