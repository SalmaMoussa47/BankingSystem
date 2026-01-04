package com.bankingsystem.model.account;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Account {
    private String id;
    private String accountNumber;
    private String userId;
    private AccountType accountType;
    private BigDecimal balance;
    private String currency;
    private BigDecimal interestRate;
    private AccountStatus status;
    private BigDecimal dailyLimit;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // For display purposes
    private String ownerName;

    public enum AccountType {
        SAVINGS("Savings Account"),
        CHECKING("Checking Account"),
        FIXED_DEPOSIT("Fixed Deposit"),
        RECURRING_DEPOSIT("Recurring Deposit"),
        CURRENT("Current Account");

        private final String displayName;

        AccountType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public enum AccountStatus {
        ACTIVE, INACTIVE, FROZEN, CLOSED, PENDING_APPROVAL
    }

    public Account() {
        this.balance = BigDecimal.ZERO;
        this.currency = "USD";
        this.interestRate = BigDecimal.ZERO;
        this.status = AccountStatus.ACTIVE;
        this.dailyLimit = new BigDecimal("10000.00");
    }

    public Account(String accountNumber, String userId, AccountType accountType) {
        this();
        this.accountNumber = accountNumber;
        this.userId = userId;
        this.accountType = accountType;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public AccountType getAccountType() { return accountType; }
    public void setAccountType(AccountType accountType) { this.accountType = accountType; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public BigDecimal getInterestRate() { return interestRate; }
    public void setInterestRate(BigDecimal interestRate) { this.interestRate = interestRate; }

    public AccountStatus getStatus() { return status; }
    public void setStatus(AccountStatus status) { this.status = status; }

    public BigDecimal getDailyLimit() { return dailyLimit; }
    public void setDailyLimit(BigDecimal dailyLimit) { this.dailyLimit = dailyLimit; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public String getFormattedBalance() {
        return String.format("%s %.2f", currency, balance);
    }

    public String getMaskedAccountNumber() {
        if (accountNumber == null || accountNumber.length() < 4) {
            return accountNumber;
        }
        return "****" + accountNumber.substring(accountNumber.length() - 4);
    }

    public boolean canWithdraw(BigDecimal amount) {
        return balance.compareTo(amount) >= 0 && amount.compareTo(dailyLimit) <= 0;
    }

    public void deposit(BigDecimal amount) {
        this.balance = this.balance.add(amount);
    }

    public boolean withdraw(BigDecimal amount) {
        if (canWithdraw(amount)) {
            this.balance = this.balance.subtract(amount);
            return true;
        }
        return false;
    }
}
