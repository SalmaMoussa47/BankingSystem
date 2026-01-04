package com.bankingsystem.service;

import com.bankingsystem.dao.LoanDAO;
import com.bankingsystem.dao.AccountDAO;
import com.bankingsystem.model.loan.Loan;
import com.bankingsystem.model.loan.Loan.LoanType;
import com.bankingsystem.model.loan.Loan.LoanStatus;
import com.bankingsystem.model.account.Account;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class LoanService {
    private static LoanService instance;
    private final LoanDAO loanDAO;
    private final AccountDAO accountDAO;
    private final AccountService accountService;
    private final NotificationService notificationService;

    private LoanService() {
        this.loanDAO = new LoanDAO();
        this.accountDAO = new AccountDAO();
        this.accountService = AccountService.getInstance();
        this.notificationService = NotificationService.getInstance();
    }

    public static LoanService getInstance() {
        if (instance == null) {
            instance = new LoanService();
        }
        return instance;
    }

    public List<Loan> getLoansByUserId(String userId) {
        return loanDAO.findByUserId(userId);
    }

    public Optional<Loan> getLoanById(String loanId) {
        return loanDAO.findById(loanId);
    }

    public LoanApplicationResult applyForLoan(String userId, LoanType loanType, 
                                               BigDecimal amount, int tenureMonths) {
        if (amount.compareTo(new BigDecimal("1000")) < 0) {
            return new LoanApplicationResult(false, "Minimum loan amount is $1,000");
        }
        
        if (amount.compareTo(new BigDecimal("1000000")) > 0) {
            return new LoanApplicationResult(false, "Maximum loan amount is $1,000,000");
        }

        if (tenureMonths < 6 || tenureMonths > 360) {
            return new LoanApplicationResult(false, "Loan tenure must be between 6 and 360 months");
        }

        Loan loan = new Loan();
        loan.setLoanNumber(loanDAO.generateLoanNumber());
        loan.setUserId(userId);
        loan.setLoanType(loanType);
        loan.setPrincipalAmount(amount);
        loan.setInterestRate(BigDecimal.valueOf(loanType.getDefaultRate()));
        loan.setTenureMonths(tenureMonths);
        loan.calculateEMI();
        loan.setStatus(LoanStatus.PENDING);

        loan = loanDAO.save(loan);

        notificationService.sendLoanNotification(userId,
                "Loan Application Submitted",
                String.format("Your %s application for $%.2f has been submitted. Loan #%s",
                        loanType.getDisplayName(), amount, loan.getLoanNumber()));

        return new LoanApplicationResult(true, "Loan application submitted successfully", loan);
    }

    public boolean approveLoan(String loanId, String approvedBy) {
        Optional<Loan> loanOpt = loanDAO.findById(loanId);
        if (loanOpt.isEmpty()) return false;

        Loan loan = loanOpt.get();
        if (loan.getStatus() != LoanStatus.PENDING) return false;

        List<Account> accounts = accountDAO.findByUserId(loan.getUserId());
        if (accounts.isEmpty()) return false;

        Account primaryAccount = accounts.get(0);

        loan.setStatus(LoanStatus.ACTIVE);
        loan.setApprovedBy(approvedBy);
        loan.setApprovedAt(LocalDateTime.now());
        loan.setNextEmiDate(LocalDate.now().plusMonths(1));
        loanDAO.update(loan);

        accountService.deposit(primaryAccount.getId(), loan.getPrincipalAmount(), 
                "Loan Disbursement - " + loan.getLoanNumber());

        notificationService.sendLoanNotification(loan.getUserId(),
                "Loan Approved!",
                String.format("Your loan #%s has been approved. $%.2f has been credited to your account.",
                        loan.getLoanNumber(), loan.getPrincipalAmount()));

        return true;
    }

    public boolean rejectLoan(String loanId, String reason) {
        Optional<Loan> loanOpt = loanDAO.findById(loanId);
        if (loanOpt.isEmpty()) return false;

        Loan loan = loanOpt.get();
        if (loan.getStatus() != LoanStatus.PENDING) return false;

        loan.setStatus(LoanStatus.REJECTED);
        loanDAO.update(loan);

        notificationService.sendLoanNotification(loan.getUserId(),
                "Loan Application Update",
                String.format("Your loan #%s application was not approved. Reason: %s",
                        loan.getLoanNumber(), reason));

        return true;
    }

    public PaymentResult payEMI(String loanId, String fromAccountId) {
        Optional<Loan> loanOpt = loanDAO.findById(loanId);
        if (loanOpt.isEmpty()) {
            return new PaymentResult(false, "Loan not found");
        }

        Loan loan = loanOpt.get();
        if (loan.getStatus() != LoanStatus.ACTIVE) {
            return new PaymentResult(false, "Loan is not active");
        }

        BigDecimal emiAmount = loan.getEmiAmount();
        BigDecimal outstanding = loan.getOutstandingAmount();
        BigDecimal paymentAmount = outstanding.compareTo(emiAmount) < 0 ? outstanding : emiAmount;

        AccountService.TransactionResult result = accountService.withdraw(
                fromAccountId, paymentAmount, "EMI Payment - " + loan.getLoanNumber());

        if (!result.isSuccess()) {
            return new PaymentResult(false, result.getMessage());
        }

        loan.setAmountPaid(loan.getAmountPaid().add(paymentAmount));
        
        if (loan.getAmountPaid().compareTo(loan.getTotalAmount()) >= 0) {
            loan.setStatus(LoanStatus.CLOSED);
            notificationService.sendLoanNotification(loan.getUserId(),
                    "Loan Closed",
                    String.format("Congratulations! Your loan #%s has been fully paid off.",
                            loan.getLoanNumber()));
        } else {
            loan.setNextEmiDate(loan.getNextEmiDate().plusMonths(1));
        }
        
        loanDAO.update(loan);

        return new PaymentResult(true, "EMI payment successful", paymentAmount);
    }

    public PaymentResult prepayLoan(String loanId, String fromAccountId, BigDecimal amount) {
        Optional<Loan> loanOpt = loanDAO.findById(loanId);
        if (loanOpt.isEmpty()) {
            return new PaymentResult(false, "Loan not found");
        }

        Loan loan = loanOpt.get();
        if (loan.getStatus() != LoanStatus.ACTIVE) {
            return new PaymentResult(false, "Loan is not active");
        }

        BigDecimal outstanding = loan.getOutstandingAmount();
        if (amount.compareTo(outstanding) > 0) {
            amount = outstanding;
        }

        AccountService.TransactionResult result = accountService.withdraw(
                fromAccountId, amount, "Loan Prepayment - " + loan.getLoanNumber());

        if (!result.isSuccess()) {
            return new PaymentResult(false, result.getMessage());
        }

        loan.setAmountPaid(loan.getAmountPaid().add(amount));
        
        if (loan.getAmountPaid().compareTo(loan.getTotalAmount()) >= 0) {
            loan.setStatus(LoanStatus.CLOSED);
            notificationService.sendLoanNotification(loan.getUserId(),
                    "Loan Closed",
                    String.format("Your loan #%s has been fully paid off.", loan.getLoanNumber()));
        }
        
        loanDAO.update(loan);

        return new PaymentResult(true, "Prepayment successful", amount);
    }

    public EMICalculation calculateEMI(BigDecimal principal, BigDecimal annualRate, int tenureMonths) {
        BigDecimal monthlyRate = annualRate.divide(BigDecimal.valueOf(1200), 10, RoundingMode.HALF_UP);
        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
        BigDecimal power = onePlusR.pow(tenureMonths);
        
        BigDecimal numerator = principal.multiply(monthlyRate).multiply(power);
        BigDecimal denominator = power.subtract(BigDecimal.ONE);
        
        BigDecimal emi = numerator.divide(denominator, 2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = emi.multiply(BigDecimal.valueOf(tenureMonths));
        BigDecimal totalInterest = totalAmount.subtract(principal);

        return new EMICalculation(emi, totalAmount, totalInterest);
    }

    public List<Loan> getAllLoans() {
        return loanDAO.findAll();
    }

    public List<Loan> getPendingLoans() {
        return loanDAO.findByStatus(LoanStatus.PENDING);
    }

    public int getPendingLoanCount() {
        return loanDAO.getPendingLoanCount();
    }

    public BigDecimal getTotalActiveLoans() {
        return loanDAO.getTotalActiveLoans();
    }

    public static class LoanApplicationResult {
        private final boolean success;
        private final String message;
        private final Loan loan;

        public LoanApplicationResult(boolean success, String message) {
            this(success, message, null);
        }

        public LoanApplicationResult(boolean success, String message, Loan loan) {
            this.success = success;
            this.message = message;
            this.loan = loan;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public Loan getLoan() { return loan; }
    }

    public static class PaymentResult {
        private final boolean success;
        private final String message;
        private final BigDecimal amountPaid;

        public PaymentResult(boolean success, String message) {
            this(success, message, BigDecimal.ZERO);
        }

        public PaymentResult(boolean success, String message, BigDecimal amountPaid) {
            this.success = success;
            this.message = message;
            this.amountPaid = amountPaid;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public BigDecimal getAmountPaid() { return amountPaid; }
    }

    public static class EMICalculation {
        private final BigDecimal emi;
        private final BigDecimal totalAmount;
        private final BigDecimal totalInterest;

        public EMICalculation(BigDecimal emi, BigDecimal totalAmount, BigDecimal totalInterest) {
            this.emi = emi;
            this.totalAmount = totalAmount;
            this.totalInterest = totalInterest;
        }

        public BigDecimal getEmi() { return emi; }
        public BigDecimal getTotalAmount() { return totalAmount; }
        public BigDecimal getTotalInterest() { return totalInterest; }
    }
}
