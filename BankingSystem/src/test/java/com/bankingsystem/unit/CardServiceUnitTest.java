package com.bankingsystem.unit;

import com.bankingsystem.model.card.Card;
import com.bankingsystem.model.card.Card.CardType;
import com.bankingsystem.model.card.Card.CardStatus;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Tests for Card Model
 */
@DisplayName("Card Unit Tests")
class CardServiceUnitTest {

    private Card card;

    @BeforeEach
    void setUp() {
        card = new Card();
        card.setId("card-001");
        card.setCardNumber("4111111111111111");
        card.setUserId("user-123");
        card.setAccountId("account-123");
        card.setCardType(CardType.DEBIT);
        card.setExpiryDate(LocalDate.now().plusYears(3));
        card.setDailyLimit(new BigDecimal("5000.00"));
        card.setStatus(CardStatus.ACTIVE);
    }

    @Nested
    @DisplayName("Card Masking Tests")
    class CardMaskingTests {

        @Test
        @DisplayName("Should mask card number correctly")
        void testMaskedCardNumber() {
            String masked = card.getMaskedCardNumber();
            assertEquals("**** **** **** 1111", masked);
        }

        @Test
        @DisplayName("Should handle short card number")
        void testMaskedShortCardNumber() {
            card.setCardNumber("123");
            String masked = card.getMaskedCardNumber();
            assertEquals("123", masked);
        }

        @Test
        @DisplayName("Should handle null card number")
        void testMaskedNullCardNumber() {
            card.setCardNumber(null);
            String masked = card.getMaskedCardNumber();
            assertNull(masked);
        }
    }

    @Nested
    @DisplayName("Card Expiry Tests")
    class CardExpiryTests {

        @Test
        @DisplayName("Should format expiry date correctly")
        void testFormattedExpiry() {
            card.setExpiryDate(LocalDate.of(2027, 12, 1));
            String formatted = card.getFormattedExpiry();
            assertEquals("12/27", formatted);
        }

        @Test
        @DisplayName("Should detect non-expired card")
        void testNotExpired() {
            card.setExpiryDate(LocalDate.now().plusYears(1));
            assertFalse(card.isExpired());
        }

        @Test
        @DisplayName("Should detect expired card")
        void testExpired() {
            card.setExpiryDate(LocalDate.now().minusDays(1));
            assertTrue(card.isExpired());
        }

        @Test
        @DisplayName("Should detect card expiring today as not expired")
        void testExpiringToday() {
            card.setExpiryDate(LocalDate.now());
            assertFalse(card.isExpired());
        }
    }

    @Nested
    @DisplayName("Card Status Tests")
    class CardStatusTests {

        @Test
        @DisplayName("Should be active when status is ACTIVE and not expired")
        void testIsActive() {
            card.setStatus(CardStatus.ACTIVE);
            card.setExpiryDate(LocalDate.now().plusYears(1));
            assertTrue(card.isActive());
        }

        @Test
        @DisplayName("Should not be active when blocked")
        void testNotActiveWhenBlocked() {
            card.setStatus(CardStatus.BLOCKED);
            assertFalse(card.isActive());
        }

        @Test
        @DisplayName("Should not be active when expired")
        void testNotActiveWhenExpired() {
            card.setStatus(CardStatus.ACTIVE);
            card.setExpiryDate(LocalDate.now().minusDays(1));
            assertFalse(card.isActive());
        }

        @ParameterizedTest
        @EnumSource(CardStatus.class)
        @DisplayName("Should allow all status values")
        void testAllStatusValues(CardStatus status) {
            card.setStatus(status);
            assertEquals(status, card.getStatus());
        }
    }

    @Nested
    @DisplayName("Card Type Tests")
    class CardTypeTests {

        @ParameterizedTest
        @EnumSource(CardType.class)
        @DisplayName("Should have display name for all card types")
        void testCardTypeDisplayNames(CardType type) {
            assertNotNull(type.getDisplayName());
            assertFalse(type.getDisplayName().isEmpty());
        }

        @Test
        @DisplayName("Should have correct display names")
        void testSpecificDisplayNames() {
            assertEquals("Debit Card", CardType.DEBIT.getDisplayName());
            assertEquals("Credit Card", CardType.CREDIT.getDisplayName());
            assertEquals("Prepaid Card", CardType.PREPAID.getDisplayName());
            assertEquals("Virtual Card", CardType.VIRTUAL.getDisplayName());
        }
    }

    @Nested
    @DisplayName("Card Limit Tests")
    class CardLimitTests {

        @Test
        @DisplayName("Should have default daily limit")
        void testDefaultDailyLimit() {
            Card newCard = new Card();
            assertEquals(new BigDecimal("5000.00"), newCard.getDailyLimit());
        }

        @Test
        @DisplayName("Should update daily limit")
        void testUpdateDailyLimit() {
            card.setDailyLimit(new BigDecimal("10000.00"));
            assertEquals(new BigDecimal("10000.00"), card.getDailyLimit());
        }
    }

    @Nested
    @DisplayName("International Usage Tests")
    class InternationalUsageTests {

        @Test
        @DisplayName("Should have international disabled by default")
        void testDefaultInternational() {
            Card newCard = new Card();
            assertFalse(newCard.isInternationalEnabled());
        }

        @Test
        @DisplayName("Should enable international usage")
        void testEnableInternational() {
            card.setInternationalEnabled(true);
            assertTrue(card.isInternationalEnabled());
        }

        @Test
        @DisplayName("Should disable international usage")
        void testDisableInternational() {
            card.setInternationalEnabled(true);
            card.setInternationalEnabled(false);
            assertFalse(card.isInternationalEnabled());
        }
    }
}
