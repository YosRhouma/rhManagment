package com.tekup.rh_management.dto;
import java.util.Optional;
import java.util.Set;

import com.tekup.rh_management.entities.Role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthenticationResponse {
    private String token;
    private String refreshToken;
    private String username;
    private String email;
    private String roles;
} 