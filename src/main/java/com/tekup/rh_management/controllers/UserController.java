package com.tekup.rh_management.controllers;


import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.tekup.rh_management.dto.UserDTO;
import com.tekup.rh_management.dto.UserResponseDTO;
import com.tekup.rh_management.entities.User;
import com.tekup.rh_management.exceptions.UserNotFoundException;
import com.tekup.rh_management.services.IUserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v0/users")
public class UserController {
    
    private final IUserService userService;

    public UserController(IUserService userService) {
        this.userService = userService;
    }


   @PostMapping
public ResponseEntity<?> createUser(@Valid @RequestBody UserDTO userDTO) {
    try {
        User createdUser = userService.createUser(userDTO);

        UserResponseDTO responseDTO = new UserResponseDTO(
            createdUser.getUsername(),
            createdUser.getEmail(),
            createdUser.getFirstname(),
            createdUser.getLastname(),
            createdUser.getPoste(),
            createdUser.getDateEmbauche(),
            createdUser.getSalaireBrut(),
            createdUser.getSoldeConge(),
            createdUser.getDateFinPeriodeEssai(),
            createdUser.getRole() != null ? createdUser.getRole().getName() : null,
            createdUser.getManager() != null ? createdUser.getManager().getId() : null,
            createdUser.getManager() != null ? createdUser.getManager().getUsername() : null
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    } catch (IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
    }
}


    @GetMapping
    @Operation(summary = "Récupérer tous les utilisateurs", description = "Récupère la liste de tous les utilisateurs")
    @ApiResponse(responseCode = "200", description = "Liste des utilisateurs récupérée avec succès")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/paginated")
    @Operation(summary = "Récupérer les utilisateurs avec pagination", description = "Récupère une page d'utilisateurs")
    @ApiResponse(responseCode = "200", description = "Page d'utilisateurs récupérée avec succès")
    public ResponseEntity<Page<User>> getAllUsersPaginated(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC)
            @Parameter(description = "Paramètres de pagination") Pageable pageable) {
        Page<User> users = userService.getAllUsers(pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un utilisateur par ID", description = "Récupère un utilisateur spécifique par son ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Utilisateur trouvé",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = User.class))),
        @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé")
    })
    public ResponseEntity<User> getUserById(
            @PathVariable 
            @Parameter(description = "ID de l'utilisateur") Long id) {
        try {
            User user = userService.getUserById(id);
            return ResponseEntity.ok(user);
        } catch (UserNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/username/{username}")
    @Operation(summary = "Récupérer un utilisateur par nom d'utilisateur", description = "Récupère un utilisateur par son nom d'utilisateur")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Utilisateur trouvé"),
        @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé")
    })
    public ResponseEntity<User> getUserByUsername(
            @PathVariable 
            @Parameter(description = "Nom d'utilisateur") String username) {
        Optional<User> user = userService.getUserByUsername(username);
        return user.map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Récupérer un utilisateur par email", description = "Récupère un utilisateur par son email")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Utilisateur trouvé"),
        @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé")
    })
    public ResponseEntity<User> getUserByEmail(
            @PathVariable 
            @Parameter(description = "Email de l'utilisateur") String email) {
        Optional<User> user = userService.getUserByEmail(email);
        return user.map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }

    
    @PutMapping("/{id}")
@Operation(summary = "Update user", description = "Updates an existing user")
@ApiResponses(value = {
    @ApiResponse(responseCode = "200", description = "User updated successfully",
                 content = @Content(schema = @Schema(implementation = UserDTO.class))),
    @ApiResponse(responseCode = "400", description = "Invalid input"),
    @ApiResponse(responseCode = "404", description = "User not found"),
    @ApiResponse(responseCode = "409", description = "Email or username already exists")
})
public ResponseEntity<UserDTO> updateUser(
        @PathVariable @Parameter(description = "User ID") Long id,
        @Valid @RequestBody @Parameter(description = "Updated user data") UserDTO userDTO) {
    try {
        User updatedUser = userService.updateUser(id, userDTO);
        UserDTO responseDTO = convertToDto(updatedUser);
        return ResponseEntity.ok(responseDTO);
    } catch (UserNotFoundException e) {
        return ResponseEntity.notFound().build();
    } catch (IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(null);
    }
}

private UserDTO convertToDto(User user) {
    UserDTO dto = new UserDTO();
    dto.setUsername(user.getUsername());
    dto.setEmail(user.getEmail());
    dto.setFirstName(user.getFirstname());
    dto.setLastName(user.getLastname());
    dto.setPoste(user.getPoste());
    dto.setDateEmbauche(user.getDateEmbauche());
    dto.setSalaireBrut(user.getSalaireBrut());
    dto.setSoldeConge(user.getSoldeConge());
    if (user.getDateFinPeriodeEssai() != null) {
        dto.setDateFinPeriodeEssai(user.getDateFinPeriodeEssai());
    }
    dto.setRole(user.getRole() != null ? user.getRole().getName() : null);
    dto.setManagerId(user.getManager() != null ? user.getManager().getId() : null);
    return dto;
}

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un utilisateur", description = "Supprime un utilisateur du système")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Utilisateur supprimé avec succès"),
        @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé")
    })
    public ResponseEntity<Void> deleteUser(
            @PathVariable 
            @Parameter(description = "ID de l'utilisateur à supprimer") Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.noContent().build();
        } catch (UserNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/role/{roleName}")
    @Operation(summary = "Récupérer les utilisateurs par rôle", description = "Récupère tous les utilisateurs ayant un rôle spécifique")
    @ApiResponse(responseCode = "200", description = "Liste des utilisateurs avec le rôle spécifié")
    public ResponseEntity<List<User>> getUsersByRole(
            @PathVariable 
            @Parameter(description = "Nom du rôle") String roleName) {
        List<User> users = userService.getUsersByRole(roleName);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/search")
    @Operation(summary = "Rechercher des utilisateurs", description = "Recherche des utilisateurs par nom ou prénom")
    @ApiResponse(responseCode = "200", description = "Résultats de recherche")
    public ResponseEntity<List<User>> searchUsers(
            @RequestParam 
            @Parameter(description = "Terme de recherche") String searchTerm) {
        List<User> users = userService.searchUsersByName(searchTerm);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/exists/email/{email}")
    @Operation(summary = "Vérifier l'existence d'un email", description = "Vérifie si un email existe déjà dans le système")
    @ApiResponse(responseCode = "200", description = "Résultat de la vérification")
    public ResponseEntity<Boolean> existsByEmail(
            @PathVariable 
            @Parameter(description = "Email à vérifier") String email) {
        boolean exists = userService.existsByEmail(email);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/exists/username/{username}")
    @Operation(summary = "Vérifier l'existence d'un nom d'utilisateur", description = "Vérifie si un nom d'utilisateur existe déjà dans le système")
    @ApiResponse(responseCode = "200", description = "Résultat de la vérification")
    public ResponseEntity<Boolean> existsByUsername(
            @PathVariable
            @Parameter(description = "Nom d'utilisateur à vérifier") String username) {
        boolean exists = userService.existsByUsername(username);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/managers")
    @Operation(summary = "Récupérer tous les managers", description = "Récupère la liste de tous les utilisateurs avec le rôle MANAGER")
    @ApiResponse(responseCode = "200", description = "Liste des managers récupérée avec succès")
    public ResponseEntity<List<User>> getAllManagers() {
        List<User> managers = userService.getAllManagers();
        return ResponseEntity.ok(managers);
    }
}