package com.tekup.rh_management.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tekup.rh_management.dto.CongeRequest;
import com.tekup.rh_management.dto.CongeResponse;
import com.tekup.rh_management.dto.CongeValidationRequest;
import com.tekup.rh_management.entities.User;
import com.tekup.rh_management.services.ICongesService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth/conges")
@RequiredArgsConstructor
@Tag(name = "Congés", description = "API de gestion des demandes de congés")
@SecurityRequirement(name = "bearer authentication")
public class CongesController {
    
    private final ICongesService congesService;
    

    @PostMapping
    @PreAuthorize("hasRole('EMPLOYEE') or hasRole('MANAGER')")
    @Operation(summary = "Créer une demande de congé",
               description = "Permet à un employé ou un manager de créer une nouvelle demande de congé")
    @ApiResponse(responseCode = "201", description = "Demande de congé créée avec succès")
    @ApiResponse(responseCode = "400", description = "Données invalides ou conflit de dates")
    @ApiResponse(responseCode = "403", description = "Accès refusé - rôle EMPLOYEE ou MANAGER requis")
    public ResponseEntity<CongeResponse> createCongeRequest(
            @Valid @RequestBody CongeRequest request,
            @AuthenticationPrincipal User currentUser,
            Authentication authentication) {
        CongeResponse response = congesService.createCongeRequest(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my-conges")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Obtenir mes demandes de congé",
               description = "Permet à un utilisateur de voir ses demandes de congé (filtrage automatique basé sur le token JWT)")
    public ResponseEntity<List<CongeResponse>> getMyConges(
            @AuthenticationPrincipal User currentUser,
            Authentication authentication) {
        List<CongeResponse> conges = congesService.getCongesByEmployee(currentUser);
        return ResponseEntity.ok(conges);
    }


    @GetMapping("/pending-manager")
    @PreAuthorize("@customSecurity.canViewPendingManagerConges(authentication)")
    @Operation(summary = "Obtenir les demandes en attente de validation manager",
               description = "Permet à un manager de voir les demandes en attente de sa validation (vérification du rôle MANAGER via token JWT)")
    public ResponseEntity<List<CongeResponse>> getPendingCongesForManager(Authentication authentication) {
        List<CongeResponse> conges = congesService.getPendingCongesForManager();
        return ResponseEntity.ok(conges);
    }

    @GetMapping("/pending-rh")
    @PreAuthorize("@customSecurity.canViewPendingRHConges(authentication)")
    @Operation(summary = "Obtenir les demandes en attente de validation RH",
               description = "Permet aux RH de voir les demandes en attente de validation finale (vérification du rôle RH via token JWT)")
    public ResponseEntity<List<CongeResponse>> getPendingCongesForRH(Authentication authentication) {
        List<CongeResponse> conges = congesService.getPendingCongesForRH();
        return ResponseEntity.ok(conges);
    }
    
    @PostMapping("/{congeId}/validate-manager")
    @Operation(summary = "Valider une demande en tant que manager",
               description = "Permet à un manager d'approuver ou rejeter une demande de congé")
    @ApiResponse(responseCode = "200", description = "Demande validée avec succès")
    @ApiResponse(responseCode = "404", description = "Demande de congé non trouvée")
    @ApiResponse(responseCode = "400", description = "Demande ne peut pas être validée dans son état actuel")
    public ResponseEntity<CongeResponse> validateByManager(
            @Parameter(description = "ID de la demande de congé") @PathVariable Long congeId,
            @Valid @RequestBody CongeValidationRequest validation,
            @AuthenticationPrincipal User currentUser,
            Authentication authentication) {
        CongeResponse response = congesService.validateByManager(congeId, validation, currentUser);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{congeId}/validate-rh")
    @Operation(summary = "Valider une demande en tant que RH",
               description = "Permet aux RH d'approuver ou rejeter définitivement une demande de congé")
    @ApiResponse(responseCode = "200", description = "Demande validée avec succès")
    @ApiResponse(responseCode = "404", description = "Demande de congé non trouvée")
    @ApiResponse(responseCode = "400", description = "Demande ne peut pas être validée dans son état actuel")
    public ResponseEntity<CongeResponse> validateByRH(
            @Parameter(description = "ID de la demande de congé") @PathVariable Long congeId,
            @Valid @RequestBody CongeValidationRequest validation,
            @AuthenticationPrincipal User currentUser,
            Authentication authentication) {
        CongeResponse response = congesService.validateByRH(congeId, validation, currentUser);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{congeId}")
    @Operation(summary = "Obtenir une demande de congé par ID",
               description = "Permet d'obtenir les détails d'une demande de congé spécifique")
    public ResponseEntity<CongeResponse> getCongeById(
            @Parameter(description = "ID de la demande de congé") @PathVariable Long congeId,
            Authentication authentication) {
        CongeResponse response = congesService.getCongeById(congeId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    @Operation(summary = "Obtenir toutes les demandes de congé",
               description = "Permet aux RH de voir toutes les demandes de congé du système")
    public ResponseEntity<List<CongeResponse>> getAllConges(Authentication authentication) {
        List<CongeResponse> conges = congesService.getAllConges();
        return ResponseEntity.ok(conges);
    }
}