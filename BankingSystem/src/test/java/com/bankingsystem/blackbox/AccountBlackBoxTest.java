package com.bankingsystem.blackbox;

import com.bankingsystem.model.account.Account;
import com.bankingsystem.model.account.Account.AccountType;
import com.bankingsystem.model.account.Account.AccountStatus;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Black-Box Tests for Account Operations
 * Tests based on specifications without knowledge of internal implementation
 * Uses Equivalence Partitioning and Boundary Value Analysis
 */
@DisplayName("Account Black-Box Tests")
class AccountBlackBoxTest {

    @Nested
    @DisplayName("Equivalence Partitioning Tests")
    class EquivalencePartitioningTests {

        @Test
        @DisplayName("EP1: Valid deposit amount (positive)")
        void testValidDeposit() {
            Account account = createAccount(new BigDecimal("1000"));
            account.deposit(new BigDecimal("500"));
            assertEquals(new BigDecimal("1500"), account.getBalance());
        }

        @Test
        @DisplayName("EP2: Valid withdrawal (within balance and limit)")
        void testValidWithdrawal() {
            Account account = createAccount(new BigDecimal("1000"));
            boolean result = account.withdraw(new BigDecimal("500"));
            assertTrue(result);
            assertEquals(new BigDecimal("500"), account.getBalance());
        }

        @Test
        @DisplayName("EP3: Invalid withdrawal (exceeds balance)")
        void testInvalidWithdrawalExceedsBalance() {
            Account account = createAccount(new BigDecimal("1000"));
            boolean result = account.withdraw(new BigDecimal("1500"));
            assertFalse(result);
            assertEquals(new BigDecimal("1000"), account.getBalance());
        }

        @Test
        @DisplayName("EP4: Invalid withdrawal (exceeds daily limit)")
        void testInvalidWithdrawalExceedsLimit() {
            Account account = createAccount(new BigDecimal("20000"));
            account.setDailyLimit(new BigDecimal("5000"));
            boolean result = account.withdraw(new BigDecimal("6000"));
            assertFalse(result);
        }
    }

    @Nested
    @DisplayName("Boundary Value Analysis Tests")
    class BoundaryValueAnalysisTests {

        @Test
        @DisplayName("BVA1: Withdrawal at exact balance (boundary)")
        void testWithdrawalAtExactBalance() {
            Account account = createAccount(new BigDecimal("1000"));
            boolean result = account.withdraw(new BigDecimal("1000"));
            assertTrue(result);
            assertEquals(BigDecimal.ZERO, account.getBalance());
        }

        @Test
        @DisplayName("BVA2: Withdrawal just below balance")
        void testWithdrawalJustBelowBalance() {
            Account account = createAccount(new BigDecimal("1000"));
            boolean result = account.withdraw(new BigDecimal("999.99"));
            assertTrue(result);
            assertEquals(new BigDecimal("0.01"), account.getBalance());
        }

        @Test
        @DisplayName("BVA3: Withdrawal just above balance")
        void testWithdrawalJustAboveBalance() {
            Account account = createAccount(new BigDecimal("1000"));
            boolean result = account.withdraw(new BigDecimal("1000.01"));
            assertFalse(result);
        }

        @Test
        @DisplayName("BVA4: Withdrawal at exact daily limit")
        void testWithdrawalAtExactLimit() {
            Account account = createAccount(new BigDecimal("10000"));
            account.setDailyLimit(new BigDecimal("5000"));
            boolean result = account.withdraw(new BigDecimal("5000"));
            assertTrue(result);
        }

        @Test
        @DisplayName("BVA5: Withdrawal just above daily limit")
        void testWithdrawalJustAboveLimit() {
            Account account = createAccount(new BigDecimal("10000"));
            account.setDailyLimit(new BigDecimal("5000"));
            boolean result = account.withdraw(new BigDecimal("5000.01"));
            assertFalse(result);
        }

        @Test
        @DisplayName("BVA6: Zero balance account")
        void testZeroBalanceAccount() {
            Account account = createAccount(BigDecimal.ZERO);
            boolean result = account.withdraw(new BigDecimal("1"));
            assertFalse(result);
        }

