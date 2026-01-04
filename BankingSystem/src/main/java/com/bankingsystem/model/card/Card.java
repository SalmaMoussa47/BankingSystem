package com.bankingsystem.model.card;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Card {
    private String id;
    private String cardNumber;
    private String userId;
    private String accountId;
    private CardType cardType;
    private String cardName;
    private String cvv;
    private String pin;
    private LocalDate expiryDate;
    private BigDecimal dailyLimit;
    private boolean internationalEnabled;
    private CardStatus status;
    private LocalDateTime createdAt;

    // For display
    private String accountNumber;

    public enum CardType {
        DEBIT("Debit Card"),
        CREDIT("Credit Card"),
        PREPAID("Prepaid Card"),
        VIRTUAL("Virtual Card");

        private final String displayName;

        CardType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() { return displayName; }
    }

    public enum CardStatus {
        ACTIVE, INACTIVE, BLOCKED, EXPIRED, CANCELLED
    }

    public Card() {
        this.status = CardStatus.ACTIVE;
        this.dailyLimit = new BigDecimal("5000.00");
        this.internationalEnabled = false;
    }

    public Card(String cardNumber, String userId, String accountId, CardType cardType) {
        this();
        this.cardNumber = cardNumber;
        this.userId = userId;
        this.accountId = accountId;
        this.cardType = cardType;
        this.expiryDate = LocalDate.now().plusYears(5);
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getAccountId() { return accountId; }
    public void setAccountId(String accountId) { this.accountId = accountId; }

    public CardType getCardType() { return cardType; }
    public void setCardType(CardType cardType) { this.cardType = cardType; }

    public String getCardName() { return cardName; }
    public void setCardName(String cardName) { this.cardName = cardName; }

    public String getCvv() { return cvv; }
    public void setCvv(String cvv) { this.cvv = cvv; }

    public String getPin() { return pin; }
    public void setPin(String pin) { this.pin = pin; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public BigDecimal getDailyLimit() { return dailyLimit; }
    public void setDailyLimit(BigDecimal dailyLimit) { this.dailyLimit = dailyLimit; }

    public boolean isInternationalEnabled() { return internationalEnabled; }
    public void setInternationalEnabled(boolean internationalEnabled) { this.internationalEnabled = internationalEnabled; }

    public CardStatus getStatus() { return status; }
    public void setStatus(CardStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getMaskedCardNumber() {
        if (cardNumber == null || cardNumber.length() < 4) {
            return cardNumber;
        }
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }

    public String getFormattedExpiry() {
        return expiryDate.format(DateTimeFormatter.ofPattern("MM/yy"));
    }

    public boolean isExpired() {
        return LocalDate.now().isAfter(expiryDate);
    }

    public boolean isActive() {
        return status == CardStatus.ACTIVE && !isExpired();
    }
}
