package com.bankingsystem.service;

import com.bankingsystem.dao.UserDAO;
import com.bankingsystem.dao.AccountDAO;
import com.bankingsystem.model.user.User;
import com.bankingsystem.model.user.User.UserRole;
import com.bankingsystem.model.user.User.UserStatus;
import com.bankingsystem.model.account.Account;
import com.bankingsystem.model.account.Account.AccountType;
import org.mindrot.jbcrypt.BCrypt;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

public class AuthService {
    private static AuthService instance;
    private final UserDAO userDAO;
    private final AccountDAO accountDAO;
    private User currentUser;

    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final int LOCKOUT_MINUTES = 30;

    private AuthService() {
        this.userDAO = new UserDAO();
        this.accountDAO = new AccountDAO();
    }

    public static AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    public LoginResult login(String username, String password) {
        Optional<User> userOpt = userDAO.findByUsername(username);
        
        if (userOpt.isEmpty()) {
            return new LoginResult(false, "Invalid username or password");
        }

        User user = userOpt.get();

        // Check if account is locked
        if (user.isLocked()) {
            return new LoginResult(false, "Account is locked. Please try again later.");
        }

        // Check if account is active
        if (user.getStatus() != UserStatus.ACTIVE) {
            return new LoginResult(false, "Account is not active. Please contact support.");
        }

        // Verify password
        if (!BCrypt.checkpw(password, user.getPassword())) {
            userDAO.incrementFailedAttempts(user.getId());
            
            int attempts = user.getFailedLoginAttempts() + 1;
            if (attempts >= MAX_LOGIN_ATTEMPTS) {
                userDAO.lockUser(user.getId(), LocalDateTime.now().plusMinutes(LOCKOUT_MINUTES));
                return new LoginResult(false, "Account locked due to too many failed attempts.");
            }
            
            return new LoginResult(false, "Invalid username or password. " + 
                    (MAX_LOGIN_ATTEMPTS - attempts) + " attempts remaining.");
        }

        // Successful login
        userDAO.resetFailedAttempts(user.getId());
        this.currentUser = user;
        
        return new LoginResult(true, "Login successful", user);
    }

    public RegisterResult register(String username, String password, String email, 
                                   String fullName, String phone) {
        // Validate inputs
        if (username == null || username.length() < 4) {
            return new RegisterResult(false, "Username must be at least 4 characters");
        }
        
        if (password == null || password.length() < 6) {
            return new RegisterResult(false, "Password must be at least 6 characters");
        }
        
        if (email == null || !email.contains("@")) {
            return new RegisterResult(false, "Invalid email address");
        }

        // Check if username exists
        if (userDAO.findByUsername(username).isPresent()) {
            return new RegisterResult(false, "Username already exists");
        }

        // Check if email exists
        if (userDAO.findByEmail(email).isPresent()) {
            return new RegisterResult(false, "Email already registered");
        }

        // Create user
        User user = new User();
        user.setUsername(username);
        user.setPassword(BCrypt.hashpw(password, BCrypt.gensalt()));
        user.setEmail(email);
        user.setFullName(fullName);
        user.setPhone(phone);
        user.setRole(UserRole.CUSTOMER);
        user.setStatus(UserStatus.ACTIVE);

        user = userDAO.save(user);

        // Create default savings account
        Account account = new Account();
        account.setAccountNumber(accountDAO.generateAccountNumber());
        account.setUserId(user.getId());
        account.setAccountType(AccountType.SAVINGS);
        account.setBalance(BigDecimal.ZERO);
        account.setInterestRate(new BigDecimal("3.5"));
        accountDAO.save(account);

        return new RegisterResult(true, "Registration successful! You can now login.", user);
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    public boolean changePassword(String currentPassword, String newPassword) {
        if (currentUser == null) return false;
        
        if (!BCrypt.checkpw(currentPassword, currentUser.getPassword())) {
            return false;
        }
        
        String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        userDAO.updatePassword(currentUser.getId(), hashedPassword);
        currentUser.setPassword(hashedPassword);
        
        return true;
    }

    public boolean resetPassword(String email, String securityAnswer, String newPassword) {
        Optional<User> userOpt = userDAO.findByEmail(email);
        if (userOpt.isEmpty()) return false;
        
        User user = userOpt.get();
        if (user.getSecurityAnswer() == null || 
            !user.getSecurityAnswer().equalsIgnoreCase(securityAnswer)) {
            return false;
        }
        
        String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        userDAO.updatePassword(user.getId(), hashedPassword);
        
        return true;
    }

    public void createAdminUser() {
        // Create default admin if not exists
        if (userDAO.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(BCrypt.hashpw("admin123", BCrypt.gensalt()));
            admin.setEmail("admin@securebank.com");
            admin.setFullName("System Administrator");
            admin.setRole(UserRole.ADMIN);
            admin.setStatus(UserStatus.ACTIVE);
            userDAO.save(admin);
        }
    }

    // Result classes
    public static class LoginResult {
        private final boolean success;
        private final String message;
        private final User user;

        public LoginResult(boolean success, String message) {
            this(success, message, null);
        }

        public LoginResult(boolean success, String message, User user) {
            this.success = success;
            this.message = message;
            this.user = user;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public User getUser() { return user; }
    }

    public static class RegisterResult {
        private final boolean success;
        private final String message;
        private final User user;

        public RegisterResult(boolean success, String message) {
            this(success, message, null);
        }

        public RegisterResult(boolean success, String message, User user) {
            this.success = success;
            this.message = message;
            this.user = user;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public User getUser() { return user; }
    }
}
