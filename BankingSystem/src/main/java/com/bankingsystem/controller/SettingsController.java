package com.bankingsystem.controller;

import com.bankingsystem.model.user.User;
import com.bankingsystem.dao.UserDAO;
import com.bankingsystem.service.AuthService;
import com.bankingsystem.view.ViewManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class SettingsController {
    private VBox view;
    private final UserDAO userDAO;

    public SettingsController() {
        this.userDAO = new UserDAO();
        createView();
    }

    private void createView() {
        view = new VBox(25);
        view.getStyleClass().add("settings-view");
        view.setPadding(new Insets(30));

        // Header
        Label headerLabel = new Label("Settings");
        headerLabel.getStyleClass().add("page-header");

        // Settings sections
        VBox profileSection = createProfileSection();
        VBox securitySection = createSecuritySection();
        VBox preferencesSection = createPreferencesSection();

        ScrollPane scrollPane = new ScrollPane();
        VBox content = new VBox(25, profileSection, securitySection, preferencesSection);
        content.setPadding(new Insets(10));
        scrollPane.setContent(content);
        scrollPane.setFitToWidth(true);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        view.getChildren().addAll(headerLabel, scrollPane);
    }

    private VBox createProfileSection() {
        VBox section = new VBox(15);
        section.getStyleClass().add("settings-section");
        section.setPadding(new Insets(20));

        Label sectionTitle = new Label("Profile Information");
        sectionTitle.getStyleClass().add("section-title");

        User user = AuthService.getInstance().getCurrentUser();

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(15);

        TextField fullNameField = new TextField(user.getFullName());
        fullNameField.setPrefWidth(300);

        TextField emailField = new TextField(user.getEmail());
        emailField.setPrefWidth(300);

        TextField phoneField = new TextField(user.getPhone() != null ? user.getPhone() : "");
        phoneField.setPrefWidth(300);

        TextArea addressField = new TextArea(user.getAddress() != null ? user.getAddress() : "");
        addressField.setPrefRowCount(2);
        addressField.setPrefWidth(300);

        grid.add(new Label("Full Name:"), 0, 0);
        grid.add(fullNameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Phone:"), 0, 2);
        grid.add(phoneField, 1, 2);
        grid.add(new Label("Address:"), 0, 3);
        grid.add(addressField, 1, 3);

        Button saveBtn = new Button("Save Changes");
        saveBtn.getStyleClass().add("primary-button");
        saveBtn.setOnAction(e -> {
            user.setFullName(fullNameField.getText().trim());
            user.setEmail(emailField.getText().trim());
            user.setPhone(phoneField.getText().trim());
            user.setAddress(addressField.getText().trim());
            userDAO.update(user);
            ViewManager.getInstance().showSuccess("Profile updated successfully");
        });

        section.getChildren().addAll(sectionTitle, grid, saveBtn);
        return section;
    }

    private VBox createSecuritySection() {
        VBox section = new VBox(15);
        section.getStyleClass().add("settings-section");
        section.setPadding(new Insets(20));

        Label sectionTitle = new Label("Security");
        sectionTitle.getStyleClass().add("section-title");

        // Change Password
        TitledPane passwordPane = new TitledPane();
        passwordPane.setText("Change Password");
        passwordPane.setExpanded(false);

        VBox passwordContent = new VBox(15);
        passwordContent.setPadding(new Insets(15));

        PasswordField currentPasswordField = new PasswordField();
        currentPasswordField.setPromptText("Current Password");
        currentPasswordField.setPrefWidth(300);

        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("New Password");
        newPasswordField.setPrefWidth(300);

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm New Password");
        confirmPasswordField.setPrefWidth(300);

        Button changePasswordBtn = new Button("Change Password");
        changePasswordBtn.getStyleClass().add("primary-button");
        changePasswordBtn.setOnAction(e -> {
            String currentPassword = currentPasswordField.getText();
            String newPassword = newPasswordField.getText();
            String confirmPassword = confirmPasswordField.getText();

            if (currentPassword.isEmpty() || newPassword.isEmpty()) {
                ViewManager.getInstance().showError("Please fill in all fields");
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                ViewManager.getInstance().showError("New passwords do not match");
                return;
            }

            if (newPassword.length() < 6) {
                ViewManager.getInstance().showError("Password must be at least 6 characters");
                return;
            }

            if (AuthService.getInstance().changePassword(currentPassword, newPassword)) {
                ViewManager.getInstance().showSuccess("Password changed successfully");
                currentPasswordField.clear();
                newPasswordField.clear();
                confirmPasswordField.clear();
            } else {
                ViewManager.getInstance().showError("Current password is incorrect");
            }
        });

        passwordContent.getChildren().addAll(
                new Label("Current Password:"), currentPasswordField,
                new Label("New Password:"), newPasswordField,
                new Label("Confirm Password:"), confirmPasswordField,
                changePasswordBtn
        );
        passwordPane.setContent(passwordContent);

        // Security Questions
        TitledPane securityQPane = new TitledPane();
        securityQPane.setText("Security Question");
        securityQPane.setExpanded(false);

        VBox securityQContent = new VBox(15);
        securityQContent.setPadding(new Insets(15));

        User user = AuthService.getInstance().getCurrentUser();

        ComboBox<String> questionCombo = new ComboBox<>();
        questionCombo.getItems().addAll(
                "What is your mother's maiden name?",
                "What was the name of your first pet?",
                "What city were you born in?",
                "What is your favorite movie?",
                "What was your childhood nickname?"
        );
        questionCombo.setPromptText("Select a security question");
        questionCombo.setPrefWidth(300);
        if (user.getSecurityQuestion() != null) {
            questionCombo.setValue(user.getSecurityQuestion());
        }

        TextField answerField = new TextField();
        answerField.setPromptText("Your answer");
        answerField.setPrefWidth(300);

        Button saveSecurityBtn = new Button("Save Security Question");
        saveSecurityBtn.getStyleClass().add("primary-button");
        saveSecurityBtn.setOnAction(e -> {
            if (questionCombo.getValue() == null || answerField.getText().trim().isEmpty()) {
                ViewManager.getInstance().showError("Please select a question and provide an answer");
                return;
            }
            user.setSecurityQuestion(questionCombo.getValue());
            user.setSecurityAnswer(answerField.getText().trim());
            userDAO.update(user);
            ViewManager.getInstance().showSuccess("Security question saved");
            answerField.clear();
        });

        securityQContent.getChildren().addAll(
                new Label("Security Question:"), questionCombo,
                new Label("Answer:"), answerField,
                saveSecurityBtn
        );
        securityQPane.setContent(securityQContent);

        section.getChildren().addAll(sectionTitle, passwordPane, securityQPane);
        return section;
    }

    private VBox createPreferencesSection() {
        VBox section = new VBox(15);
        section.getStyleClass().add("settings-section");
        section.setPadding(new Insets(20));

        Label sectionTitle = new Label("Preferences");
        sectionTitle.getStyleClass().add("section-title");

        // Notification preferences
        VBox notifBox = new VBox(10);
        Label notifLabel = new Label("Notifications");
        notifLabel.getStyleClass().add("subsection-title");

        CheckBox emailNotifCheck = new CheckBox("Email Notifications");
        emailNotifCheck.setSelected(true);

        CheckBox smsNotifCheck = new CheckBox("SMS Notifications");
        smsNotifCheck.setSelected(true);

        CheckBox transactionAlertCheck = new CheckBox("Transaction Alerts");
        transactionAlertCheck.setSelected(true);

        CheckBox loginAlertCheck = new CheckBox("Login Alerts");
        loginAlertCheck.setSelected(true);

        notifBox.getChildren().addAll(notifLabel, emailNotifCheck, smsNotifCheck, 
                transactionAlertCheck, loginAlertCheck);

        // Display preferences
        VBox displayBox = new VBox(10);
        Label displayLabel = new Label("Display");
        displayLabel.getStyleClass().add("subsection-title");

        HBox themeBox = new HBox(10);
        themeBox.setAlignment(Pos.CENTER_LEFT);
        Label themeLabel = new Label("Theme:");
        ToggleGroup themeGroup = new ToggleGroup();
        RadioButton lightTheme = new RadioButton("Light");
        lightTheme.setToggleGroup(themeGroup);
        lightTheme.setSelected(true);
        RadioButton darkTheme = new RadioButton("Dark");
        darkTheme.setToggleGroup(themeGroup);
        themeBox.getChildren().addAll(themeLabel, lightTheme, darkTheme);

        displayBox.getChildren().addAll(displayLabel, themeBox);

        // Save preferences button
        Button savePrefsBtn = new Button("Save Preferences");
        savePrefsBtn.getStyleClass().add("primary-button");
        savePrefsBtn.setOnAction(e -> {
            ViewManager.getInstance().showSuccess("Preferences saved");
        });

        section.getChildren().addAll(sectionTitle, notifBox, new Separator(), displayBox, savePrefsBtn);
        return section;
    }

    public void refresh() {
        createView();
    }

    public VBox getView() {
        return view;
    }
}
