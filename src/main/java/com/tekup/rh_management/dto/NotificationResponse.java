package com.tekup.rh_management.dto;

import com.tekup.rh_management.enums.NotificationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Réponse contenant les détails d'une notification")
public class NotificationResponse {
    
    @Schema(description = "ID unique de la notification")
    private Long id;
    
    @Schema(description = "Type de notification")
    private String type;
    
    @Schema(description = "Titre de la notification")
    private String title;
    
    @Schema(description = "Contenu du message")
    private String message;
    
    @Schema(description = "Statut de la notification")
    private NotificationStatus status;
    
    @Schema(description = "Date de création")
    private LocalDateTime createdAt;
    
    @Schema(description = "Date de lecture (si lue)")
    private LocalDateTime readAt;
    
    @Schema(description = "Date d'envoi")
    private LocalDateTime sentAt;
    
    @Schema(description = "ID du destinataire")
    private Long recipientId;
    
    @Schema(description = "Nom d'utilisateur du destinataire")
    private String recipientUsername;
    
    @Schema(description = "ID de l'expéditeur")
    private Long senderId;
    
    @Schema(description = "Nom d'utilisateur de l'expéditeur")
    private String senderUsername;
    
    @Schema(description = "ID de la demande de congé associée")
    private Long congeId;
    
    @Schema(description = "Type de congé")
    private String congeType;
    
    @Schema(description = "Métadonnées additionnelles")
    private String metadata;
    
    @Schema(description = "Indique si la notification est lue")
    private boolean isRead;
    
    @Schema(description = "Indique si la notification est récente ")
    private boolean isRecent;
}
