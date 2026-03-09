package com.tekup.rh_management.enums;

public enum CongeStatus {

    PENDING("En attente de validation du manager"),
    
    ACCEPTED_BY_MANAGER("Acceptée par le manager, en attente de validation RH"),
    
    REJECTED_BY_MANAGER("Rejetée par le manager"),
    
    APPROVED_BY_RH("Approuvée par les RH"),

    REJECTED_BY_RH("Rejetée par les RH");
    
    private final String description;
    
    CongeStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
    
    public boolean canBeValidatedByManager() {
        return this == PENDING;
    }

    public boolean canBeValidatedByRH() {
        return this == ACCEPTED_BY_MANAGER;
    }

    public boolean isFinal() {
        return this == REJECTED_BY_MANAGER || 
               this == APPROVED_BY_RH || 
               this == REJECTED_BY_RH;
    }
}
