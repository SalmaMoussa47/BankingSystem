package com.bankingsystem.view;

import com.bankingsystem.controller.*;
import com.bankingsystem.service.AuthService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class ViewManager {
    private static ViewManager instance;
    private Stage primaryStage;
    private Scene mainScene;
    private BorderPane mainLayout;
    private VBox sidebar;
    private StackPane contentArea;
    
    // Controllers - initialized lazily after login
    private DashboardController dashboardController;
    private AccountController accountController;
    private TransferController transferController;
    private LoanController loanController;
    private CardController cardController;
    private BeneficiaryController beneficiaryController;
    private NotificationController notificationController;
    private SettingsController settingsController;
    private AdminController adminController;

    private ViewManager() {
        // Don't initialize controllers here - wait until after login
    }

    public static ViewManager getInstance() {
        if (instance == null) {
            instance = new ViewManager();
        }
        return instance;
    }

    private void initializeControllers() {
        dashboardController = new DashboardController();
        accountController = new AccountController();
        transferController = new TransferController();
        loanController = new LoanController();
        cardController = new CardController();
        beneficiaryController = new BeneficiaryController();
        notificationController = new NotificationController();
        settingsController = new SettingsController();
        adminController = new AdminController();
    }

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public void showLoginView() {
        LoginController loginController = new LoginController();
        Scene loginScene = new Scene(loginController.getView(), 1200, 700);
        loginScene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        primaryStage.setScene(loginScene);
    }

    public void showMainView() {
        // Initialize controllers now that user is logged in
        initializeControllers();
        
        createMainLayout();
        mainScene = new Scene(mainLayout, 1200, 700);
        mainScene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        primaryStage.setScene(mainScene);
        showDashboard();
    }

    private void createMainLayout() {
        mainLayout = new BorderPane();
        mainLayout.getStyleClass().add("main-layout");

        // Create sidebar
        sidebar = createSidebar();
        mainLayout.setLeft(sidebar);

        // Create content area
        contentArea = new StackPane();
        contentArea.getStyleClass().add("content-area");
        mainLayout.setCenter(contentArea);
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(5);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(250);
        sidebar.setPadding(new Insets(20));

        // Logo/Brand
        Label brandLabel = new Label("SecureBank");
        brandLabel.getStyleClass().add("brand-label");
        
        Label welcomeLabel = new Label("Welcome, " + AuthService.getInstance().getCurrentUser().getFullName());
        welcomeLabel.getStyleClass().add("welcome-label");
        welcomeLabel.setWrapText(true);

        VBox brandBox = new VBox(5, brandLabel, welcomeLabel);
        brandBox.getStyleClass().add("brand-box");
        brandBox.setPadding(new Insets(0, 0, 20, 0));

        // Navigation buttons
        Button dashboardBtn = createNavButton("📊 Dashboard", this::showDashboard);
        Button accountsBtn = createNavButton("💰 Accounts", this::showAccounts);
        Button transferBtn = createNavButton("💸 Transfer", this::showTransfer);
        Button beneficiariesBtn = createNavButton("👥 Beneficiaries", this::showBeneficiaries);
        Button loansBtn = createNavButton("📋 Loans", this::showLoans);
        Button cardsBtn = createNavButton("💳 Cards", this::showCards);
        Button notificationsBtn = createNavButton("🔔 Notifications", this::showNotifications);
        Button settingsBtn = createNavButton("⚙️ Settings", this::showSettings);

        VBox navButtons = new VBox(5);
        navButtons.getChildren().addAll(
                dashboardBtn, accountsBtn, transferBtn, beneficiariesBtn,
                loansBtn, cardsBtn, notificationsBtn, settingsBtn
        );

        // Admin section (if admin)
        if (AuthService.getInstance().isAdmin()) {
            Separator separator = new Separator();
            separator.getStyleClass().add("nav-separator");
            
            Label adminLabel = new Label("Administration");
            adminLabel.getStyleClass().add("nav-section-label");
            
            Button adminDashboardBtn = createNavButton("📈 Admin Dashboard", this::showAdminDashboard);
            Button manageUsersBtn = createNavButton("👤 Manage Users", this::showManageUsers);
            Button manageLoanBtn = createNavButton("📝 Loan Approvals", this::showLoanApprovals);
            
            navButtons.getChildren().addAll(separator, adminLabel, adminDashboardBtn, manageUsersBtn, manageLoanBtn);
        }

        // Spacer
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Logout button
        Button logoutBtn = createNavButton("🚪 Logout", this::logout);
        logoutBtn.getStyleClass().add("logout-btn");

        sidebar.getChildren().addAll(brandBox, navButtons, spacer, logoutBtn);
        return sidebar;
    }

    private Button createNavButton(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("nav-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setOnAction(e -> action.run());
        return button;
    }

    public void showDashboard() {
        setContent(dashboardController.getView());
    }

    public void showAccounts() {
        accountController.refresh();
        setContent(accountController.getView());
    }

    public void showTransfer() {
        transferController.refresh();
        setContent(transferController.getView());
    }

    public void showBeneficiaries() {
        beneficiaryController.refresh();
        setContent(beneficiaryController.getView());
    }

    public void showLoans() {
        loanController.refresh();
        setContent(loanController.getView());
    }

    public void showCards() {
        cardController.refresh();
        setContent(cardController.getView());
    }

    public void showNotifications() {
        notificationController.refresh();
        setContent(notificationController.getView());
    }

    public void showSettings() {
        settingsController.refresh();
        setContent(settingsController.getView());
    }

    public void showAdminDashboard() {
        adminController.showDashboard();
        setContent(adminController.getView());
    }

    public void showManageUsers() {
        adminController.showUserManagement();
        setContent(adminController.getView());
    }

    public void showLoanApprovals() {
        adminController.showLoanApprovals();
        setContent(adminController.getView());
    }

    private void setContent(Pane content) {
        contentArea.getChildren().clear();
        contentArea.getChildren().add(content);
    }

    private void logout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Logout");
        alert.setHeaderText("Are you sure you want to logout?");
        alert.setContentText("You will be redirected to the login screen.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                AuthService.getInstance().logout();
                showLoginView();
            }
        });
    }

    public void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void showSuccess(String message) {
        showAlert(Alert.AlertType.INFORMATION, "Success", message);
    }

    public void showError(String message) {
        showAlert(Alert.AlertType.ERROR, "Error", message);
    }

    public void showWarning(String message) {
        showAlert(Alert.AlertType.WARNING, "Warning", message);
    }

    public boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
}
