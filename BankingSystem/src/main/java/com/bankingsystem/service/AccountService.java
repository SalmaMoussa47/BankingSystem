package com.bankingsystem.service;

import com.bankingsystem.dao.AccountDAO;
import com.bankingsystem.dao.TransactionDAO;
import com.bankingsystem.model.account.Account;
import com.bankingsystem.model.account.Account.AccountType;
import com.bankingsystem.model.account.Account.AccountStatus;
import com.bankingsystem.model.transaction.Transaction;
import com.bankingsystem.model.transaction.Transaction.TransactionType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class AccountService {
    private static AccountService instance;
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;
    private final NotificationService notificationService;

    private AccountService() {
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
        this.notificationService = NotificationService.getInstance();
    }

    public static AccountService getInstance() {
        if (instance == null) {
            instance = new AccountService();
        }
        return instance;
    }

    public List<Account> getAccountsByUserId(String userId) {
        return accountDAO.findByUserId(userId);
    }

    public Optional<Account> getAccountById(String accountId) {
        return accountDAO.findById(accountId);
    }

    public Optional<Account> getAccountByNumber(String accountNumber) {
        return accountDAO.findByAccountNumber(accountNumber);
    }

    public Account createAccount(String userId, AccountType accountType) {
        Account account = new Account();
        account.setAccountNumber(accountDAO.generateAccountNumber());
        account.setUserId(userId);
        account.setAccountType(accountType);
        account.setBalance(BigDecimal.ZERO);
        
        BigDecimal interestRate = switch (accountType) {
            case SAVINGS -> new BigDecimal("3.5");
            case CHECKING -> new BigDecimal("0.5");
            case CURRENT -> new BigDecimal("0.0");
            default -> new BigDecimal("0.0");
        };
        account.setInterestRate(interestRate);
        
        return accountDAO.save(account);
    }

    public TransactionResult deposit(String accountId, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return new TransactionResult(false, "Amount must be greater than zero");
        }

        Optional<Account> accountOpt = accountDAO.findById(accountId);
        if (accountOpt.isEmpty()) {
            return new TransactionResult(false, "Account not found");
        }

        Account account = accountOpt.get();
        if (account.getStatus() != AccountStatus.ACTIVE) {
            return new TransactionResult(false, "Account is not active");
        }

        BigDecimal newBalance = account.getBalance().add(amount);
        accountDAO.updateBalance(accountId, newBalance);

        Transaction transaction = new Transaction();
        transaction.setTransactionId(transactionDAO.generateTransactionId());
        transaction.setToAccountId(accountId);
        transaction.setTransactionType(TransactionType.DEPOSIT);
        transaction.setAmount(amount);
        transaction.setDescription(description != null ? description : "Cash Deposit");
        transactionDAO.save(transaction);

        notificationService.sendTransactionNotification(account.getUserId(), 
                "Deposit Successful", 
                String.format("$%.2f deposited to account %s", amount, account.getMaskedAccountNumber()));

        return new TransactionResult(true, "Deposit successful", transaction);
    }

    public TransactionResult withdraw(String accountId, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return new TransactionResult(false, "Amount must be greater than zero");
        }

        Optional<Account> accountOpt = accountDAO.findById(accountId);
        if (accountOpt.isEmpty()) {
            return new TransactionResult(false, "Account not found");
        }

        Account account = accountOpt.get();
        if (account.getStatus() != AccountStatus.ACTIVE) {
            return new TransactionResult(false, "Account is not active");
        }

        if (account.getBalance().compareTo(amount) < 0) {
            return new TransactionResult(false, "Insufficient balance");
        }

        BigDecimal newBalance = account.getBalance().subtract(amount);
        accountDAO.updateBalance(accountId, newBalance);

        Transaction transaction = new Transaction();
        transaction.setTransactionId(transactionDAO.generateTransactionId());
        transaction.setFromAccountId(accountId);
        transaction.setTransactionType(TransactionType.WITHDRAWAL);
        transaction.setAmount(amount);
        transaction.setDescription(description != null ? description : "Cash Withdrawal");
        transactionDAO.save(transaction);

        notificationService.sendTransactionNotification(account.getUserId(), 
                "Withdrawal Successful", 
                String.format("$%.2f withdrawn from account %s", amount, account.getMaskedAccountNumber()));

        if (newBalance.compareTo(new BigDecimal("100")) < 0) {
            notificationService.sendAlertNotification(account.getUserId(),
                    "Low Balance Alert",
                    String.format("Your account %s balance is low: $%.2f", 
                            account.getMaskedAccountNumber(), newBalance));
        }

        return new TransactionResult(true, "Withdrawal successful", transaction);
    }

    public TransactionResult transfer(String fromAccountId, String toAccountId, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return new TransactionResult(false, "Amount must be greater than zero");
        }

        if (fromAccountId.equals(toAccountId)) {
            return new TransactionResult(false, "Cannot transfer to the same account");
        }

        Optional<Account> fromAccountOpt = accountDAO.findById(fromAccountId);
        Optional<Account> toAccountOpt = accountDAO.findById(toAccountId);

        if (fromAccountOpt.isEmpty()) {
            return new TransactionResult(false, "Source account not found");
        }
        if (toAccountOpt.isEmpty()) {
            return new TransactionResult(false, "Destination account not found");
        }

        Account fromAccount = fromAccountOpt.get();
        Account toAccount = toAccountOpt.get();

        if (fromAccount.getStatus() != AccountStatus.ACTIVE) {
            return new TransactionResult(false, "Source account is not active");
        }
        if (toAccount.getStatus() != AccountStatus.ACTIVE) {
            return new TransactionResult(false, "Destination account is not active");
        }

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            return new TransactionResult(false, "Insufficient balance");
        }

        accountDAO.updateBalance(fromAccountId, fromAccount.getBalance().subtract(amount));
        accountDAO.updateBalance(toAccountId, toAccount.getBalance().add(amount));

        Transaction transaction = new Transaction();
        transaction.setTransactionId(transactionDAO.generateTransactionId());
        transaction.setFromAccountId(fromAccountId);
        transaction.setToAccountId(toAccountId);
        transaction.setTransactionType(TransactionType.TRANSFER);
        transaction.setAmount(amount);
        transaction.setDescription(description != null ? description : "Fund Transfer");
        transactionDAO.save(transaction);

        notificationService.sendTransactionNotification(fromAccount.getUserId(),
                "Transfer Sent",
                String.format("$%.2f transferred to account %s", amount, toAccount.getMaskedAccountNumber()));

        notificationService.sendTransactionNotification(toAccount.getUserId(),
                "Transfer Received",
                String.format("$%.2f received from account %s", amount, fromAccount.getMaskedAccountNumber()));

        return new TransactionResult(true, "Transfer successful", transaction);
    }

    public void updateAccountStatus(String accountId, AccountStatus status) {
        accountDAO.updateStatus(accountId, status);
    }

    public void updateDailyLimit(String accountId, BigDecimal newLimit) {
        Optional<Account> accountOpt = accountDAO.findById(accountId);
        if (accountOpt.isPresent()) {
            Account account = accountOpt.get();
            account.setDailyLimit(newLimit);
            accountDAO.update(account);
        }
    }

    public BigDecimal getTotalBalance(String userId) {
        return accountDAO.getTotalBalance(userId);
    }

    public List<Transaction> getRecentTransactions(String userId, int limit) {
        return transactionDAO.findRecentByUserId(userId, limit);
    }

    public List<Transaction> getAccountTransactions(String accountId) {
        return transactionDAO.findByAccountId(accountId);
    }

    public List<Account> getAllAccounts() {
        return accountDAO.findAll();
    }

    public int getTotalAccounts() {
        return accountDAO.getTotalAccounts();
    }

    public BigDecimal getTotalDeposits() {
        return accountDAO.getTotalDeposits();
    }

    public static class TransactionResult {
        private final boolean success;
        private final String message;
        private final Transaction transaction;

        public TransactionResult(boolean success, String message) {
            this(success, message, null);
        }

        public TransactionResult(boolean success, String message, Transaction transaction) {
            this.success = success;
            this.message = message;
            this.transaction = transaction;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public Transaction getTransaction() { return transaction; }
    }
}
