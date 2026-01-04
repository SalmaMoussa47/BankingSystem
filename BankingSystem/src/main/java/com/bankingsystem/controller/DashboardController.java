package com.bankingsystem.controller;

import com.bankingsystem.model.account.Account;
import com.bankingsystem.model.transaction.Transaction;
import com.bankingsystem.service.AccountService;
import com.bankingsystem.service.AuthService;
import com.bankingsystem.service.NotificationService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.util.List;

public class DashboardController {
    private VBox view;
    private final AccountService accountService;
    private final NotificationService notificationService;

    public DashboardController() {
        this.accountService = AccountService.getInstance();
        this.notificationService = NotificationService.getInstance();
        createView();
    }

    private void createView() {
        view = new VBox(25);
        view.getStyleClass().add("dashboard-view");
        view.setPadding(new Insets(30));

        // Header
        Label headerLabel = new Label("Dashboard");
        headerLabel.getStyleClass().add("page-header");

        // Summary cards
        HBox summaryCards = createSummaryCards();

        // Quick actions
        VBox quickActions = createQuickActions();

        // Recent transactions
        VBox recentTransactions = createRecentTransactions();

        // Accounts overview
        VBox accountsOverview = createAccountsOverview();

        // Layout
        HBox mainContent = new HBox(25);
        VBox leftColumn = new VBox(25, quickActions, recentTransactions);
        leftColumn.setPrefWidth(600);
        VBox rightColumn = new VBox(25, accountsOverview);
        rightColumn.setPrefWidth(350);
        HBox.setHgrow(leftColumn, Priority.ALWAYS);
        mainContent.getChildren().addAll(leftColumn, rightColumn);

        view.getChildren().addAll(headerLabel, summaryCards, mainContent);
    }

    private HBox createSummaryCards() {
        HBox cards = new HBox(20);
        cards.setAlignment(Pos.CENTER_LEFT);

        String userId = AuthService.getInstance().getCurrentUser().getId();
        BigDecimal totalBalance = accountService.getTotalBalance(userId);
        List<Account> accounts = accountService.getAccountsByUserId(userId);
        int unreadNotifications = notificationService.getUnreadCount(userId);

        cards.getChildren().addAll(
                createSummaryCard("Total Balance", String.format("$%.2f", totalBalance), "💰", "balance-card"),
                createSummaryCard("Accounts", String.valueOf(accounts.size()), "🏦", "accounts-card"),
                createSummaryCard("Notifications", String.valueOf(unreadNotifications), "🔔", "notifications-card"),
                createSummaryCard("This Month", "+$0.00", "📈", "income-card")
        );

        return cards;
    }

    private VBox createSummaryCard(String title, String value, String icon, String styleClass) {
        VBox card = new VBox(10);
        card.getStyleClass().addAll("summary-card", styleClass);
        card.setPadding(new Insets(20));
        card.setPrefWidth(200);
        card.setAlignment(Pos.CENTER_LEFT);

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("card-icon");
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("card-title");
        header.getChildren().addAll(iconLabel, titleLabel);

        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("card-value");

        card.getChildren().addAll(header, valueLabel);
        return card;
    }

    private VBox createQuickActions() {
        VBox section = new VBox(15);
        section.getStyleClass().add("dashboard-section");
        section.setPadding(new Insets(20));

        Label sectionTitle = new Label("Quick Actions");
        sectionTitle.getStyleClass().add("section-title");

        GridPane actionsGrid = new GridPane();
        actionsGrid.setHgap(15);
        actionsGrid.setVgap(15);

        Button transferBtn = createActionButton("💸", "Transfer", "Send money to accounts");
        Button depositBtn = createActionButton("💵", "Deposit", "Add funds to account");
        Button withdrawBtn = createActionButton("🏧", "Withdraw", "Withdraw from account");
        Button payBillBtn = createActionButton("📄", "Pay Bills", "Pay utility bills");
        Button loanBtn = createActionButton("📋", "Apply Loan", "Apply for a loan");
        Button cardBtn = createActionButton("💳", "Cards", "Manage your cards");

        actionsGrid.add(transferBtn, 0, 0);
        actionsGrid.add(depositBtn, 1, 0);
        actionsGrid.add(withdrawBtn, 2, 0);
        actionsGrid.add(payBillBtn, 0, 1);
        actionsGrid.add(loanBtn, 1, 1);
        actionsGrid.add(cardBtn, 2, 1);

        section.getChildren().addAll(sectionTitle, actionsGrid);
        return section;
    }

