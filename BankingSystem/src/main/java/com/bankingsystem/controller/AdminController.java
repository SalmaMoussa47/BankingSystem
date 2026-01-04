package com.bankingsystem.controller;

import com.bankingsystem.model.account.Account;
import com.bankingsystem.model.loan.Loan;
import com.bankingsystem.model.loan.Loan.LoanStatus;
import com.bankingsystem.model.user.User;
import com.bankingsystem.dao.UserDAO;
import com.bankingsystem.service.AccountService;
import com.bankingsystem.service.AuthService;
import com.bankingsystem.service.LoanService;
import com.bankingsystem.dao.TransactionDAO;
import com.bankingsystem.view.ViewManager;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.util.List;

public class AdminController {
    private VBox view;
    private final UserDAO userDAO;
    private final AccountService accountService;
    private final LoanService loanService;
    private final TransactionDAO transactionDAO;

    public AdminController() {
        this.userDAO = new UserDAO();
        this.accountService = AccountService.getInstance();
        this.loanService = LoanService.getInstance();
        this.transactionDAO = new TransactionDAO();
        createView();
    }

    private void createView() {
        view = new VBox(25);
        view.getStyleClass().add("admin-view");
        view.setPadding(new Insets(30));
    }

    public void showDashboard() {
        view.getChildren().clear();

        Label headerLabel = new Label("Admin Dashboard");
        headerLabel.getStyleClass().add("page-header");

        // Stats cards
        HBox statsCards = createStatsCards();

        // Recent activity
        VBox recentActivity = createRecentActivity();

        view.getChildren().addAll(headerLabel, statsCards, recentActivity);
    }

    private HBox createStatsCards() {
        HBox cards = new HBox(20);
        cards.setAlignment(Pos.CENTER_LEFT);

        int totalCustomers = userDAO.getTotalCustomers();
        int totalAccounts = accountService.getTotalAccounts();
        BigDecimal totalDeposits = accountService.getTotalDeposits();
        int pendingLoans = loanService.getPendingLoanCount();
        int todayTransactions = transactionDAO.getTodayTransactionCount();
        BigDecimal todayVolume = transactionDAO.getTodayTransactionVolume();

        cards.getChildren().addAll(
                createStatCard("Total Customers", String.valueOf(totalCustomers), "👥", "stat-blue"),
                createStatCard("Total Accounts", String.valueOf(totalAccounts), "🏦", "stat-green"),
                createStatCard("Total Deposits", String.format("$%.2f", totalDeposits), "💰", "stat-gold"),
                createStatCard("Pending Loans", String.valueOf(pendingLoans), "📋", "stat-orange"),
                createStatCard("Today's Txns", String.valueOf(todayTransactions), "📊", "stat-purple")
        );

        return cards;
    }

    private VBox createStatCard(String title, String value, String icon, String styleClass) {
        VBox card = new VBox(10);
        card.getStyleClass().addAll("stat-card", styleClass);
        card.setPadding(new Insets(20));
        card.setPrefWidth(180);
        card.setAlignment(Pos.CENTER);

        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("stat-icon");

        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("stat-value");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("stat-title");

        card.getChildren().addAll(iconLabel, valueLabel, titleLabel);
        return card;
    }

    private VBox createRecentActivity() {
        VBox section = new VBox(15);
        section.getStyleClass().add("admin-section");
        section.setPadding(new Insets(20));

        Label sectionTitle = new Label("System Overview");
        sectionTitle.getStyleClass().add("section-title");

        GridPane grid = new GridPane();
        grid.setHgap(30);
        grid.setVgap(20);

        // Active loans
        BigDecimal activeLoans = loanService.getTotalActiveLoans();
        VBox loansBox = new VBox(5);
        Label loansTitle = new Label("Active Loans Outstanding");
        loansTitle.getStyleClass().add("overview-title");
        Label loansValue = new Label(String.format("$%.2f", activeLoans));
        loansValue.getStyleClass().add("overview-value");
        loansBox.getChildren().addAll(loansTitle, loansValue);

        // Today's volume
        BigDecimal todayVolume = transactionDAO.getTodayTransactionVolume();
        VBox volumeBox = new VBox(5);
        Label volumeTitle = new Label("Today's Transaction Volume");
        volumeTitle.getStyleClass().add("overview-title");
        Label volumeValue = new Label(String.format("$%.2f", todayVolume));
        volumeValue.getStyleClass().add("overview-value");
        volumeBox.getChildren().addAll(volumeTitle, volumeValue);

        grid.add(loansBox, 0, 0);
        grid.add(volumeBox, 1, 0);

        section.getChildren().addAll(sectionTitle, grid);
        return section;
    }

