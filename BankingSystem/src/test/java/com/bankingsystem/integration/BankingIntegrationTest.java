package com.bankingsystem.integration;

import com.bankingsystem.model.account.Account;
import com.bankingsystem.model.account.Account.AccountType;
import com.bankingsystem.model.account.Account.AccountStatus;
import com.bankingsystem.model.user.User;
import com.bankingsystem.model.user.User.UserRole;
import com.bankingsystem.model.user.User.UserStatus;
import com.bankingsystem.model.loan.Loan;
import com.bankingsystem.model.loan.Loan.LoanType;
import com.bankingsystem.model.loan.Loan.LoanStatus;
import com.bankingsystem.model.transaction.Transaction;
import com.bankingsystem.model.transaction.Transaction.TransactionType;
import org.junit.jupiter.api.*;
import org.mindrot.jbcrypt.BCrypt;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration Tests for Banking System
 * Tests interactions between multiple components
 */
@DisplayName("Banking System Integration Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BankingIntegrationTest {

    private static User testUser;
    private static Account testAccount;

    @BeforeAll
    static void setUpAll() {
        // Create test user
        testUser = new User();
        testUser.setId("integration-user-001");
        testUser.setUsername("integrationuser");
        testUser.setPassword(BCrypt.hashpw("password123", BCrypt.gensalt()));
        testUser.setEmail("integration@test.com");
        testUser.setFullName("Integration Test User");
        testUser.setRole(UserRole.CUSTOMER);
        testUser.setStatus(UserStatus.ACTIVE);

        // Create test account
        testAccount = new Account();
        testAccount.setId("integration-account-001");
        testAccount.setAccountNumber("INT001");
        testAccount.setUserId(testUser.getId());
        testAccount.setAccountType(AccountType.SAVINGS);
        testAccount.setBalance(new BigDecimal("10000.00"));
        testAccount.setDailyLimit(new BigDecimal("5000.00"));
        testAccount.setStatus(AccountStatus.ACTIVE);
    }

    @Nested
    @DisplayName("User-Account Integration Tests")
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class UserAccountIntegrationTests {

        @Test
        @Order(1)
        @DisplayName("Should link user to account correctly")
        void testUserAccountLink() {
            assertEquals(testUser.getId(), testAccount.getUserId());
        }

        @Test
        @Order(2)
        @DisplayName("Should allow deposit to user's account")
        void testUserDeposit() {
            BigDecimal initialBalance = testAccount.getBalance();
            BigDecimal depositAmount = new BigDecimal("500.00");

            testAccount.deposit(depositAmount);

            assertEquals(initialBalance.add(depositAmount), testAccount.getBalance());
        }

        @Test
        @Order(3)
        @DisplayName("Should allow withdrawal from user's account")
        void testUserWithdrawal() {
            BigDecimal initialBalance = testAccount.getBalance();
            BigDecimal withdrawAmount = new BigDecimal("200.00");

            boolean result = testAccount.withdraw(withdrawAmount);

            assertTrue(result);
            assertEquals(initialBalance.subtract(withdrawAmount), testAccount.getBalance());
        }
    }

    @Nested
    @DisplayName("Transaction Flow Integration Tests")
    class TransactionFlowTests {

        @Test
        @DisplayName("Should create deposit transaction")
        void testDepositTransaction() {
            Transaction transaction = new Transaction();
            transaction.setId("txn-001");
            transaction.setTransactionId("TXN001");
            transaction.setToAccountId(testAccount.getId());
            transaction.setTransactionType(TransactionType.DEPOSIT);
            transaction.setAmount(new BigDecimal("1000.00"));
            transaction.setDescription("Test deposit");
            transaction.setCreatedAt(LocalDateTime.now());

            assertNotNull(transaction.getId());
            assertEquals(TransactionType.DEPOSIT, transaction.getTransactionType());
            assertEquals(testAccount.getId(), transaction.getToAccountId());
        }

        @Test
        @DisplayName("Should create withdrawal transaction")
        void testWithdrawalTransaction() {
            Transaction transaction = new Transaction();
            transaction.setId("txn-002");
            transaction.setTransactionId("TXN002");
            transaction.setFromAccountId(testAccount.getId());
            transaction.setTransactionType(TransactionType.WITHDRAWAL);
            transaction.setAmount(new BigDecimal("500.00"));
            transaction.setDescription("Test withdrawal");
            transaction.setCreatedAt(LocalDateTime.now());

            assertEquals(TransactionType.WITHDRAWAL, transaction.getTransactionType());
            assertEquals(testAccount.getId(), transaction.getFromAccountId());
        }

        @Test
        @DisplayName("Should create transfer transaction between accounts")
        void testTransferTransaction() {
            // Create second account
            Account toAccount = new Account();
            toAccount.setId("integration-account-002");
            toAccount.setAccountNumber("INT002");
            toAccount.setUserId("other-user");
            toAccount.setBalance(new BigDecimal("5000.00"));

            BigDecimal transferAmount = new BigDecimal("1000.00");
            BigDecimal fromInitial = testAccount.getBalance();
            BigDecimal toInitial = toAccount.getBalance();

            // Simulate transfer
            boolean withdrawResult = testAccount.withdraw(transferAmount);
            if (withdrawResult) {
                toAccount.deposit(transferAmount);
            }

            assertTrue(withdrawResult);
            assertEquals(fromInitial.subtract(transferAmount), testAccount.getBalance());
            assertEquals(toInitial.add(transferAmount), toAccount.getBalance());
        }
    }

    @Nested
    @DisplayName("Loan Application Integration Tests")
    class LoanApplicationTests {

        @Test
        @DisplayName("Should create loan application for user")
        void testLoanApplication() {
            Loan loan = new Loan();
            loan.setId("loan-001");
            loan.setLoanNumber("LN001");
            loan.setUserId(testUser.getId());
            loan.setLoanType(LoanType.PERSONAL);
            loan.setPrincipalAmount(new BigDecimal("50000.00"));
            loan.setInterestRate(BigDecimal.valueOf(LoanType.PERSONAL.getDefaultRate()));
            loan.setTenureMonths(24);
            loan.calculateEMI();
            loan.setStatus(LoanStatus.PENDING);

            assertEquals(testUser.getId(), loan.getUserId());
            assertEquals(LoanStatus.PENDING, loan.getStatus());
            assertNotNull(loan.getEmiAmount());
            assertTrue(loan.getEmiAmount().compareTo(BigDecimal.ZERO) > 0);
        }

        @Test
        @DisplayName("Should approve loan and update status")
        void testLoanApproval() {
            Loan loan = new Loan("LN002", testUser.getId(), LoanType.HOME, 
                    new BigDecimal("500000.00"), 240);
            loan.setStatus(LoanStatus.PENDING);

            // Simulate approval
            loan.setStatus(LoanStatus.APPROVED);
            loan.setApprovedBy("admin-001");
            loan.setApprovedAt(LocalDateTime.now());

            assertEquals(LoanStatus.APPROVED, loan.getStatus());
            assertNotNull(loan.getApprovedBy());
            assertNotNull(loan.getApprovedAt());
        }

        @Test
        @DisplayName("Should disburse loan to account")
        void testLoanDisbursement() {
            Loan loan = new Loan("LN003", testUser.getId(), LoanType.PERSONAL, 
                    new BigDecimal("25000.00"), 12);
            loan.setStatus(LoanStatus.ACTIVE);

            BigDecimal initialBalance = testAccount.getBalance();
            
            // Simulate disbursement
            testAccount.deposit(loan.getPrincipalAmount());

            assertEquals(initialBalance.add(loan.getPrincipalAmount()), testAccount.getBalance());
        }

        @Test
        @DisplayName("Should process EMI payment")
        void testEMIPayment() {
            Loan loan = new Loan("LN004", testUser.getId(), LoanType.PERSONAL, 
                    new BigDecimal("12000.00"), 12);
            loan.setStatus(LoanStatus.ACTIVE);

            BigDecimal emiAmount = loan.getEmiAmount();
            BigDecimal initialPaid = loan.getAmountPaid();

            // Simulate EMI payment
            loan.setAmountPaid(initialPaid.add(emiAmount));

            assertEquals(initialPaid.add(emiAmount), loan.getAmountPaid());
            assertTrue(loan.getProgressPercentage() > 0);
        }
    }

    @Nested
    @DisplayName("End-to-End Workflow Tests")
    class EndToEndTests {

        @Test
        @DisplayName("Complete user registration to first transaction flow")
        void testRegistrationToTransactionFlow() {
            // Step 1: Create new user
            User newUser = new User();
            newUser.setId("e2e-user-001");
            newUser.setUsername("e2euser");
            newUser.setPassword(BCrypt.hashpw("securePass123", BCrypt.gensalt()));
            newUser.setEmail("e2e@test.com");
            newUser.setFullName("E2E Test User");
            newUser.setRole(UserRole.CUSTOMER);
            newUser.setStatus(UserStatus.ACTIVE);

            assertNotNull(newUser.getId());
            assertEquals(UserStatus.ACTIVE, newUser.getStatus());

            // Step 2: Create account for user
            Account newAccount = new Account();
            newAccount.setId("e2e-account-001");
            newAccount.setAccountNumber("E2E001");
            newAccount.setUserId(newUser.getId());
            newAccount.setAccountType(AccountType.SAVINGS);
            newAccount.setBalance(BigDecimal.ZERO);
            newAccount.setStatus(AccountStatus.ACTIVE);

            assertEquals(newUser.getId(), newAccount.getUserId());
            assertEquals(BigDecimal.ZERO, newAccount.getBalance());

            // Step 3: Initial deposit
            newAccount.deposit(new BigDecimal("5000.00"));
            assertEquals(new BigDecimal("5000.00"), newAccount.getBalance());

            // Step 4: Withdrawal
            boolean withdrawResult = newAccount.withdraw(new BigDecimal("1000.00"));
            assertTrue(withdrawResult);
            assertEquals(new BigDecimal("4000.00"), newAccount.getBalance());

            // Step 5: Create transaction record
            Transaction txn = new Transaction();
            txn.setId("e2e-txn-001");
            txn.setFromAccountId(newAccount.getId());
            txn.setTransactionType(TransactionType.WITHDRAWAL);
            txn.setAmount(new BigDecimal("1000.00"));
            txn.setCreatedAt(LocalDateTime.now());

            assertNotNull(txn.getId());
        }

        @Test
        @DisplayName("Complete loan lifecycle from application to closure")
        void testLoanLifecycle() {
            // Step 1: Apply for loan
            Loan loan = new Loan("LIFECYCLE001", testUser.getId(), LoanType.PERSONAL, 
                    new BigDecimal("10000.00"), 6);
            assertEquals(LoanStatus.PENDING, loan.getStatus());

            // Step 2: Approve loan
            loan.setStatus(LoanStatus.APPROVED);
            loan.setApprovedBy("admin");
            loan.setApprovedAt(LocalDateTime.now());
            assertEquals(LoanStatus.APPROVED, loan.getStatus());

            // Step 3: Activate loan (disbursement)
            loan.setStatus(LoanStatus.ACTIVE);
            assertEquals(LoanStatus.ACTIVE, loan.getStatus());

            // Step 4: Pay all EMIs
            BigDecimal totalAmount = loan.getTotalAmount();
            loan.setAmountPaid(totalAmount);

            // Step 5: Close loan
            if (loan.getAmountPaid().compareTo(loan.getTotalAmount()) >= 0) {
                loan.setStatus(LoanStatus.CLOSED);
            }

            assertEquals(LoanStatus.CLOSED, loan.getStatus());
            assertEquals(100.0, loan.getProgressPercentage(), 0.01);
        }
    }
}
