package com.bankingsystem.controller;

import com.bankingsystem.model.account.Account;
import com.bankingsystem.model.account.Account.AccountType;
import com.bankingsystem.model.transaction.Transaction;
import com.bankingsystem.service.AccountService;
import com.bankingsystem.service.AuthService;
import com.bankingsystem.view.ViewManager;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.util.List;

public class AccountController {
    private VBox view;
    private final AccountService accountService;
    private VBox accountsContainer;
    private Account selectedAccount;

    public AccountController() {
        this.accountService = AccountService.getInstance();
        createView();
    }

    private void createView() {
        view = new VBox(25);
        view.getStyleClass().add("accounts-view");
        view.setPadding(new Insets(30));

        // Header
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        Label headerLabel = new Label("My Accounts");
        headerLabel.getStyleClass().add("page-header");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button newAccountBtn = new Button("+ New Account");
        newAccountBtn.getStyleClass().add("primary-button");
        newAccountBtn.setOnAction(e -> showNewAccountDialog());
        header.getChildren().addAll(headerLabel, spacer, newAccountBtn);

        // Accounts container
        accountsContainer = new VBox(20);
        loadAccounts();

        ScrollPane scrollPane = new ScrollPane(accountsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("accounts-scroll");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        view.getChildren().addAll(header, scrollPane);
    }

    private void loadAccounts() {
        accountsContainer.getChildren().clear();
        String userId = AuthService.getInstance().getCurrentUser().getId();
        List<Account> accounts = accountService.getAccountsByUserId(userId);

        if (accounts.isEmpty()) {
            Label emptyLabel = new Label("No accounts found. Create your first account!");
            emptyLabel.getStyleClass().add("empty-message");
            accountsContainer.getChildren().add(emptyLabel);
        } else {
            for (Account account : accounts) {
                accountsContainer.getChildren().add(createAccountCard(account));
            }
        }
    }

    private VBox createAccountCard(Account account) {
        VBox card = new VBox(15);
        card.getStyleClass().add("account-card");
        card.setPadding(new Insets(25));

        // Header row
        HBox headerRow = new HBox(15);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        VBox accountInfo = new VBox(5);
        Label typeLabel = new Label(account.getAccountType().getDisplayName());
        typeLabel.getStyleClass().add("account-type-label");
        Label numberLabel = new Label("Account: " + account.getAccountNumber());
        numberLabel.getStyleClass().add("account-number-label");
        accountInfo.getChildren().addAll(typeLabel, numberLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statusBadge = new Label(account.getStatus().name());
        statusBadge.getStyleClass().addAll("status-badge", 
                account.getStatus().name().toLowerCase() + "-status");

        headerRow.getChildren().addAll(accountInfo, spacer, statusBadge);

        // Balance row
        HBox balanceRow = new HBox(30);
        balanceRow.setAlignment(Pos.CENTER_LEFT);

        VBox balanceBox = new VBox(5);
        Label balanceTitle = new Label("Available Balance");
        balanceTitle.getStyleClass().add("balance-title");
        Label balanceValue = new Label(account.getFormattedBalance());
        balanceValue.getStyleClass().add("balance-value");
        balanceBox.getChildren().addAll(balanceTitle, balanceValue);

        VBox interestBox = new VBox(5);
        Label interestTitle = new Label("Interest Rate");
        interestTitle.getStyleClass().add("info-title");
        Label interestValue = new Label(account.getInterestRate() + "% p.a.");
        interestValue.getStyleClass().add("info-value");
        interestBox.getChildren().addAll(interestTitle, interestValue);

        VBox limitBox = new VBox(5);
        Label limitTitle = new Label("Daily Limit");
        limitTitle.getStyleClass().add("info-title");
        Label limitValue = new Label("$" + account.getDailyLimit());
        limitValue.getStyleClass().add("info-value");
        limitBox.getChildren().addAll(limitTitle, limitValue);

        balanceRow.getChildren().addAll(balanceBox, interestBox, limitBox);

        // Actions row
        HBox actionsRow = new HBox(10);
        actionsRow.setAlignment(Pos.CENTER_LEFT);

        Button depositBtn = new Button("Deposit");
        depositBtn.getStyleClass().add("action-btn");
        depositBtn.setOnAction(e -> showDepositDialog(account));

        Button withdrawBtn = new Button("Withdraw");
        withdrawBtn.getStyleClass().add("action-btn");
        withdrawBtn.setOnAction(e -> showWithdrawDialog(account));

        Button transferBtn = new Button("Transfer");
        transferBtn.getStyleClass().add("action-btn");
        transferBtn.setOnAction(e -> ViewManager.getInstance().showTransfer());

        Button historyBtn = new Button("History");
        historyBtn.getStyleClass().add("action-btn-secondary");
        historyBtn.setOnAction(e -> showTransactionHistory(account));

        actionsRow.getChildren().addAll(depositBtn, withdrawBtn, transferBtn, historyBtn);

        card.getChildren().addAll(headerRow, new Separator(), balanceRow, actionsRow);
        return card;
    }

    private void showNewAccountDialog() {
        Dialog<Account> dialog = new Dialog<>();
        dialog.setTitle("Create New Account");
        dialog.setHeaderText("Select account type");

        ButtonType createButtonType = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        ComboBox<AccountType> typeCombo = new ComboBox<>();
        typeCombo.setItems(FXCollections.observableArrayList(
                AccountType.SAVINGS, AccountType.CHECKING, AccountType.CURRENT));
        typeCombo.setPromptText("Select Account Type");
        typeCombo.setPrefWidth(300);

        content.getChildren().addAll(new Label("Account Type:"), typeCombo);
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == createButtonType && typeCombo.getValue() != null) {
                String userId = AuthService.getInstance().getCurrentUser().getId();
                return accountService.createAccount(userId, typeCombo.getValue());
            }
            return null;
        });