    private Button createActionButton(String icon, String title, String description) {
        VBox content = new VBox(5);
        content.setAlignment(Pos.CENTER);
        
        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("action-icon");
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("action-title");
        Label descLabel = new Label(description);
        descLabel.getStyleClass().add("action-desc");
        descLabel.setWrapText(true);
        
        content.getChildren().addAll(iconLabel, titleLabel, descLabel);

        Button button = new Button();
        button.setGraphic(content);
        button.getStyleClass().add("action-button");
        button.setPrefSize(150, 100);

        return button;
    }

    private VBox createRecentTransactions() {
        VBox section = new VBox(15);
        section.getStyleClass().add("dashboard-section");
        section.setPadding(new Insets(20));

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        Label sectionTitle = new Label("Recent Transactions");
        sectionTitle.getStyleClass().add("section-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Hyperlink viewAllLink = new Hyperlink("View All");
        viewAllLink.getStyleClass().add("view-all-link");
        header.getChildren().addAll(sectionTitle, spacer, viewAllLink);

        VBox transactionsList = new VBox(10);
        transactionsList.getStyleClass().add("transactions-list");

        String userId = AuthService.getInstance().getCurrentUser().getId();
        List<Transaction> transactions = accountService.getRecentTransactions(userId, 5);

        if (transactions.isEmpty()) {
            Label emptyLabel = new Label("No recent transactions");
            emptyLabel.getStyleClass().add("empty-message");
            transactionsList.getChildren().add(emptyLabel);
        } else {
            for (Transaction transaction : transactions) {
                transactionsList.getChildren().add(createTransactionItem(transaction));
            }
        }

        section.getChildren().addAll(header, transactionsList);
        return section;
    }

    private HBox createTransactionItem(Transaction transaction) {
        HBox item = new HBox(15);
        item.getStyleClass().add("transaction-item");
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(10));

        // Icon
        String icon = switch (transaction.getTransactionType()) {
            case DEPOSIT -> "⬇️";
            case WITHDRAWAL -> "⬆️";
            case TRANSFER -> "↔️";
            case BILL_PAYMENT -> "📄";
            default -> "💰";
        };
        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("transaction-icon");

        // Details
        VBox details = new VBox(3);
        Label typeLabel = new Label(transaction.getTransactionType().getDisplayName());
        typeLabel.getStyleClass().add("transaction-type");
        Label descLabel = new Label(transaction.getDescription() != null ? 
                transaction.getDescription() : transaction.getTransactionId());
        descLabel.getStyleClass().add("transaction-desc");
        Label dateLabel = new Label(transaction.getFormattedDate());
        dateLabel.getStyleClass().add("transaction-date");
        details.getChildren().addAll(typeLabel, descLabel, dateLabel);
        HBox.setHgrow(details, Priority.ALWAYS);

        // Amount
        Label amountLabel = new Label(transaction.getFormattedAmount());
        amountLabel.getStyleClass().add(transaction.isCredit() ? "amount-credit" : "amount-debit");

        item.getChildren().addAll(iconLabel, details, amountLabel);
        return item;
    }

    private VBox createAccountsOverview() {
        VBox section = new VBox(15);
        section.getStyleClass().add("dashboard-section");
        section.setPadding(new Insets(20));

        Label sectionTitle = new Label("Your Accounts");
        sectionTitle.getStyleClass().add("section-title");

        VBox accountsList = new VBox(10);

        String userId = AuthService.getInstance().getCurrentUser().getId();
        List<Account> accounts = accountService.getAccountsByUserId(userId);

        if (accounts.isEmpty()) {
            Label emptyLabel = new Label("No accounts found");
            emptyLabel.getStyleClass().add("empty-message");
            accountsList.getChildren().add(emptyLabel);
        } else {
            for (Account account : accounts) {
                accountsList.getChildren().add(createAccountCard(account));
            }
        }

        section.getChildren().addAll(sectionTitle, accountsList);
        return section;
    }

    private VBox createAccountCard(Account account) {
        VBox card = new VBox(8);
        card.getStyleClass().add("account-card-small");
        card.setPadding(new Insets(15));

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label typeLabel = new Label(account.getAccountType().getDisplayName());
        typeLabel.getStyleClass().add("account-type");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label statusLabel = new Label(account.getStatus().name());
        statusLabel.getStyleClass().addAll("status-badge", 
                account.getStatus().name().toLowerCase() + "-status");
        header.getChildren().addAll(typeLabel, spacer, statusLabel);

        Label accountNumLabel = new Label(account.getMaskedAccountNumber());
        accountNumLabel.getStyleClass().add("account-number");

        Label balanceLabel = new Label(account.getFormattedBalance());
        balanceLabel.getStyleClass().add("account-balance");

        card.getChildren().addAll(header, accountNumLabel, balanceLabel);
        return card;
    }

    public void refresh() {
        createView();
    }

    public VBox getView() {
        refresh();
        return view;
    }
}
