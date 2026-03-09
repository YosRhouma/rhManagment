

package com.tekup.rh_management.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO pour les données utilisateur")
public class UserDTO {
    private String username;
    private String email;
    private String password;
    private String role;
    private String firstName;
    private String lastName;
    private String poste;
    private LocalDateTime dateEmbauche; // Format: "yyyy-MM-dd HH:mm:ss"
    private Double salaireBrut;
    private Double soldeConge;
    private LocalDateTime dateFinPeriodeEssai;

    @Schema(description = "ID du manager (obligatoire uniquement si role = EMPLOYEE)")
    private Long managerId;
}
