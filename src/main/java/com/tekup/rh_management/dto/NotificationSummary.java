package com.tekup.rh_management.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Résumé des notifications d'un utilisateur")
public class NotificationSummary {
    
    @Schema(description = "Nombre total de notifications", example = "25")
    private long totalNotifications;
    
    @Schema(description = "Nombre de notifications non lues", example = "5")
    private long unreadNotifications;
    
    @Schema(description = "Nombre de notifications lues", example = "20")
    private long readNotifications;
    
    @Schema(description = "Nombre de notifications archivées", example = "0")
    private long archivedNotifications;
    
    @Schema(description = "Pourcentage de notifications lues", example = "80.0")
    private double readPercentage;
}
