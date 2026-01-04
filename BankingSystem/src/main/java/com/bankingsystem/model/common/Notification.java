package com.bankingsystem.model.common;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Notification {
    private String id;
    private String userId;
    private String title;
    private String message;
    private NotificationType type;
    private boolean isRead;
    private LocalDateTime createdAt;

    public enum NotificationType {
        TRANSACTION("Transaction"),
        SECURITY("Security"),
        LOAN("Loan"),
        CARD("Card"),
        PROMOTION("Promotion"),
        ALERT("Alert"),
        REMINDER("Reminder"),
        SYSTEM("System");

        private final String displayName;

        NotificationType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() { return displayName; }
    }

    public Notification() {
        this.isRead = false;
        this.createdAt = LocalDateTime.now();
    }

    public Notification(String userId, String title, String message, NotificationType type) {
        this();
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.type = type;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public NotificationType getType() { return type; }
    public void setType(NotificationType type) { this.type = type; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getFormattedDate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt.toLocalDate().equals(now.toLocalDate())) {
            return "Today " + createdAt.format(DateTimeFormatter.ofPattern("HH:mm"));
        } else if (createdAt.toLocalDate().equals(now.toLocalDate().minusDays(1))) {
            return "Yesterday " + createdAt.format(DateTimeFormatter.ofPattern("HH:mm"));
        }
        return createdAt.format(DateTimeFormatter.ofPattern("MMM dd, HH:mm"));
    }

    public String getIcon() {
        return switch (type) {
            case TRANSACTION -> "💰";
            case SECURITY -> "🔒";
            case LOAN -> "📋";
            case CARD -> "💳";
            case PROMOTION -> "🎁";
            case ALERT -> "⚠️";
            case REMINDER -> "⏰";
            case SYSTEM -> "ℹ️";
        };
    }
}
