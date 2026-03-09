package com.tekup.rh_management.services;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tekup.rh_management.dto.AuthenticationRequest;
import com.tekup.rh_management.dto.AuthenticationResponse;
import com.tekup.rh_management.dto.RegisterRequest;
import com.tekup.rh_management.dto.RegisterResponse;
import com.tekup.rh_management.dto.UsernameCheckResponse;
import com.tekup.rh_management.entities.Role;
import com.tekup.rh_management.entities.User;
import com.tekup.rh_management.exceptions.AuthenticationException;
import com.tekup.rh_management.repositories.RoleRepository;
import com.tekup.rh_management.repositories.UserRepository;
import com.tekup.rh_management.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Override
    public RegisterResponse register(RegisterRequest request) {
        // Check if user already exists
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new AuthenticationException("Username already exists");
        }
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new AuthenticationException("Email already exists");
        }

        // Create user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Set role (single role)
        Role userRole;
        if (request.getRole() != null && !request.getRole().isEmpty()) {
            userRole = roleRepository.findByName(request.getRole())
                    .orElseGet(() -> {
                        Role newRole = new Role();
                        newRole.setName(request.getRole());
                        return roleRepository.save(newRole);
                    });
        } else {
            // Default role if none specified
            userRole = roleRepository.findByName("ROLE_EMPLOYEE")
                    .orElseGet(() -> {
                        Role newRole = new Role();
                        newRole.setName("ROLE_EMPLOYEE");
                        return roleRepository.save(newRole);
                    });
        }
        user.setRole(userRole);

        String roleName = userRole.getName();
        if ("ROLE_EMPLOYEE".equals(roleName)) {
            if (request.getManagerId() == null) {
                throw new AuthenticationException("Un manager est obligatoire pour les employés");
            }

            User manager = userRepository.findById(request.getManagerId())
                    .orElseThrow(() -> new AuthenticationException("Manager not found with id: " + request.getManagerId()));

            // Vérifier que le manager a bien le rôle MANAGER
            if (manager.getRole() == null || !"ROLE_MANAGER".equals(manager.getRole().getName())) {
                throw new AuthenticationException("L'utilisateur spécifié n'est pas un manager");
            }

            user.setManager(manager);
        }

        userRepository.save(user);

        return RegisterResponse.builder()
                .message("User registered successfully")
                .build();
    }

    @Override
    public UsernameCheckResponse checkUsernameAvailability(String username) {
        boolean isAvailable = !userRepository.findByUsername(username).isPresent();
        
        return UsernameCheckResponse.builder()
                .username(username)
                .available(isAvailable)
                .message(isAvailable ? "Username is available" : "Username already exists")
                .build();
    }

    @Override
    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByUsernameWithRoles(request.getUsername())
                .orElseThrow(() -> new AuthenticationException("User not found"));

        String jwtToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return AuthenticationResponse.builder()
                .token(jwtToken)
                .refreshToken(refreshToken)
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(user.getRole() != null ? user.getRole().getName() : "")
                .build();
    }
} 