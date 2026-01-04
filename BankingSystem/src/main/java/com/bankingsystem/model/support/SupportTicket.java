package com.bankingsystem.model.support;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SupportTicket {
    private int id;
    private String ticketNumber;
    private int userId;
    private String subject;
    private String description;
    private TicketCategory category;
    private TicketPriority priority;
    private TicketStatus status;
    private Integer assignedTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // For display
    private String userName;
    private String assignedToName;

    public enum TicketCategory {
        ACCOUNT("Account Issues"),
        TRANSACTION("Transaction Issues"),
        CARD("Card Issues"),
        LOAN("Loan Queries"),
        TECHNICAL("Technical Support"),
        FEEDBACK("Feedback"),
        OTHER("Other");

        private final String displayName;

        TicketCategory(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() { return displayName; }
    }

    public enum TicketPriority {
        LOW, MEDIUM, HIGH, URGENT
    }

    public enum TicketStatus {
        OPEN, IN_PROGRESS, RESOLVED, CLOSED, REOPENED
    }

    public SupportTicket() {
        this.priority = TicketPriority.MEDIUM;
        this.status = TicketStatus.OPEN;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public SupportTicket(String ticketNumber, int userId, String subject, String description, TicketCategory category) {
        this();
        this.ticketNumber = ticketNumber;
        this.userId = userId;
        this.subject = subject;
        this.description = description;
        this.category = category;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTicketNumber() { return ticketNumber; }
    public void setTicketNumber(String ticketNumber) { this.ticketNumber = ticketNumber; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public TicketCategory getCategory() { return category; }
    public void setCategory(TicketCategory category) { this.category = category; }

    public TicketPriority getPriority() { return priority; }
    public void setPriority(TicketPriority priority) { this.priority = priority; }

    public TicketStatus getStatus() { return status; }
    public void setStatus(TicketStatus status) { this.status = status; }

    public Integer getAssignedTo() { return assignedTo; }
    public void setAssignedTo(Integer assignedTo) { this.assignedTo = assignedTo; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getAssignedToName() { return assignedToName; }
    public void setAssignedToName(String assignedToName) { this.assignedToName = assignedToName; }

    public String getFormattedCreatedAt() {
        return createdAt.format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm"));
    }

    public String getPriorityColor() {
        return switch (priority) {
            case LOW -> "#28a745";
            case MEDIUM -> "#ffc107";
            case HIGH -> "#fd7e14";
            case URGENT -> "#dc3545";
        };
    }

    public String getStatusColor() {
        return switch (status) {
            case OPEN -> "#007bff";
            case IN_PROGRESS -> "#ffc107";
            case RESOLVED -> "#28a745";
            case CLOSED -> "#6c757d";
            case REOPENED -> "#fd7e14";
        };
    }
}
