package com.bankingsystem.whitebox;

import com.bankingsystem.model.user.User;
import com.bankingsystem.model.user.User.UserRole;
import com.bankingsystem.model.user.User.UserStatus;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mindrot.jbcrypt.BCrypt;

import static org.junit.jupiter.api.Assertions.*;

/**
 * White-Box Tests for Authentication Logic
 * Tests internal paths, branches, and conditions
 */
@DisplayName("Auth Service White-Box Tests")
class AuthServiceWhiteBoxTest {

    @Nested
    @DisplayName("Password Hashing Tests - Path Coverage")
    class PasswordHashingTests {

        @Test
        @DisplayName("Should hash password correctly")
        void testPasswordHashing() {
            String plainPassword = "testPassword123";
            String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt());

            assertNotNull(hashedPassword);
            assertNotEquals(plainPassword, hashedPassword);
            assertTrue(hashedPassword.startsWith("$2a$"));
        }

        @Test
        @DisplayName("Should verify correct password")
        void testPasswordVerificationCorrect() {
            String plainPassword = "testPassword123";
            String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt());

            assertTrue(BCrypt.checkpw(plainPassword, hashedPassword));
        }

        @Test
        @DisplayName("Should reject incorrect password")
        void testPasswordVerificationIncorrect() {
            String plainPassword = "testPassword123";
            String wrongPassword = "wrongPassword";
            String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt());

            assertFalse(BCrypt.checkpw(wrongPassword, hashedPassword));
        }

        @Test
        @DisplayName("Should generate unique hashes for same password")
        void testUniqueHashes() {
            String password = "samePassword";
            String hash1 = BCrypt.hashpw(password, BCrypt.gensalt());
            String hash2 = BCrypt.hashpw(password, BCrypt.gensalt());

            assertNotEquals(hash1, hash2);
            assertTrue(BCrypt.checkpw(password, hash1));
            assertTrue(BCrypt.checkpw(password, hash2));
        }
    }

    @Nested
    @DisplayName("User Validation Tests - Branch Coverage")
    class UserValidationTests {

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"ab", "a"})
        @DisplayName("Should reject invalid usernames")
        void testInvalidUsernames(String username) {
            boolean isValid = isValidUsername(username);
            assertFalse(isValid);
        }

        @ParameterizedTest
        @ValueSource(strings = {"user", "admin", "testuser123", "valid_user"})
        @DisplayName("Should accept valid usernames")
        void testValidUsernames(String username) {
            boolean isValid = isValidUsername(username);
            assertTrue(isValid);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"12345", "abc"})
        @DisplayName("Should reject invalid passwords")
        void testInvalidPasswords(String password) {
            boolean isValid = isValidPassword(password);
            assertFalse(isValid);
        }

        @ParameterizedTest
        @ValueSource(strings = {"123456", "password", "securePass123!"})
        @DisplayName("Should accept valid passwords")
        void testValidPasswords(String password) {
            boolean isValid = isValidPassword(password);
            assertTrue(isValid);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"invalid", "test@", "@test.com", "test.com"})
        @DisplayName("Should reject invalid emails")
        void testInvalidEmails(String email) {
            boolean isValid = isValidEmail(email);
            assertFalse(isValid);
        }

        @ParameterizedTest
        @ValueSource(strings = {"test@example.com", "user@domain.org", "admin@bank.com"})
        @DisplayName("Should accept valid emails")
        void testValidEmails(String email) {
            boolean isValid = isValidEmail(email);
            assertTrue(isValid);
        }

        // Helper validation methods (simulating AuthService logic)
        private boolean isValidUsername(String username) {
            return username != null && username.length() >= 4;
        }

        private boolean isValidPassword(String password) {
            return password != null && password.length() >= 6;
        }

        private boolean isValidEmail(String email) {
            return email != null && email.contains("@") && email.indexOf("@") > 0 
                    && email.indexOf("@") < email.length() - 1;
        }
    }

    @Nested
    @DisplayName("User Lock Tests - Condition Coverage")
    class UserLockTests {

        @Test
        @DisplayName("Should detect locked user")
        void testLockedUser() {
            User user = createTestUser();
            user.setLockedUntil(java.time.LocalDateTime.now().plusHours(1));

            assertTrue(user.isLocked());
        }

        @Test
        @DisplayName("Should detect unlocked user with past lock time")
        void testUnlockedUserPastLockTime() {
            User user = createTestUser();
            user.setLockedUntil(java.time.LocalDateTime.now().minusHours(1));

            assertFalse(user.isLocked());
        }

        @Test
        @DisplayName("Should detect unlocked user with null lock time")
        void testUnlockedUserNullLockTime() {
            User user = createTestUser();
            user.setLockedUntil(null);

            assertFalse(user.isLocked());
        }

        @Test
        @DisplayName("Should track failed login attempts")
        void testFailedLoginAttempts() {
            User user = createTestUser();
            
            assertEquals(0, user.getFailedLoginAttempts());
            
            user.setFailedLoginAttempts(3);
            assertEquals(3, user.getFailedLoginAttempts());
        }
    }

    @Nested
    @DisplayName("User Role Tests - Decision Coverage")
    class UserRoleTests {

        @Test
        @DisplayName("Should identify admin user")
        void testAdminUser() {
            User user = createTestUser();
            user.setRole(UserRole.ADMIN);

            assertTrue(user.isAdmin());
        }

        @Test
        @DisplayName("Should identify non-admin user")
        void testNonAdminUser() {
            User user = createTestUser();
            user.setRole(UserRole.CUSTOMER);

            assertFalse(user.isAdmin());
        }

        @Test
        @DisplayName("Should check active status")
        void testActiveStatus() {
            User user = createTestUser();
            user.setStatus(UserStatus.ACTIVE);

            assertEquals(UserStatus.ACTIVE, user.getStatus());
        }

        @Test
        @DisplayName("Should check suspended status")
        void testSuspendedStatus() {
            User user = createTestUser();
            user.setStatus(UserStatus.SUSPENDED);

            assertEquals(UserStatus.SUSPENDED, user.getStatus());
            assertNotEquals(UserStatus.ACTIVE, user.getStatus());
        }
    }

    private User createTestUser() {
        User user = new User();
        user.setId("test-user-id");
        user.setUsername("testuser");
        user.setPassword(BCrypt.hashpw("password123", BCrypt.gensalt()));
        user.setEmail("test@example.com");
        user.setFullName("Test User");
        user.setRole(UserRole.CUSTOMER);
        user.setStatus(UserStatus.ACTIVE);
        return user;
    }
}
