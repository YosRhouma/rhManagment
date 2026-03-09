package com.tekup.rh_management.controllers;

import com.tekup.rh_management.dto.NotificationRequest;
import com.tekup.rh_management.dto.NotificationResponse;
import com.tekup.rh_management.dto.NotificationSummary;
import com.tekup.rh_management.services.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Notifications", description = "API pour la gestion des notifications")
@SecurityRequirement(name = "bearerAuth")
public class NotificationController {
    
    private final NotificationService notificationService;
    
    @PostMapping
    @Operation(summary = "Créer une notification", description = "Crée et envoie une nouvelle notification à un utilisateur")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Notification créée avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Destinataire non trouvé")
    })
    public ResponseEntity<NotificationResponse> createNotification(
            @Valid @RequestBody NotificationRequest request,
            @RequestParam(required = false) Long senderId) {
        try {
            NotificationResponse response = notificationService.createNotification(request, senderId);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            log.error("Erreur lors de la création de notification: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping
    @Operation(summary = "Récupérer les notifications", description = "Récupère toutes les notifications d'un utilisateur")
    @ApiResponse(responseCode = "200", description = "Liste des notifications récupérée avec succès")
    public ResponseEntity<List<NotificationResponse>> getMyNotifications(
            @RequestParam(required = false) Long userId) {
        try {
            List<NotificationResponse> notifications = notificationService.getUserNotifications(userId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des notifications: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/paginated")
    @Operation(summary = "Récupérer les notifications avec pagination", description = "Récupère les notifications d'un utilisateur avec pagination")
    @ApiResponse(responseCode = "200", description = "Page de notifications récupérée avec succès")
    public ResponseEntity<Page<NotificationResponse>> getMyNotificationsPaginated(
            @RequestParam(required = false) Long userId,
            Pageable pageable) {
        try {
            Page<NotificationResponse> notifications = notificationService.getUserNotifications(userId, pageable);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des notifications paginées: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/unread")
    @Operation(summary = "Récupérer les notifications non lues", description = "Récupère toutes les notifications non lues d'un utilisateur")
    @ApiResponse(responseCode = "200", description = "Liste des notifications non lues récupérée avec succès")
    public ResponseEntity<List<NotificationResponse>> getUnreadNotifications(
            @RequestParam(required = false) Long userId) {
        try {
            List<NotificationResponse> notifications = notificationService.getUnreadNotifications(userId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des notifications non lues: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/summary")
    @Operation(summary = "Récupérer le résumé des notifications", description = "Récupère un résumé statistique des notifications d'un utilisateur")
    @ApiResponse(responseCode = "200", description = "Résumé des notifications récupéré avec succès")
    public ResponseEntity<NotificationSummary> getNotificationSummary(
            @RequestParam(required = false) Long userId) {
        try {
            NotificationSummary summary = notificationService.getNotificationSummary(userId);
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération du résumé des notifications: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/{id}/read")
    @Operation(summary = "Marquer comme lue", description = "Marque une notification spécifique comme lue")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notification marquée comme lue"),
            @ApiResponse(responseCode = "404", description = "Notification non trouvée")
    })
    public ResponseEntity<NotificationResponse> markAsRead(
            @PathVariable @Parameter(description = "ID de la notification") Long id,
            @RequestParam(required = false) Long userId) {
        try {
            NotificationResponse response = notificationService.markAsRead(id, userId);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Erreur lors du marquage de notification comme lue: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/mark-all-read")
    @Operation(summary = "Marquer toutes comme lues", description = "Marque toutes les notifications d'un utilisateur comme lues")
    @ApiResponse(responseCode = "200", description = "Toutes les notifications marquées comme lues")
    public ResponseEntity<String> markAllAsRead(
            @RequestParam(required = false) Long userId) {
        try {
            int updatedCount = notificationService.markAllAsRead(userId);
            return ResponseEntity.ok(updatedCount + " notifications marquées comme lues");
        } catch (Exception e) {
            log.error("Erreur lors du marquage de toutes les notifications comme lues: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }



    @GetMapping("/test/public")
    @Operation(summary = "Test public endpoint", description = "Test endpoint that doesn't require authentication")
    @ApiResponse(responseCode = "200", description = "Test successful")
    public ResponseEntity<Map<String, Object>> testPublic() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Public endpoint working");
        response.put("timestamp", java.time.LocalDateTime.now());
        return ResponseEntity.ok(response);
    }
}
