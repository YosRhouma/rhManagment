package com.tekup.rh_management.dto;

import java.time.LocalDateTime;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class UserResponseDTO {
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String poste;
    private LocalDateTime dateEmbauche;
    private Double salaireBrut;
    private Double soldeConge;
    private LocalDateTime dateFinPeriodeEssai;
    private String role;
    private Long managerId;
    private String managerName;
}


