package com.bankingsystem.unit;

import com.bankingsystem.model.account.Account;
import com.bankingsystem.model.account.Account.AccountType;
import com.bankingsystem.model.account.Account.AccountStatus;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Tests for Account Model
 * Tests individual methods in isolation
 */
@DisplayName("Account Unit Tests")
class AccountServiceUnitTest {

    private Account account;

    @BeforeEach
    void setUp() {
        account = new Account();
        account.setId("test-id-123");
        account.setAccountNumber("ACC001");
        account.setUserId("user-123");
        account.setAccountType(AccountType.SAVINGS);
        account.setBalance(new BigDecimal("1000.00"));
        account.setCurrency("USD");
        account.setDailyLimit(new BigDecimal("5000.00"));
        account.setStatus(AccountStatus.ACTIVE);
    }

    @Nested
    @DisplayName("Deposit Tests")
    class DepositTests {

        @Test
        @DisplayName("Should deposit positive amount successfully")
        void testDepositPositiveAmount() {
            BigDecimal depositAmount = new BigDecimal("500.00");
            BigDecimal expectedBalance = new BigDecimal("1500.00");

            account.deposit(depositAmount);

            assertEquals(expectedBalance, account.getBalance());
        }

        @Test
        @DisplayName("Should handle zero deposit")
        void testDepositZero() {
            BigDecimal initialBalance = account.getBalance();
            account.deposit(BigDecimal.ZERO);
            assertEquals(initialBalance, account.getBalance());
        }

        @ParameterizedTest
        @ValueSource(strings = {"100.00", "500.50", "1000.00", "9999.99"})
        @DisplayName("Should deposit various amounts correctly")
        void testDepositVariousAmounts(String amount) {
            BigDecimal depositAmount = new BigDecimal(amount);
            BigDecimal expectedBalance = account.getBalance().add(depositAmount);

            account.deposit(depositAmount);

            assertEquals(expectedBalance, account.getBalance());
        }
    }

    @Nested
    @DisplayName("Withdrawal Tests")
    class WithdrawalTests {

        @Test
        @DisplayName("Should withdraw when sufficient balance")
        void testWithdrawSufficientBalance() {
            BigDecimal withdrawAmount = new BigDecimal("500.00");
            
            boolean result = account.withdraw(withdrawAmount);

            assertTrue(result);
            assertEquals(new BigDecimal("500.00"), account.getBalance());
        }

        @Test
        @DisplayName("Should fail withdrawal when insufficient balance")
        void testWithdrawInsufficientBalance() {
            BigDecimal withdrawAmount = new BigDecimal("2000.00");

            boolean result = account.withdraw(withdrawAmount);

            assertFalse(result);
            assertEquals(new BigDecimal("1000.00"), account.getBalance());
        }

        @Test
        @DisplayName("Should fail withdrawal exceeding daily limit")
        void testWithdrawExceedingDailyLimit() {
            account.setBalance(new BigDecimal("10000.00"));
            BigDecimal withdrawAmount = new BigDecimal("6000.00"); // Exceeds 5000 limit

            boolean result = account.withdraw(withdrawAmount);

            assertFalse(result);
        }

        @Test
        @DisplayName("Should allow withdrawal at exact balance")
        void testWithdrawExactBalance() {
            BigDecimal withdrawAmount = new BigDecimal("1000.00");

            boolean result = account.withdraw(withdrawAmount);

            assertTrue(result);
            assertEquals(BigDecimal.ZERO, account.getBalance());
        }
    }

    @Nested
    @DisplayName("Can Withdraw Validation Tests")
    class CanWithdrawTests {

        @ParameterizedTest
        @CsvSource({
            "500.00, true",
            "1000.00, true",
            "1001.00, false",
            "5000.00, true",
            "5001.00, false"
        })
        @DisplayName("Should validate withdrawal amounts correctly")
        void testCanWithdraw(String amount, boolean expected) {
            boolean result = account.canWithdraw(new BigDecimal(amount));
            assertEquals(expected, result);
        }
    }

    @Nested
    @DisplayName("Account Formatting Tests")
    class FormattingTests {

        @Test
        @DisplayName("Should format balance with currency")
        void testFormattedBalance() {
            String formatted = account.getFormattedBalance();
            assertEquals("USD 1000.00", formatted);
        }

        @Test
        @DisplayName("Should mask account number")
        void testMaskedAccountNumber() {
            account.setAccountNumber("1234567890");
            String masked = account.getMaskedAccountNumber();
            assertEquals("****7890", masked);
        }

        @Test
        @DisplayName("Should handle short account number in masking")
        void testMaskedShortAccountNumber() {
            account.setAccountNumber("123");
            String masked = account.getMaskedAccountNumber();
            assertEquals("123", masked);
        }
    }

    @Nested
    @DisplayName("Account Status Tests")
    class StatusTests {

        @Test
        @DisplayName("Should have correct default status")
        void testDefaultStatus() {
            Account newAccount = new Account();
            assertEquals(AccountStatus.ACTIVE, newAccount.getStatus());
        }

        @Test
        @DisplayName("Should change status correctly")
        void testStatusChange() {
            account.setStatus(AccountStatus.FROZEN);
            assertEquals(AccountStatus.FROZEN, account.getStatus());
        }
    }
}
