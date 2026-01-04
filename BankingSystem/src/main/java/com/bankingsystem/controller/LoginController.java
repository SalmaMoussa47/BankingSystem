package com.bankingsystem.controller;

import com.bankingsystem.service.AuthService;
import com.bankingsystem.view.ViewManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class LoginController {
    private BorderPane view;
    private TextField usernameField;
    private PasswordField passwordField;
    private Label messageLabel;
    
    // Registration fields
    private TextField regUsernameField;
    private TextField regEmailField;
    private TextField regFullNameField;
    private TextField regPhoneField;
    private PasswordField regPasswordField;
    private PasswordField regConfirmPasswordField;
    private Label regMessageLabel;

    public LoginController() {
        createView();
        // Create admin user if not exists
        AuthService.getInstance().createAdminUser();
    }

    private void createView() {
        view = new BorderPane();
        view.getStyleClass().add("login-container");

        // Left side - Branding
        VBox brandingPane = createBrandingPane();
        view.setLeft(brandingPane);

        // Right side - Login/Register forms
        StackPane formPane = createFormPane();
        view.setCenter(formPane);
    }

    private VBox createBrandingPane() {
        VBox brandingPane = new VBox(20);
        brandingPane.getStyleClass().add("branding-pane");
        brandingPane.setAlignment(Pos.CENTER);
        brandingPane.setPrefWidth(500);
        brandingPane.setPadding(new Insets(50));

        // Logo circle
        Circle logoCircle = new Circle(60);
        logoCircle.setFill(Color.WHITE);
        logoCircle.setOpacity(0.2);

        Label logoText = new Label("SB");
        logoText.getStyleClass().add("logo-text");

        StackPane logoPane = new StackPane(logoCircle, logoText);

        Label titleLabel = new Label("SecureBank");
        titleLabel.getStyleClass().add("branding-title");

        Label taglineLabel = new Label("Your Trusted Banking Partner");
        taglineLabel.getStyleClass().add("branding-tagline");

        Label descLabel = new Label("Experience secure, fast, and reliable banking services. " +
                "Manage your accounts, transfer funds, apply for loans, and more.");
        descLabel.getStyleClass().add("branding-description");
        descLabel.setWrapText(true);
        descLabel.setMaxWidth(350);

        // Features
        VBox features = new VBox(10);
        features.setAlignment(Pos.CENTER_LEFT);
        features.setPadding(new Insets(30, 0, 0, 50));
        
        features.getChildren().addAll(
                createFeatureItem("✓ Secure Transactions"),
                createFeatureItem("✓ 24/7 Account Access"),
                createFeatureItem("✓ Easy Fund Transfers"),
                createFeatureItem("✓ Loan Management"),
                createFeatureItem("✓ Card Services")
        );

        brandingPane.getChildren().addAll(logoPane, titleLabel, taglineLabel, descLabel, features);
        return brandingPane;
    }

    private Label createFeatureItem(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("feature-item");
        return label;
    }

    private StackPane createFormPane() {
        StackPane formPane = new StackPane();
        formPane.getStyleClass().add("form-pane");
        formPane.setPadding(new Insets(50));

        VBox loginForm = createLoginForm();
        VBox registerForm = createRegisterForm();
        registerForm.setVisible(false);
        registerForm.setManaged(false);

        formPane.getChildren().addAll(loginForm, registerForm);
        return formPane;
    }

    private VBox createLoginForm() {
        VBox loginForm = new VBox(20);
        loginForm.getStyleClass().add("auth-form");
        loginForm.setAlignment(Pos.CENTER);
        loginForm.setMaxWidth(400);
        loginForm.setPadding(new Insets(40));

        Label titleLabel = new Label("Welcome Back");
        titleLabel.getStyleClass().add("form-title");

        Label subtitleLabel = new Label("Sign in to continue to your account");
        subtitleLabel.getStyleClass().add("form-subtitle");

        // Username field
        VBox usernameBox = new VBox(5);
        Label usernameLabel = new Label("Username");
        usernameLabel.getStyleClass().add("field-label");
        usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.getStyleClass().add("auth-field");
        usernameBox.getChildren().addAll(usernameLabel, usernameField);

        // Password field
        VBox passwordBox = new VBox(5);
        Label passwordLabel = new Label("Password");
        passwordLabel.getStyleClass().add("field-label");
        passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.getStyleClass().add("auth-field");
        passwordBox.getChildren().addAll(passwordLabel, passwordField);

        // Message label
        messageLabel = new Label();
        messageLabel.getStyleClass().add("message-label");

        // Login button
        Button loginBtn = new Button("Sign In");
        loginBtn.getStyleClass().add("primary-button");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setOnAction(e -> handleLogin());

        // Register link
        HBox registerBox = new HBox(5);
        registerBox.setAlignment(Pos.CENTER);
        Label noAccountLabel = new Label("Don't have an account?");
        noAccountLabel.getStyleClass().add("link-text");
        Hyperlink registerLink = new Hyperlink("Sign Up");
        registerLink.getStyleClass().add("auth-link");
        registerLink.setOnAction(e -> showRegisterForm());
        registerBox.getChildren().addAll(noAccountLabel, registerLink);

        // Demo credentials hint
        Label demoLabel = new Label("Demo: admin / admin123");
        demoLabel.getStyleClass().add("demo-hint");

        loginForm.getChildren().addAll(
                titleLabel, subtitleLabel,
                usernameBox, passwordBox,
                messageLabel, loginBtn,
                registerBox, demoLabel
        );

        // Enter key to login
        passwordField.setOnAction(e -> handleLogin());

        return loginForm;
    }

    private VBox createRegisterForm() {
        VBox registerForm = new VBox(15);
        registerForm.getStyleClass().add("auth-form");
        registerForm.setAlignment(Pos.CENTER);
        registerForm.setMaxWidth(400);
        registerForm.setPadding(new Insets(30));

        Label titleLabel = new Label("Create Account");
        titleLabel.getStyleClass().add("form-title");

        Label subtitleLabel = new Label("Fill in your details to get started");
        subtitleLabel.getStyleClass().add("form-subtitle");

        // Full Name
        regFullNameField = new TextField();
        regFullNameField.setPromptText("Full Name");
        regFullNameField.getStyleClass().add("auth-field");

        // Email
        regEmailField = new TextField();
        regEmailField.setPromptText("Email Address");
        regEmailField.getStyleClass().add("auth-field");

        // Phone
        regPhoneField = new TextField();
        regPhoneField.setPromptText("Phone Number");
        regPhoneField.getStyleClass().add("auth-field");

        // Username
        regUsernameField = new TextField();
        regUsernameField.setPromptText("Username (min 4 characters)");
        regUsernameField.getStyleClass().add("auth-field");

        // Password
        regPasswordField = new PasswordField();
        regPasswordField.setPromptText("Password (min 6 characters)");
        regPasswordField.getStyleClass().add("auth-field");

        // Confirm Password
        regConfirmPasswordField = new PasswordField();
        regConfirmPasswordField.setPromptText("Confirm Password");
        regConfirmPasswordField.getStyleClass().add("auth-field");

        // Message label
        regMessageLabel = new Label();
        regMessageLabel.getStyleClass().add("message-label");

        // Register button
        Button registerBtn = new Button("Create Account");
        registerBtn.getStyleClass().add("primary-button");
        registerBtn.setMaxWidth(Double.MAX_VALUE);
        registerBtn.setOnAction(e -> handleRegister());

        // Login link
        HBox loginBox = new HBox(5);
        loginBox.setAlignment(Pos.CENTER);
        Label hasAccountLabel = new Label("Already have an account?");
        hasAccountLabel.getStyleClass().add("link-text");
        Hyperlink loginLink = new Hyperlink("Sign In");
        loginLink.getStyleClass().add("auth-link");
        loginLink.setOnAction(e -> showLoginForm());
        loginBox.getChildren().addAll(hasAccountLabel, loginLink);

        registerForm.getChildren().addAll(
                titleLabel, subtitleLabel,
                regFullNameField, regEmailField, regPhoneField,
                regUsernameField, regPasswordField, regConfirmPasswordField,
                regMessageLabel, registerBtn, loginBox
        );

        return registerForm;
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showMessage(messageLabel, "Please enter username and password", true);
            return;
        }

        AuthService.LoginResult result = AuthService.getInstance().login(username, password);
        
        if (result.isSuccess()) {
            ViewManager.getInstance().showMainView();
        } else {
            showMessage(messageLabel, result.getMessage(), true);
        }
    }

    private void handleRegister() {
        String fullName = regFullNameField.getText().trim();
        String email = regEmailField.getText().trim();
        String phone = regPhoneField.getText().trim();
        String username = regUsernameField.getText().trim();
        String password = regPasswordField.getText();
        String confirmPassword = regConfirmPasswordField.getText();

        // Validation
        if (fullName.isEmpty() || email.isEmpty() || username.isEmpty() || password.isEmpty()) {
            showMessage(regMessageLabel, "Please fill in all required fields", true);
            return;
        }

        if (!password.equals(confirmPassword)) {
            showMessage(regMessageLabel, "Passwords do not match", true);
            return;
        }

        AuthService.RegisterResult result = AuthService.getInstance().register(
                username, password, email, fullName, phone);

        if (result.isSuccess()) {
            showMessage(regMessageLabel, result.getMessage(), false);
            // Clear fields and switch to login
            clearRegisterFields();
            showLoginForm();
            showMessage(messageLabel, "Registration successful! Please login.", false);
        } else {
            showMessage(regMessageLabel, result.getMessage(), true);
        }
    }

    private void showMessage(Label label, String message, boolean isError) {
        label.setText(message);
        label.getStyleClass().removeAll("error-message", "success-message");
        label.getStyleClass().add(isError ? "error-message" : "success-message");
    }

    private void showLoginForm() {
        StackPane parent = (StackPane) view.getCenter();
        parent.getChildren().get(0).setVisible(true);
        parent.getChildren().get(0).setManaged(true);
        parent.getChildren().get(1).setVisible(false);
        parent.getChildren().get(1).setManaged(false);
    }

    private void showRegisterForm() {
        StackPane parent = (StackPane) view.getCenter();
        parent.getChildren().get(0).setVisible(false);
        parent.getChildren().get(0).setManaged(false);
        parent.getChildren().get(1).setVisible(true);
        parent.getChildren().get(1).setManaged(true);
    }

    private void clearRegisterFields() {
        regFullNameField.clear();
        regEmailField.clear();
        regPhoneField.clear();
        regUsernameField.clear();
        regPasswordField.clear();
        regConfirmPasswordField.clear();
        regMessageLabel.setText("");
    }

    public BorderPane getView() {
        return view;
    }
}
