package com.bankingsystem.model.common;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class FixedDeposit {
    private int id;
    private String fdNumber;
    private int userId;
    private int accountId;
    private BigDecimal principalAmount;
    private BigDecimal interestRate;
    private int tenureMonths;
    private BigDecimal maturityAmount;
    private LocalDate maturityDate;
    private InterestPayout interestPayout;
    private boolean autoRenew;
    private FDStatus status;
    private LocalDateTime createdAt;

    public enum InterestPayout {
        MONTHLY("Monthly"),
        QUARTERLY("Quarterly"),
        MATURITY("At Maturity");

        private final String displayName;

        InterestPayout(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() { return displayName; }
    }

    public enum FDStatus {
        ACTIVE, MATURED, CLOSED, PREMATURE_CLOSED
    }

    public FixedDeposit() {
        this.status = FDStatus.ACTIVE;
        this.autoRenew = false;
        this.interestPayout = InterestPayout.MATURITY;
    }

    public FixedDeposit(String fdNumber, int userId, int accountId, BigDecimal principalAmount, 
                        BigDecimal interestRate, int tenureMonths) {
        this();
        this.fdNumber = fdNumber;
        this.userId = userId;
        this.accountId = accountId;
        this.principalAmount = principalAmount;
        this.interestRate = interestRate;
        this.tenureMonths = tenureMonths;
        this.maturityDate = LocalDate.now().plusMonths(tenureMonths);
        calculateMaturityAmount();
    }

    public void calculateMaturityAmount() {
        // Compound interest: A = P(1 + r/n)^(nt)
        // For quarterly compounding: n = 4
        BigDecimal rate = interestRate.divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP);
        BigDecimal n = BigDecimal.valueOf(4); // quarterly compounding
        BigDecimal t = BigDecimal.valueOf(tenureMonths).divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);
        
        BigDecimal base = BigDecimal.ONE.add(rate.divide(n, 10, RoundingMode.HALF_UP));
        double power = n.multiply(t).doubleValue();
        BigDecimal multiplier = BigDecimal.valueOf(Math.pow(base.doubleValue(), power));
        
        this.maturityAmount = principalAmount.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFdNumber() { return fdNumber; }
    public void setFdNumber(String fdNumber) { this.fdNumber = fdNumber; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }

    public BigDecimal getPrincipalAmount() { return principalAmount; }
    public void setPrincipalAmount(BigDecimal principalAmount) { this.principalAmount = principalAmount; }

    public BigDecimal getInterestRate() { return interestRate; }
    public void setInterestRate(BigDecimal interestRate) { this.interestRate = interestRate; }

    public int getTenureMonths() { return tenureMonths; }
    public void setTenureMonths(int tenureMonths) { this.tenureMonths = tenureMonths; }

    public BigDecimal getMaturityAmount() { return maturityAmount; }
    public void setMaturityAmount(BigDecimal maturityAmount) { this.maturityAmount = maturityAmount; }

    public LocalDate getMaturityDate() { return maturityDate; }
    public void setMaturityDate(LocalDate maturityDate) { this.maturityDate = maturityDate; }

    public InterestPayout getInterestPayout() { return interestPayout; }
    public void setInterestPayout(InterestPayout interestPayout) { this.interestPayout = interestPayout; }

    public boolean isAutoRenew() { return autoRenew; }
    public void setAutoRenew(boolean autoRenew) { this.autoRenew = autoRenew; }

    public FDStatus getStatus() { return status; }
    public void setStatus(FDStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public BigDecimal getInterestEarned() {
        return maturityAmount.subtract(principalAmount);
    }

    public long getDaysToMaturity() {
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), maturityDate);
    }

    public boolean isMatured() {
        return LocalDate.now().isAfter(maturityDate) || LocalDate.now().isEqual(maturityDate);
    }
}