        dialog.showAndWait().ifPresent(account -> {
            ViewManager.getInstance().showSuccess("Account created successfully!\nAccount Number: " + account.getAccountNumber());
            loadAccounts();
        });
    }

    private void showDepositDialog(Account account) {
        Dialog<BigDecimal> dialog = new Dialog<>();
        dialog.setTitle("Deposit Funds");
        dialog.setHeaderText("Deposit to " + account.getAccountNumber());

        ButtonType depositButtonType = new ButtonType("Deposit", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(depositButtonType, ButtonType.CANCEL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        TextField amountField = new TextField();
        amountField.setPromptText("Enter amount");

        TextArea descField = new TextArea();
        descField.setPromptText("Description (optional)");
        descField.setPrefRowCount(2);

        content.getChildren().addAll(
                new Label("Amount ($):"), amountField,
                new Label("Description:"), descField
        );
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == depositButtonType) {
                try {
                    BigDecimal amount = new BigDecimal(amountField.getText().trim());
                    AccountService.TransactionResult result = accountService.deposit(
                            account.getId(), amount, descField.getText().trim());
                    
                    if (result.isSuccess()) {
                        ViewManager.getInstance().showSuccess(result.getMessage());
                    } else {
                        ViewManager.getInstance().showError(result.getMessage());
                    }
                } catch (NumberFormatException e) {
                    ViewManager.getInstance().showError("Invalid amount");
                }
            }
            return null;
        });

        dialog.showAndWait();
        loadAccounts();
    }

    private void showWithdrawDialog(Account account) {
        Dialog<BigDecimal> dialog = new Dialog<>();
        dialog.setTitle("Withdraw Funds");
        dialog.setHeaderText("Withdraw from " + account.getAccountNumber());

        ButtonType withdrawButtonType = new ButtonType("Withdraw", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(withdrawButtonType, ButtonType.CANCEL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        Label balanceLabel = new Label("Available: " + account.getFormattedBalance());
        balanceLabel.getStyleClass().add("info-label");

        TextField amountField = new TextField();
        amountField.setPromptText("Enter amount");

        TextArea descField = new TextArea();
        descField.setPromptText("Description (optional)");
        descField.setPrefRowCount(2);

        content.getChildren().addAll(
                balanceLabel,
                new Label("Amount ($):"), amountField,
                new Label("Description:"), descField
        );
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == withdrawButtonType) {
                try {
                    BigDecimal amount = new BigDecimal(amountField.getText().trim());
                    AccountService.TransactionResult result = accountService.withdraw(
                            account.getId(), amount, descField.getText().trim());
                    
                    if (result.isSuccess()) {
                        ViewManager.getInstance().showSuccess(result.getMessage());
                    } else {
                        ViewManager.getInstance().showError(result.getMessage());
                    }
                } catch (NumberFormatException e) {
                    ViewManager.getInstance().showError("Invalid amount");
                }
            }
            return null;
        });

        dialog.showAndWait();
        loadAccounts();
    }

    private void showTransactionHistory(Account account) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Transaction History");
        dialog.setHeaderText("Account: " + account.getAccountNumber());
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().setPrefSize(700, 500);

        TableView<Transaction> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Transaction, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(data -> 
                new javafx.beans.property.SimpleStringProperty(data.getValue().getFormattedDate()));

        TableColumn<Transaction, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data -> 
                new javafx.beans.property.SimpleStringProperty(data.getValue().getTransactionType().getDisplayName()));

        TableColumn<Transaction, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));

        TableColumn<Transaction, String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(data -> 
                new javafx.beans.property.SimpleStringProperty(data.getValue().getFormattedAmount()));

        TableColumn<Transaction, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> 
                new javafx.beans.property.SimpleStringProperty(data.getValue().getStatus().name()));

        table.getColumns().addAll(dateCol, typeCol, descCol, amountCol, statusCol);

        List<Transaction> transactions = accountService.getAccountTransactions(account.getId());
        table.setItems(FXCollections.observableArrayList(transactions));

        VBox content = new VBox(10);
        content.setPadding(new Insets(10));
        content.getChildren().add(table);
        VBox.setVgrow(table, Priority.ALWAYS);

        dialog.getDialogPane().setContent(content);
        dialog.showAndWait();
    }

    public void refresh() {
        loadAccounts();
    }

    public VBox getView() {
        return view;
    }
}
