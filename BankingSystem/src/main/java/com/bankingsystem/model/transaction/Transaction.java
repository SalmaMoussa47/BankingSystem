package com.bankingsystem.model.transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    private String id;
    private String transactionId;
    private String fromAccountId;
    private String toAccountId;
    private TransactionType transactionType;
    private BigDecimal amount;
    private String currency;
    private String description;
    private TransactionStatus status;
    private String referenceNumber;
    private LocalDateTime createdAt;

    // For display purposes
    private String fromAccountNumber;
    private String toAccountNumber;

    public enum TransactionType {
        DEPOSIT("Deposit"),
        WITHDRAWAL("Withdrawal"),
        TRANSFER("Transfer"),
        BILL_PAYMENT("Bill Payment"),
        LOAN_DISBURSEMENT("Loan Disbursement"),
        LOAN_REPAYMENT("Loan Repayment"),
        FD_CREATION("Fixed Deposit"),
        FD_MATURITY("FD Maturity"),
        INTEREST_CREDIT("Interest Credit"),
        REFUND("Refund"),
        CARD_PAYMENT("Card Payment");

        private final String displayName;

        TransactionType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public enum TransactionStatus {
        PENDING, COMPLETED, FAILED, CANCELLED, REVERSED
    }

    public Transaction() {
        this.currency = "USD";
        this.status = TransactionStatus.COMPLETED;
        this.createdAt = LocalDateTime.now();
    }

    public Transaction(String transactionId, TransactionType type, BigDecimal amount) {
        this();
        this.transactionId = transactionId;
        this.transactionType = type;
        this.amount = amount;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getFromAccountId() { return fromAccountId; }
    public void setFromAccountId(String fromAccountId) { this.fromAccountId = fromAccountId; }

    public String getToAccountId() { return toAccountId; }
    public void setToAccountId(String toAccountId) { this.toAccountId = toAccountId; }

    public TransactionType getTransactionType() { return transactionType; }
    public void setTransactionType(TransactionType transactionType) { this.transactionType = transactionType; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public TransactionStatus getStatus() { return status; }
    public void setStatus(TransactionStatus status) { this.status = status; }

    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getFromAccountNumber() { return fromAccountNumber; }
    public void setFromAccountNumber(String fromAccountNumber) { this.fromAccountNumber = fromAccountNumber; }

    public String getToAccountNumber() { return toAccountNumber; }
    public void setToAccountNumber(String toAccountNumber) { this.toAccountNumber = toAccountNumber; }

    public String getFormattedAmount() {
        String sign = isDebit() ? "-" : "+";
        return String.format("%s%s %.2f", sign, currency, amount);
    }

    public String getFormattedDate() {
        return createdAt.format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm"));
    }

    public boolean isDebit() {
        return transactionType == TransactionType.WITHDRAWAL ||
               transactionType == TransactionType.TRANSFER ||
               transactionType == TransactionType.BILL_PAYMENT ||
               transactionType == TransactionType.LOAN_REPAYMENT ||
               transactionType == TransactionType.FD_CREATION ||
               transactionType == TransactionType.CARD_PAYMENT;
    }

    public boolean isCredit() {
        return !isDebit();
    }
}
