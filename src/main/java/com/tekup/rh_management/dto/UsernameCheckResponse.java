package com.tekup.rh_management.dto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UsernameCheckResponse {
    private String username;
    private boolean available;
    private String message;
} 