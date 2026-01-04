package com.bankingsystem.service;

import com.bankingsystem.dao.BeneficiaryDAO;
import com.bankingsystem.dao.AccountDAO;
import com.bankingsystem.model.common.Beneficiary;
import com.bankingsystem.model.account.Account;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class BeneficiaryService {
    private static BeneficiaryService instance;
    private final BeneficiaryDAO beneficiaryDAO;
    private final AccountDAO accountDAO;
    private final AccountService accountService;

    private BeneficiaryService() {
        this.beneficiaryDAO = new BeneficiaryDAO();
        this.accountDAO = new AccountDAO();
        this.accountService = AccountService.getInstance();
    }

    public static BeneficiaryService getInstance() {
        if (instance == null) {
            instance = new BeneficiaryService();
        }
        return instance;
    }

    public List<Beneficiary> getBeneficiaries(String userId) {
        return beneficiaryDAO.findByUserId(userId);
    }

    public List<Beneficiary> getFavoriteBeneficiaries(String userId) {
        return beneficiaryDAO.findFavoritesByUserId(userId);
    }

    public Optional<Beneficiary> getBeneficiaryById(String id) {
        return beneficiaryDAO.findById(id);
    }

    public BeneficiaryResult addBeneficiary(String userId, String name, String accountNumber, 
                                            String bankName, String ifscCode, String nickname) {
        // Validate inputs
        if (name == null || name.trim().isEmpty()) {
            return new BeneficiaryResult(false, "Name is required");
        }
        
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            return new BeneficiaryResult(false, "Account number is required");
        }

        if (bankName == null || bankName.trim().isEmpty()) {
            return new BeneficiaryResult(false, "Bank name is required");
        }

        // Check if beneficiary already exists
        List<Beneficiary> existing = beneficiaryDAO.findByUserId(userId);
        boolean exists = existing.stream()
                .anyMatch(b -> b.getAccountNumber().equals(accountNumber) && 
                              b.getBankName().equalsIgnoreCase(bankName));
        
        if (exists) {
            return new BeneficiaryResult(false, "Beneficiary already exists");
        }

        // Create beneficiary
        Beneficiary beneficiary = new Beneficiary();
        beneficiary.setUserId(userId);
        beneficiary.setName(name.trim());
        beneficiary.setAccountNumber(accountNumber.trim());
        beneficiary.setBankName(bankName.trim());
        beneficiary.setIfscCode(ifscCode != null ? ifscCode.trim() : null);
        beneficiary.setNickname(nickname != null ? nickname.trim() : null);
        beneficiary.setTransferLimit(new BigDecimal("50000.00"));

        beneficiary = beneficiaryDAO.save(beneficiary);

        return new BeneficiaryResult(true, "Beneficiary added successfully", beneficiary);
    }

    public boolean updateBeneficiary(Beneficiary beneficiary) {
        if (beneficiary.getId() == null || beneficiary.getId().isEmpty()) return false;
        beneficiaryDAO.update(beneficiary);
        return true;
    }

    public boolean deleteBeneficiary(String beneficiaryId) {
        Optional<Beneficiary> beneficiaryOpt = beneficiaryDAO.findById(beneficiaryId);
        if (beneficiaryOpt.isEmpty()) return false;
        
        beneficiaryDAO.delete(beneficiaryId);
        return true;
    }

    public boolean toggleFavorite(String beneficiaryId) {
        Optional<Beneficiary> beneficiaryOpt = beneficiaryDAO.findById(beneficiaryId);
        if (beneficiaryOpt.isEmpty()) return false;

        Beneficiary beneficiary = beneficiaryOpt.get();
        beneficiaryDAO.toggleFavorite(beneficiaryId, !beneficiary.isFavorite());
        return true;
    }

    public TransferResult transferToBeneficiary(String fromAccountId, String beneficiaryId, 
                                                 BigDecimal amount, String description) {
        Optional<Beneficiary> beneficiaryOpt = beneficiaryDAO.findById(beneficiaryId);
        if (beneficiaryOpt.isEmpty()) {
            return new TransferResult(false, "Beneficiary not found");
        }

        Beneficiary beneficiary = beneficiaryOpt.get();

        // Check transfer limit
        if (amount.compareTo(beneficiary.getTransferLimit()) > 0) {
            return new TransferResult(false, 
                    String.format("Amount exceeds beneficiary transfer limit of $%.2f", 
                            beneficiary.getTransferLimit()));
        }

        // Check if beneficiary account exists in our system (internal transfer)
        Optional<Account> toAccountOpt = accountDAO.findByAccountNumber(beneficiary.getAccountNumber());
        
        if (toAccountOpt.isPresent()) {
            // Internal transfer
            AccountService.TransactionResult result = accountService.transfer(
                    fromAccountId, toAccountOpt.get().getId(), amount, 
                    description != null ? description : "Transfer to " + beneficiary.getDisplayName());
            
            return new TransferResult(result.isSuccess(), result.getMessage());
        } else {
            // External transfer (simulated)
            AccountService.TransactionResult result = accountService.withdraw(
                    fromAccountId, amount, 
                    "External Transfer to " + beneficiary.getDisplayName() + " - " + beneficiary.getBankName());
            
            if (result.isSuccess()) {
                return new TransferResult(true, "Transfer initiated successfully. " +
                        "External transfers may take 1-2 business days.");
            }
            return new TransferResult(false, result.getMessage());
        }
    }

    // Result classes
    public static class BeneficiaryResult {
        private final boolean success;
        private final String message;
        private final Beneficiary beneficiary;

        public BeneficiaryResult(boolean success, String message) {
            this(success, message, null);
        }

        public BeneficiaryResult(boolean success, String message, Beneficiary beneficiary) {
            this.success = success;
            this.message = message;
            this.beneficiary = beneficiary;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public Beneficiary getBeneficiary() { return beneficiary; }
    }

    public static class TransferResult {
        private final boolean success;
        private final String message;

        public TransferResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
    }
}
