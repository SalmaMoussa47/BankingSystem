package com.bankingsystem.gui;

import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import static org.junit.jupiter.api.Assertions.*;
import static org.testfx.assertions.api.Assertions.assertThat;

/**
 * GUI Tests for Login Screen using TestFX
 * Tests user interface interactions
 * 
 * Note: These tests require a display. Run with:
 * mvn test -Dtestfx.robot=glass -Dtestfx.headless=true -Dprism.order=sw
 */
@ExtendWith(ApplicationExtension.class)
@DisplayName("Login GUI Tests")
@Disabled("GUI tests require JavaFX runtime - enable when running with display")
class LoginGUITest {

    private TextField usernameField;
    private PasswordField passwordField;
    private Button loginButton;
    private Button registerButton;

    @Start
    void start(Stage stage) {
        // Create a simple login form for testing
        usernameField = new TextField();
        usernameField.setId("usernameField");
        usernameField.setPromptText("Username");

        passwordField = new PasswordField();
        passwordField.setId("passwordField");
        passwordField.setPromptText("Password");

        loginButton = new Button("Login");
        loginButton.setId("loginButton");

        registerButton = new Button("Register");
        registerButton.setId("registerButton");

        javafx.scene.layout.VBox root = new javafx.scene.layout.VBox(10);
        root.getChildren().addAll(usernameField, passwordField, loginButton, registerButton);

        stage.setScene(new javafx.scene.Scene(root, 300, 200));
        stage.show();
    }

    @Test
    @DisplayName("Should have empty fields on start")
    void testInitialState(FxRobot robot) {
        assertThat(usernameField).hasText("");
        assertThat(passwordField).hasText("");
    }

    @Test
    @DisplayName("Should type in username field")
    void testTypeUsername(FxRobot robot) {
        robot.clickOn("#usernameField");
        robot.write("testuser");
        
        assertThat(usernameField).hasText("testuser");
    }

    @Test
    @DisplayName("Should type in password field")
    void testTypePassword(FxRobot robot) {
        robot.clickOn("#passwordField");
        robot.write("password123");
        
        assertEquals("password123", passwordField.getText());
    }

    @Test
    @DisplayName("Should clear fields")
    void testClearFields(FxRobot robot) {
        robot.clickOn("#usernameField").write("testuser");
        robot.clickOn("#passwordField").write("password");
        
        usernameField.clear();
        passwordField.clear();
        
        assertThat(usernameField).hasText("");
        assertThat(passwordField).hasText("");
    }

    @Test
    @DisplayName("Should navigate with Tab key")
    void testTabNavigation(FxRobot robot) {
        robot.clickOn("#usernameField");
        robot.press(KeyCode.TAB);
        
        assertTrue(passwordField.isFocused());
    }

    @Test
    @DisplayName("Should click login button")
    void testClickLoginButton(FxRobot robot) {
        final boolean[] clicked = {false};
        loginButton.setOnAction(e -> clicked[0] = true);
        
        robot.clickOn("#loginButton");
        
        assertTrue(clicked[0]);
    }

    @Test
    @DisplayName("Should click register button")
    void testClickRegisterButton(FxRobot robot) {
        final boolean[] clicked = {false};
        registerButton.setOnAction(e -> clicked[0] = true);
        
        robot.clickOn("#registerButton");
        
        assertTrue(clicked[0]);
    }

    @Test
    @DisplayName("Should submit form with Enter key")
    void testEnterKeySubmit(FxRobot robot) {
        final boolean[] submitted = {false};
        loginButton.setOnAction(e -> submitted[0] = true);
        loginButton.setDefaultButton(true);
        
        robot.clickOn("#usernameField").write("user");
        robot.clickOn("#passwordField").write("pass");
        robot.press(KeyCode.ENTER);
        
        assertTrue(submitted[0]);
    }
}
