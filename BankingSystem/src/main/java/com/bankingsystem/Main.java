package com.bankingsystem;

import com.bankingsystem.config.DatabaseConfig;
import com.bankingsystem.service.AuthService;
import com.bankingsystem.view.ViewManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Initialize database
        DatabaseConfig.initialize();
        
        // Create default admin user if not exists
        AuthService.getInstance().createAdminUser();
        
        // Initialize view manager and show login screen
        ViewManager.getInstance().setPrimaryStage(primaryStage);
        ViewManager.getInstance().showLoginView();
        
        primaryStage.setTitle("SecureBank - Banking System");
        primaryStage.setMinWidth(1200);
        primaryStage.setMinHeight(700);
        primaryStage.show();
    }

    @Override
    public void stop() {
        DatabaseConfig.closeConnection();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
