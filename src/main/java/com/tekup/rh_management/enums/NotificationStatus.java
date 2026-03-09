package com.tekup.rh_management.enums;

public enum NotificationStatus {
    UNREAD("Non lue"),
    READ("Lue"),
    ARCHIVED("Archivée");
    
    private final String description;
    
    NotificationStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
