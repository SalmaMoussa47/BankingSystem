package com.bankingsystem.unit;

import com.bankingsystem.model.loan.Loan;
import com.bankingsystem.model.loan.Loan.LoanType;
import com.bankingsystem.model.loan.Loan.LoanStatus;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Tests for Loan EMI Calculations
 * White-box testing focusing on internal calculation logic
 */
@DisplayName("Loan Calculation Unit Tests")
class LoanCalculationUnitTest {

    @Nested
    @DisplayName("EMI Calculation Tests")
    class EMICalculationTests {

        @Test
        @DisplayName("Should calculate EMI correctly for personal loan")
        void testEMICalculationPersonalLoan() {
            Loan loan = new Loan("LN001", "user-123", LoanType.PERSONAL, 
                    new BigDecimal("100000"), 12);

            // EMI formula: P * r * (1+r)^n / ((1+r)^n - 1)
            // For 100000 at 12.5% for 12 months
            assertNotNull(loan.getEmiAmount());
            assertTrue(loan.getEmiAmount().compareTo(BigDecimal.ZERO) > 0);
        }

        @ParameterizedTest
        @CsvSource({
            "10000, 12, 12.5",
            "50000, 24, 10.0",
            "100000, 36, 8.5",
            "500000, 60, 9.5"
        })
        @DisplayName("Should calculate EMI for various loan parameters")
        void testEMICalculationVariousParams(String principal, int tenure, String rate) {
            Loan loan = new Loan();
            loan.setPrincipalAmount(new BigDecimal(principal));
            loan.setTenureMonths(tenure);
            loan.setInterestRate(new BigDecimal(rate));
            loan.calculateEMI();

            assertNotNull(loan.getEmiAmount());
            assertTrue(loan.getEmiAmount().compareTo(BigDecimal.ZERO) > 0);
            
            // Total amount should be greater than principal (due to interest)
            assertTrue(loan.getTotalAmount().compareTo(loan.getPrincipalAmount()) > 0);
        }

        @Test
        @DisplayName("Should calculate total interest correctly")
        void testTotalInterestCalculation() {
            Loan loan = new Loan("LN001", "user-123", LoanType.HOME, 
                    new BigDecimal("1000000"), 240); // 20 years

            BigDecimal totalInterest = loan.getTotalInterest();
            
            assertNotNull(totalInterest);
            assertTrue(totalInterest.compareTo(BigDecimal.ZERO) > 0);
            assertEquals(loan.getTotalAmount().subtract(loan.getPrincipalAmount()), totalInterest);
        }
    }

    @Nested
    @DisplayName("Loan Progress Tests")
    class LoanProgressTests {

        @Test
        @DisplayName("Should calculate outstanding amount correctly")
        void testOutstandingAmount() {
            Loan loan = new Loan("LN001", "user-123", LoanType.PERSONAL, 
                    new BigDecimal("100000"), 12);
            loan.setAmountPaid(new BigDecimal("25000"));

            BigDecimal outstanding = loan.getOutstandingAmount();
            BigDecimal expected = loan.getTotalAmount().subtract(new BigDecimal("25000"));

            assertEquals(expected, outstanding);
        }

        @Test
        @DisplayName("Should calculate remaining EMIs correctly")
        void testRemainingEMIs() {
            Loan loan = new Loan("LN001", "user-123", LoanType.PERSONAL, 
                    new BigDecimal("100000"), 12);
            
            // Pay 3 EMIs
            BigDecimal threeEMIs = loan.getEmiAmount().multiply(new BigDecimal("3"));
            loan.setAmountPaid(threeEMIs);

            int remaining = loan.getRemainingEMIs();
            
            assertTrue(remaining <= 9); // Should be around 9 remaining
            assertTrue(remaining >= 0);
        }

        @Test
        @DisplayName("Should calculate progress percentage correctly")
        void testProgressPercentage() {
            Loan loan = new Loan("LN001", "user-123", LoanType.PERSONAL, 
                    new BigDecimal("100000"), 12);
            
            // Pay half
            BigDecimal halfTotal = loan.getTotalAmount().divide(new BigDecimal("2"), 2, RoundingMode.HALF_UP);
            loan.setAmountPaid(halfTotal);

            double progress = loan.getProgressPercentage();
            
            assertTrue(progress >= 49.0 && progress <= 51.0); // Around 50%
        }

        @Test
        @DisplayName("Should return 0% progress for new loan")
        void testZeroProgress() {
            Loan loan = new Loan("LN001", "user-123", LoanType.PERSONAL, 
                    new BigDecimal("100000"), 12);

            double progress = loan.getProgressPercentage();
            
            assertEquals(0.0, progress, 0.01);
        }
    }

    @Nested
    @DisplayName("Loan Type Tests")
    class LoanTypeTests {

        @ParameterizedTest
        @EnumSource(LoanType.class)
        @DisplayName("Should have valid default rate for all loan types")
        void testLoanTypeDefaultRates(LoanType loanType) {
            double rate = loanType.getDefaultRate();
            
            assertTrue(rate > 0);
            assertTrue(rate < 100);
        }

        @Test
        @DisplayName("Should have correct display names for loan types")
        void testLoanTypeDisplayNames() {
            assertEquals("Personal Loan", LoanType.PERSONAL.getDisplayName());
            assertEquals("Home Loan", LoanType.HOME.getDisplayName());
            assertEquals("Car Loan", LoanType.CAR.getDisplayName());
            assertEquals("Education Loan", LoanType.EDUCATION.getDisplayName());
        }
    }

    @Nested
    @DisplayName("Loan Status Tests")
    class LoanStatusTests {

        @Test
        @DisplayName("Should have PENDING as default status")
        void testDefaultStatus() {
            Loan loan = new Loan();
            assertEquals(LoanStatus.PENDING, loan.getStatus());
        }

        @ParameterizedTest
        @EnumSource(LoanStatus.class)
        @DisplayName("Should allow all status transitions")
        void testStatusTransitions(LoanStatus status) {
            Loan loan = new Loan();
            loan.setStatus(status);
            assertEquals(status, loan.getStatus());
        }
    }
}
