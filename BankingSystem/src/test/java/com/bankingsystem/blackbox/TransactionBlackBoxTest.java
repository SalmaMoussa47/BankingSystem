package com.bankingsystem.blackbox;

import com.bankingsystem.model.transaction.Transaction;
import com.bankingsystem.model.transaction.Transaction.TransactionType;
import com.bankingsystem.model.transaction.Transaction.TransactionStatus;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Black-Box Tests for Transaction Operations
 * Tests based on specifications using various testing techniques
 */
@DisplayName("Transaction Black-Box Tests")
class TransactionBlackBoxTest {

    @Nested
    @DisplayName("Transaction Type Tests - Equivalence Partitioning")
    class TransactionTypeTests {

        @Test
        @DisplayName("EP1: Deposit transaction")
        void testDepositTransaction() {
            Transaction txn = createTransaction(TransactionType.DEPOSIT, "100.00");
            txn.setToAccountId("account-001");
            
            assertEquals(TransactionType.DEPOSIT, txn.getTransactionType());
            assertNotNull(txn.getToAccountId());
            assertNull(txn.getFromAccountId());
        }

        @Test
        @DisplayName("EP2: Withdrawal transaction")
        void testWithdrawalTransaction() {
            Transaction txn = createTransaction(TransactionType.WITHDRAWAL, "100.00");
            txn.setFromAccountId("account-001");
            
            assertEquals(TransactionType.WITHDRAWAL, txn.getTransactionType());
            assertNotNull(txn.getFromAccountId());
        }

        @Test
        @DisplayName("EP3: Transfer transaction")
        void testTransferTransaction() {
            Transaction txn = createTransaction(TransactionType.TRANSFER, "100.00");
            txn.setFromAccountId("account-001");
            txn.setToAccountId("account-002");
            
            assertEquals(TransactionType.TRANSFER, txn.getTransactionType());
            assertNotNull(txn.getFromAccountId());
            assertNotNull(txn.getToAccountId());
            assertNotEquals(txn.getFromAccountId(), txn.getToAccountId());
        }

        @ParameterizedTest
        @EnumSource(TransactionType.class)
        @DisplayName("Should support all transaction types")
        void testAllTransactionTypes(TransactionType type) {
            Transaction txn = new Transaction();
            txn.setTransactionType(type);
            assertEquals(type, txn.getTransactionType());
        }
    }

    @Nested
    @DisplayName("Transaction Amount Tests - Boundary Value Analysis")
    class TransactionAmountTests {

        @Test
        @DisplayName("BVA1: Minimum valid amount (0.01)")
        void testMinimumAmount() {
            Transaction txn = createTransaction(TransactionType.DEPOSIT, "0.01");
            assertEquals(new BigDecimal("0.01"), txn.getAmount());
            assertTrue(txn.getAmount().compareTo(BigDecimal.ZERO) > 0);
        }

        @Test
        @DisplayName("BVA2: Small amount (1.00)")
        void testSmallAmount() {
            Transaction txn = createTransaction(TransactionType.DEPOSIT, "1.00");
            assertEquals(new BigDecimal("1.00"), txn.getAmount());
        }

        @Test
        @DisplayName("BVA3: Large amount (999999.99)")
        void testLargeAmount() {
            Transaction txn = createTransaction(TransactionType.DEPOSIT, "999999.99");
            assertEquals(new BigDecimal("999999.99"), txn.getAmount());
        }

        @Test
        @DisplayName("BVA4: Zero amount")
        void testZeroAmount() {
            Transaction txn = createTransaction(TransactionType.DEPOSIT, "0.00");
            assertEquals(BigDecimal.ZERO.setScale(2), txn.getAmount());
        }
    }

    @Nested
    @DisplayName("Transaction Status Tests - State Transition")
    class TransactionStatusTests {

        @Test
        @DisplayName("State: PENDING -> COMPLETED")
        void testPendingToCompleted() {
            Transaction txn = createTransaction(TransactionType.TRANSFER, "100.00");
            txn.setStatus(TransactionStatus.PENDING);
            
            assertEquals(TransactionStatus.PENDING, txn.getStatus());
            
            txn.setStatus(TransactionStatus.COMPLETED);
            assertEquals(TransactionStatus.COMPLETED, txn.getStatus());
        }

        @Test
        @DisplayName("State: PENDING -> FAILED")
        void testPendingToFailed() {
            Transaction txn = createTransaction(TransactionType.TRANSFER, "100.00");
            txn.setStatus(TransactionStatus.PENDING);
            txn.setStatus(TransactionStatus.FAILED);
            
            assertEquals(TransactionStatus.FAILED, txn.getStatus());
        }

        @ParameterizedTest
        @EnumSource(TransactionStatus.class)
        @DisplayName("Should support all transaction statuses")
        void testAllStatuses(TransactionStatus status) {
            Transaction txn = new Transaction();
            txn.setStatus(status);
            assertEquals(status, txn.getStatus());
        }
    }

