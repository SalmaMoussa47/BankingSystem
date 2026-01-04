package com.bankingsystem.model.common;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Beneficiary {
    private String id;
    private String userId;
    private String name;
    private String nickname;
    private String accountNumber;
    private String bankName;
    private String ifscCode;
    private boolean isFavorite;
    private BigDecimal transferLimit;
    private String status;
    private LocalDateTime createdAt;

    public Beneficiary() {
        this.isFavorite = false;
        this.transferLimit = new BigDecimal("50000.00");
        this.status = "ACTIVE";
    }

    public Beneficiary(String userId, String name, String accountNumber, String bankName) {
        this();
        this.userId = userId;
        this.name = name;
        this.accountNumber = accountNumber;
        this.bankName = bankName;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }

    public String getIfscCode() { return ifscCode; }
    public void setIfscCode(String ifscCode) { this.ifscCode = ifscCode; }

    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }

    public BigDecimal getTransferLimit() { return transferLimit; }
    public void setTransferLimit(BigDecimal transferLimit) { this.transferLimit = transferLimit; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getDisplayName() {
        return nickname != null && !nickname.isEmpty() ? nickname : name;
    }

    public String getMaskedAccountNumber() {
        if (accountNumber == null || accountNumber.length() < 4) {
            return accountNumber;
        }
        return "****" + accountNumber.substring(accountNumber.length() - 4);
    }
}