        @Test
        @DisplayName("BVA7: Minimum deposit (0.01)")
        void testMinimumDeposit() {
            Account account = createAccount(new BigDecimal("1000"));
            account.deposit(new BigDecimal("0.01"));
            assertEquals(new BigDecimal("1000.01"), account.getBalance());
        }
    }

    @Nested
    @DisplayName("Decision Table Tests")
    class DecisionTableTests {

        @ParameterizedTest
        @MethodSource("withdrawalDecisionTableData")
        @DisplayName("Decision table for withdrawal scenarios")
        void testWithdrawalDecisionTable(BigDecimal balance, BigDecimal limit, 
                                          BigDecimal amount, boolean expectedResult) {
            Account account = createAccount(balance);
            account.setDailyLimit(limit);
            
            boolean result = account.withdraw(amount);
            
            assertEquals(expectedResult, result);
        }

        static Stream<Arguments> withdrawalDecisionTableData() {
            return Stream.of(
                // balance, limit, amount, expected
                Arguments.of(new BigDecimal("1000"), new BigDecimal("5000"), new BigDecimal("500"), true),   // Within both
                Arguments.of(new BigDecimal("1000"), new BigDecimal("5000"), new BigDecimal("1000"), true),  // At balance
                Arguments.of(new BigDecimal("1000"), new BigDecimal("5000"), new BigDecimal("1001"), false), // Over balance
                Arguments.of(new BigDecimal("10000"), new BigDecimal("5000"), new BigDecimal("5000"), true), // At limit
                Arguments.of(new BigDecimal("10000"), new BigDecimal("5000"), new BigDecimal("5001"), false),// Over limit
                Arguments.of(new BigDecimal("0"), new BigDecimal("5000"), new BigDecimal("1"), false)        // Zero balance
            );
        }
    }

    @Nested
    @DisplayName("State Transition Tests")
    class StateTransitionTests {

        @Test
        @DisplayName("Account status: ACTIVE -> FROZEN")
        void testActiveToFrozen() {
            Account account = createAccount(new BigDecimal("1000"));
            assertEquals(AccountStatus.ACTIVE, account.getStatus());
            
            account.setStatus(AccountStatus.FROZEN);
            assertEquals(AccountStatus.FROZEN, account.getStatus());
        }

        @Test
        @DisplayName("Account status: ACTIVE -> CLOSED")
        void testActiveToClosed() {
            Account account = createAccount(new BigDecimal("1000"));
            account.setStatus(AccountStatus.CLOSED);
            assertEquals(AccountStatus.CLOSED, account.getStatus());
        }

        @Test
        @DisplayName("Account status: FROZEN -> ACTIVE")
        void testFrozenToActive() {
            Account account = createAccount(new BigDecimal("1000"));
            account.setStatus(AccountStatus.FROZEN);
            account.setStatus(AccountStatus.ACTIVE);
            assertEquals(AccountStatus.ACTIVE, account.getStatus());
        }
    }

    @Nested
    @DisplayName("Account Type Tests")
    class AccountTypeTests {

        @Test
        @DisplayName("Should create savings account")
        void testSavingsAccount() {
            Account account = new Account("ACC001", "user-123", AccountType.SAVINGS);
            assertEquals(AccountType.SAVINGS, account.getAccountType());
            assertEquals("Savings Account", account.getAccountType().getDisplayName());
        }

        @Test
        @DisplayName("Should create checking account")
        void testCheckingAccount() {
            Account account = new Account("ACC002", "user-123", AccountType.CHECKING);
            assertEquals(AccountType.CHECKING, account.getAccountType());
            assertEquals("Checking Account", account.getAccountType().getDisplayName());
        }

        @Test
        @DisplayName("Should create fixed deposit account")
        void testFixedDepositAccount() {
            Account account = new Account("ACC003", "user-123", AccountType.FIXED_DEPOSIT);
            assertEquals(AccountType.FIXED_DEPOSIT, account.getAccountType());
        }
    }

    private Account createAccount(BigDecimal balance) {
        Account account = new Account();
        account.setId("test-id");
        account.setAccountNumber("ACC001");
        account.setUserId("user-123");
        account.setAccountType(AccountType.SAVINGS);
        account.setBalance(balance);
        account.setDailyLimit(new BigDecimal("10000"));
        account.setStatus(AccountStatus.ACTIVE);
        return account;
    }
}