    public void showUserManagement() {
        view.getChildren().clear();

        Label headerLabel = new Label("User Management");
        headerLabel.getStyleClass().add("page-header");

        // Users table
        TableView<User> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<User, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);

        TableColumn<User, String> usernameCol = new TableColumn<>("Username");
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));

        TableColumn<User, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));

        TableColumn<User, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(data -> 
                new javafx.beans.property.SimpleStringProperty(data.getValue().getRole().name()));

        TableColumn<User, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> 
                new javafx.beans.property.SimpleStringProperty(data.getValue().getStatus().name()));

        TableColumn<User, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn = new Button("Edit");
            private final Button toggleBtn = new Button("Toggle");
            private final HBox buttons = new HBox(5, editBtn, toggleBtn);

            {
                editBtn.getStyleClass().add("table-btn");
                toggleBtn.getStyleClass().add("table-btn");
                buttons.setAlignment(Pos.CENTER);

                editBtn.setOnAction(e -> {
                    User user = getTableView().getItems().get(getIndex());
                    showEditUserDialog(user);
                });

                toggleBtn.setOnAction(e -> {
                    User user = getTableView().getItems().get(getIndex());
                    toggleUserStatus(user);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : buttons);
            }
        });

        table.getColumns().addAll(idCol, usernameCol, nameCol, emailCol, roleCol, statusCol, actionsCol);

        List<User> users = userDAO.findAll();
        table.setItems(FXCollections.observableArrayList(users));

        VBox.setVgrow(table, Priority.ALWAYS);
        view.getChildren().addAll(headerLabel, table);
    }

    private void showEditUserDialog(User user) {
        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Edit User");
        dialog.setHeaderText("Edit user: " + user.getUsername());

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        TextField nameField = new TextField(user.getFullName());
        TextField emailField = new TextField(user.getEmail());
        TextField phoneField = new TextField(user.getPhone());

        ComboBox<User.UserRole> roleCombo = new ComboBox<>();
        roleCombo.setItems(FXCollections.observableArrayList(User.UserRole.values()));
        roleCombo.setValue(user.getRole());

        ComboBox<User.UserStatus> statusCombo = new ComboBox<>();
        statusCombo.setItems(FXCollections.observableArrayList(User.UserStatus.values()));
        statusCombo.setValue(user.getStatus());

        content.getChildren().addAll(
                new Label("Full Name:"), nameField,
                new Label("Email:"), emailField,
                new Label("Phone:"), phoneField,
                new Label("Role:"), roleCombo,
                new Label("Status:"), statusCombo
        );

        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                user.setFullName(nameField.getText().trim());
                user.setEmail(emailField.getText().trim());
                user.setPhone(phoneField.getText().trim());
                user.setRole(roleCombo.getValue());
                user.setStatus(statusCombo.getValue());
                userDAO.update(user);
                ViewManager.getInstance().showSuccess("User updated successfully");
                return user;
            }
            return null;
        });

        dialog.showAndWait();
        showUserManagement();
    }

    private void toggleUserStatus(User user) {
        User.UserStatus newStatus = user.getStatus() == User.UserStatus.ACTIVE 
                ? User.UserStatus.SUSPENDED 
                : User.UserStatus.ACTIVE;
        user.setStatus(newStatus);
        userDAO.update(user);
        ViewManager.getInstance().showSuccess("User status changed to " + newStatus);
        showUserManagement();
    }

    public void showLoanApprovals() {
        view.getChildren().clear();

        Label headerLabel = new Label("Loan Approvals");
        headerLabel.getStyleClass().add("page-header");

        // Pending loans
        VBox pendingSection = new VBox(15);
        pendingSection.getStyleClass().add("admin-section");
        pendingSection.setPadding(new Insets(20));

        Label pendingTitle = new Label("Pending Loan Applications");
        pendingTitle.getStyleClass().add("section-title");

        List<Loan> pendingLoans = loanService.getPendingLoans();

        if (pendingLoans.isEmpty()) {
            Label emptyLabel = new Label("No pending loan applications");
            emptyLabel.getStyleClass().add("empty-message");
            pendingSection.getChildren().addAll(pendingTitle, emptyLabel);
        } else {
            VBox loansList = new VBox(15);
            for (Loan loan : pendingLoans) {
                loansList.getChildren().add(createLoanApprovalCard(loan));
            }
            pendingSection.getChildren().addAll(pendingTitle, loansList);
        }

        // All loans table
        VBox allLoansSection = new VBox(15);
        allLoansSection.getStyleClass().add("admin-section");
        allLoansSection.setPadding(new Insets(20));

        Label allTitle = new Label("All Loans");
        allTitle.getStyleClass().add("section-title");

        TableView<Loan> table = createLoansTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        allLoansSection.getChildren().addAll(allTitle, table);

        ScrollPane scrollPane = new ScrollPane();
        VBox content = new VBox(25, pendingSection, allLoansSection);
        scrollPane.setContent(content);
        scrollPane.setFitToWidth(true);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        view.getChildren().addAll(headerLabel, scrollPane);
    }

    private HBox createLoanApprovalCard(Loan loan) {
        HBox card = new HBox(20);
        card.getStyleClass().add("loan-approval-card");
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER_LEFT);

        // Loan details
        VBox details = new VBox(5);
        HBox.setHgrow(details, Priority.ALWAYS);

        Label typeLabel = new Label(loan.getLoanType().getDisplayName() + " - " + loan.getLoanNumber());
        typeLabel.getStyleClass().add("loan-type-label");

        Label userLabel = new Label("Applicant: " + loan.getUserName());
        userLabel.getStyleClass().add("loan-detail");

        Label amountLabel = new Label(String.format("Amount: $%.2f | Tenure: %d months | EMI: $%.2f",
                loan.getPrincipalAmount(), loan.getTenureMonths(), loan.getEmiAmount()));
        amountLabel.getStyleClass().add("loan-detail");

        details.getChildren().addAll(typeLabel, userLabel, amountLabel);

        // Actions
        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_RIGHT);

        Button approveBtn = new Button("Approve");
        approveBtn.getStyleClass().add("approve-btn");
        approveBtn.setOnAction(e -> {
            if (ViewManager.getInstance().showConfirmation("Approve Loan",
                    "Approve loan " + loan.getLoanNumber() + "?")) {
                String adminId = AuthService.getInstance().getCurrentUser().getId();
                if (loanService.approveLoan(loan.getId(), adminId)) {
                    ViewManager.getInstance().showSuccess("Loan approved and disbursed");
                    showLoanApprovals();
                } else {
                    ViewManager.getInstance().showError("Failed to approve loan");
                }
            }
        });

        Button rejectBtn = new Button("Reject");
        rejectBtn.getStyleClass().add("reject-btn");
        rejectBtn.setOnAction(e -> {
            TextInputDialog reasonDialog = new TextInputDialog();
            reasonDialog.setTitle("Reject Loan");
            reasonDialog.setHeaderText("Enter rejection reason");
            reasonDialog.showAndWait().ifPresent(reason -> {
                if (loanService.rejectLoan(loan.getId(), reason)) {
                    ViewManager.getInstance().showSuccess("Loan rejected");
                    showLoanApprovals();
                }
            });
        });

        actions.getChildren().addAll(approveBtn, rejectBtn);

        card.getChildren().addAll(details, actions);
        return card;
    }

    private TableView<Loan> createLoansTable() {
        TableView<Loan> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(300);

        TableColumn<Loan, String> numberCol = new TableColumn<>("Loan #");
        numberCol.setCellValueFactory(new PropertyValueFactory<>("loanNumber"));

        TableColumn<Loan, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data -> 
                new javafx.beans.property.SimpleStringProperty(data.getValue().getLoanType().getDisplayName()));

        TableColumn<Loan, String> userCol = new TableColumn<>("Applicant");
        userCol.setCellValueFactory(new PropertyValueFactory<>("userName"));

        TableColumn<Loan, String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(data -> 
                new javafx.beans.property.SimpleStringProperty(
                        String.format("$%.2f", data.getValue().getPrincipalAmount())));

        TableColumn<Loan, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> 
                new javafx.beans.property.SimpleStringProperty(data.getValue().getStatus().name()));

        table.getColumns().addAll(numberCol, typeCol, userCol, amountCol, statusCol);

        List<Loan> allLoans = loanService.getAllLoans();
        table.setItems(FXCollections.observableArrayList(allLoans));

        return table;
    }

    public VBox getView() {
        return view;
    }
}