    @Nested
    @DisplayName("Transaction Formatting Tests")
    class TransactionFormattingTests {

        @Test
        @DisplayName("Should format amount with currency")
        void testFormattedAmount() {
            Transaction txn = createTransaction(TransactionType.DEPOSIT, "1234.56");
            String formatted = txn.getFormattedAmount();
            
            assertNotNull(formatted);
            assertTrue(formatted.contains("1234.56"));
        }

        @Test
        @DisplayName("Should format date")
        void testFormattedDate() {
            Transaction txn = createTransaction(TransactionType.DEPOSIT, "100.00");
            txn.setCreatedAt(LocalDateTime.of(2024, 12, 25, 10, 30, 0));
            
            String formatted = txn.getFormattedDate();
            assertNotNull(formatted);
            assertTrue(formatted.contains("Dec") || formatted.contains("25"));
        }

        @Test
        @DisplayName("Should have display name for transaction type")
        void testTypeDisplayName() {
            assertEquals("Deposit", TransactionType.DEPOSIT.getDisplayName());
            assertEquals("Withdrawal", TransactionType.WITHDRAWAL.getDisplayName());
            assertEquals("Transfer", TransactionType.TRANSFER.getDisplayName());
        }
    }

    @Nested
    @DisplayName("Debit/Credit Classification Tests")
    class DebitCreditTests {

        @Test
        @DisplayName("Deposit should be credit")
        void testDepositIsCredit() {
            Transaction txn = createTransaction(TransactionType.DEPOSIT, "100.00");
            assertTrue(txn.isCredit());
            assertFalse(txn.isDebit());
        }

        @Test
        @DisplayName("Withdrawal should be debit")
        void testWithdrawalIsDebit() {
            Transaction txn = createTransaction(TransactionType.WITHDRAWAL, "100.00");
            assertTrue(txn.isDebit());
            assertFalse(txn.isCredit());
        }

        @Test
        @DisplayName("Transfer should be debit")
        void testTransferIsDebit() {
            Transaction txn = createTransaction(TransactionType.TRANSFER, "100.00");
            assertTrue(txn.isDebit());
        }
    }

    @Nested
    @DisplayName("Decision Table Tests")
    class DecisionTableTests {

        @ParameterizedTest
        @MethodSource("transactionValidationData")
        @DisplayName("Transaction validation decision table")
        void testTransactionValidation(TransactionType type, String fromAccount, 
                                        String toAccount, boolean isValid) {
            Transaction txn = new Transaction();
            txn.setTransactionType(type);
            txn.setFromAccountId(fromAccount);
            txn.setToAccountId(toAccount);
            txn.setAmount(new BigDecimal("100.00"));

            boolean valid = validateTransaction(txn);
            assertEquals(isValid, valid);
        }

        static Stream<Arguments> transactionValidationData() {
            return Stream.of(
                // type, fromAccount, toAccount, isValid
                Arguments.of(TransactionType.DEPOSIT, null, "acc-001", true),
                Arguments.of(TransactionType.DEPOSIT, "acc-001", "acc-001", true),
                Arguments.of(TransactionType.WITHDRAWAL, "acc-001", null, true),
                Arguments.of(TransactionType.WITHDRAWAL, null, null, false),
                Arguments.of(TransactionType.TRANSFER, "acc-001", "acc-002", true),
                Arguments.of(TransactionType.TRANSFER, "acc-001", null, false),
                Arguments.of(TransactionType.TRANSFER, null, "acc-002", false),
                Arguments.of(TransactionType.TRANSFER, "acc-001", "acc-001", false) // Same account
            );
        }

        private boolean validateTransaction(Transaction txn) {
            if (txn.getAmount() == null || txn.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                return false;
            }

            TransactionType type = txn.getTransactionType();
            if (type == TransactionType.DEPOSIT) {
                return txn.getToAccountId() != null;
            } else if (type == TransactionType.WITHDRAWAL) {
                return txn.getFromAccountId() != null;
            } else if (type == TransactionType.TRANSFER) {
                return txn.getFromAccountId() != null && 
                       txn.getToAccountId() != null &&
                       !txn.getFromAccountId().equals(txn.getToAccountId());
            }
            return false;
        }
    }

    private Transaction createTransaction(TransactionType type, String amount) {
        Transaction txn = new Transaction();
        txn.setId("txn-" + System.currentTimeMillis());
        txn.setTransactionId("TXN" + System.currentTimeMillis());
        txn.setTransactionType(type);
        txn.setAmount(new BigDecimal(amount));
        txn.setCreatedAt(LocalDateTime.now());
        txn.setStatus(TransactionStatus.COMPLETED);
        return txn;
    }
}
