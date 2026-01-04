package com.bankingsystem.model.loan;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Loan {
    private String id;
    private String loanNumber;
    private String userId;
    private LoanType loanType;
    private BigDecimal principalAmount;
    private BigDecimal interestRate;
    private int tenureMonths;
    private BigDecimal emiAmount;
    private BigDecimal totalAmount;
    private BigDecimal amountPaid;
    private LocalDate nextEmiDate;
    private LoanStatus status;
    private String approvedBy;
    private LocalDateTime approvedAt;
    private LocalDateTime createdAt;

    // For display
    private String userName;

    public enum LoanType {
        PERSONAL("Personal Loan", 12.5),
        HOME("Home Loan", 8.5),
        CAR("Car Loan", 9.5),
        EDUCATION("Education Loan", 10.0),
        BUSINESS("Business Loan", 14.0),
        GOLD("Gold Loan", 7.5);

        private final String displayName;
        private final double defaultRate;

        LoanType(String displayName, double defaultRate) {
            this.displayName = displayName;
            this.defaultRate = defaultRate;
        }

        public String getDisplayName() { return displayName; }
        public double getDefaultRate() { return defaultRate; }
    }

    public enum LoanStatus {
        PENDING, APPROVED, REJECTED, ACTIVE, CLOSED, DEFAULTED
    }

    public Loan() {
        this.status = LoanStatus.PENDING;
        this.amountPaid = BigDecimal.ZERO;
    }

    public Loan(String loanNumber, String userId, LoanType loanType, BigDecimal principalAmount, int tenureMonths) {
        this();
        this.loanNumber = loanNumber;
        this.userId = userId;
        this.loanType = loanType;
        this.principalAmount = principalAmount;
        this.tenureMonths = tenureMonths;
        this.interestRate = BigDecimal.valueOf(loanType.getDefaultRate());
        calculateEMI();
    }

    public void calculateEMI() {
        // EMI = P * r * (1+r)^n / ((1+r)^n - 1)
        // where P = principal, r = monthly interest rate, n = tenure in months
        
        BigDecimal monthlyRate = interestRate.divide(BigDecimal.valueOf(1200), 10, RoundingMode.HALF_UP);
        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
        BigDecimal power = onePlusR.pow(tenureMonths);
        
        BigDecimal numerator = principalAmount.multiply(monthlyRate).multiply(power);
        BigDecimal denominator = power.subtract(BigDecimal.ONE);
        
        this.emiAmount = numerator.divide(denominator, 2, RoundingMode.HALF_UP);
        this.totalAmount = emiAmount.multiply(BigDecimal.valueOf(tenureMonths));
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getLoanNumber() { return loanNumber; }
    public void setLoanNumber(String loanNumber) { this.loanNumber = loanNumber; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public LoanType getLoanType() { return loanType; }
    public void setLoanType(LoanType loanType) { this.loanType = loanType; }

    public BigDecimal getPrincipalAmount() { return principalAmount; }
    public void setPrincipalAmount(BigDecimal principalAmount) { this.principalAmount = principalAmount; }

    public BigDecimal getInterestRate() { return interestRate; }
    public void setInterestRate(BigDecimal interestRate) { this.interestRate = interestRate; }

    public int getTenureMonths() { return tenureMonths; }
    public void setTenureMonths(int tenureMonths) { this.tenureMonths = tenureMonths; }

    public BigDecimal getEmiAmount() { return emiAmount; }
    public void setEmiAmount(BigDecimal emiAmount) { this.emiAmount = emiAmount; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }

    public LocalDate getNextEmiDate() { return nextEmiDate; }
    public void setNextEmiDate(LocalDate nextEmiDate) { this.nextEmiDate = nextEmiDate; }

    public LoanStatus getStatus() { return status; }
    public void setStatus(LoanStatus status) { this.status = status; }

    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }

    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public BigDecimal getOutstandingAmount() {
        return totalAmount.subtract(amountPaid);
    }

    public BigDecimal getTotalInterest() {
        return totalAmount.subtract(principalAmount);
    }

    public int getRemainingEMIs() {
        if (emiAmount.compareTo(BigDecimal.ZERO) == 0) return 0;
        return getOutstandingAmount().divide(emiAmount, 0, RoundingMode.CEILING).intValue();
    }

    public double getProgressPercentage() {
        if (totalAmount.compareTo(BigDecimal.ZERO) == 0) return 0;
        return amountPaid.divide(totalAmount, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).doubleValue();
    }
}
