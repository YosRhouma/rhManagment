package com.tekup.rh_management.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tekup.rh_management.enums.CongeStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CongeResponse {
    
    private Long id;
    private String type;
    private int nombreJours;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private CongeStatus status;
    private String motif;

    private Long employeeId;
    private String employeeName;
    private String employeeEmail;

    private Long managerId;
    private String managerName;
    private LocalDateTime managerValidatedAt;
    private String managerComment;

    private Long rhId;
    private String rhName;
    private LocalDateTime rhValidatedAt;
    private String rhComment;

    private LocalDateTime createdAt;

    private String statusDescription;
}
