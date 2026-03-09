package com.tekup.rh_management.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Requête pour créer une nouvelle notification")
public class NotificationRequest {
    
    @NotBlank(message = "Le type de notification est obligatoire")
    @Schema(description = "Type de notification", example = "CUSTOM_MESSAGE")
    private String type;
    
    @NotBlank(message = "Le titre est obligatoire")
    @Schema(description = "Titre de la notification", example = "Message important")
    private String title;
    
    @NotBlank(message = "Le message est obligatoire")
    @Schema(description = "Contenu du message", example = "Ceci est un message important pour vous.")
    private String message;
    
    @NotNull(message = "L'ID du destinataire est obligatoire")
    @Schema(description = "ID de l'utilisateur destinataire", example = "5")
    private Long recipientId;
    
    @Schema(description = "ID de la demande de congé associée (optionnel)", example = "10")
    private Long congeId;
    
    @Schema(description = "Métadonnées additionnelles au format JSON (optionnel)", 
            example = "{\"priority\": \"high\", \"category\": \"urgent\"}")
    private String metadata;
}
