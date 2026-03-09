
package com.tekup.rh_management.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.tekup.rh_management.dto.AuthenticationRequest;
import com.tekup.rh_management.dto.AuthenticationResponse;
import com.tekup.rh_management.dto.RegisterRequest;
import com.tekup.rh_management.dto.RegisterResponse;
import com.tekup.rh_management.services.AuthenticationService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentification", description = "API pour authentification")
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a new user account with the provided information")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User registered successfully",
                    content = @Content(schema = @Schema(implementation = RegisterResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input or user already exists"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<RegisterResponse> register(@RequestBody RegisterRequest request) {
        try {
            System.out.println("=== DEBUG REGISTER ===");
            System.out.println("Received request: " + request);
            System.out.println("Username: " + request.getUsername());
            System.out.println("Email: " + request.getEmail());
            System.out.println("Role: " + request.getRole());
            System.out.println("ManagerId: " + request.getManagerId());
            System.out.println("======================");

            RegisterResponse response = authenticationService.register(request);
            return ResponseEntity.ok(response);
        } catch (com.tekup.rh_management.exceptions.AuthenticationException e) {
            System.out.println("=== AUTHENTICATION ERROR ===");
            System.out.println("Error: " + e.getMessage());
            System.out.println("=============================");

            RegisterResponse errorResponse = RegisterResponse.builder()
                .message("Registration failed: " + e.getMessage())
                .build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            System.out.println("=== UNEXPECTED ERROR IN REGISTER ===");
            System.out.println("Error type: " + e.getClass().getSimpleName());
            System.out.println("Error message: " + e.getMessage());
            e.printStackTrace();
            System.out.println("====================================");

            RegisterResponse errorResponse = RegisterResponse.builder()
                .message("Internal server error: " + e.getMessage())
                .build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user", description = "Authenticates a user and returns JWT tokens")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Authentication successful",
                    content = @Content(schema = @Schema(implementation = AuthenticationResponse.class))),
            @ApiResponse(responseCode = "401", description = "Invalid credentials"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<AuthenticationResponse> authenticate(@RequestBody AuthenticationRequest request) {
        return ResponseEntity.ok(authenticationService.authenticate(request));
    }
}