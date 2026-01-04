package com.bankingsystem.controller;

import com.bankingsystem.model.account.Account;
import com.bankingsystem.model.loan.Loan;
import com.bankingsystem.model.loan.Loan.LoanType;
import com.bankingsystem.model.loan.Loan.LoanStatus;
import com.bankingsystem.service.AccountService;
import com.bankingsystem.service.AuthService;
import com.bankingsystem.service.LoanService;
import com.bankingsystem.view.ViewManager;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.util.List;

public class LoanController {
    private VBox view;
    private final LoanService loanService;
    private final AccountService accountService;
    private VBox loansContainer;
    private VBox calculatorPane;

    public LoanController() {
        this.loanService = LoanService.getInstance();
        this.accountService = AccountService.getInstance();
        createView();
    }

    private void createView() {
        view = new VBox(25);
        view.getStyleClass().add("loans-view");
        view.setPadding(new Insets(30));

        // Header
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        Label headerLabel = new Label("Loans");
        headerLabel.getStyleClass().add("page-header");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button applyBtn = new Button("+ Apply for Loan");
        applyBtn.getStyleClass().add("primary-button");
        applyBtn.setOnAction(e -> showApplyLoanDialog());
        header.getChildren().addAll(headerLabel, spacer, applyBtn);

        // Main content
        HBox mainContent = new HBox(25);
        
        // Loans list
        VBox loansSection = new VBox(15);
        loansSection.setPrefWidth(600);
        Label loansTitle = new Label("My Loans");
        loansTitle.getStyleClass().add("section-title");
        loansContainer = new VBox(15);
        ScrollPane scrollPane = new ScrollPane(loansContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(400);
        loansSection.getChildren().addAll(loansTitle, scrollPane);
        HBox.setHgrow(loansSection, Priority.ALWAYS);

        // EMI Calculator
        calculatorPane = createEMICalculator();

        mainContent.getChildren().addAll(loansSection, calculatorPane);

        view.getChildren().addAll(header, mainContent);
        loadLoans();
    }

    private void loadLoans() {
        loansContainer.getChildren().clear();
        String userId = AuthService.getInstance().getCurrentUser().getId();
        List<Loan> loans = loanService.getLoansByUserId(userId);

        if (loans.isEmpty()) {
            Label emptyLabel = new Label("No loans found. Apply for a loan to get started!");
            emptyLabel.getStyleClass().add("empty-message");
            loansContainer.getChildren().add(emptyLabel);
        } else {
            for (Loan loan : loans) {
                loansContainer.getChildren().add(createLoanCard(loan));
            }
        }
    }

    private VBox createLoanCard(Loan loan) {
        VBox card = new VBox(15);
        card.getStyleClass().add("loan-card");
        card.setPadding(new Insets(20));

        // Header
        HBox headerRow = new HBox(15);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        
        VBox loanInfo = new VBox(3);
        Label typeLabel = new Label(loan.getLoanType().getDisplayName());
        typeLabel.getStyleClass().add("loan-type-label");
        Label numberLabel = new Label("Loan #" + loan.getLoanNumber());
        numberLabel.getStyleClass().add("loan-number-label");
        loanInfo.getChildren().addAll(typeLabel, numberLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statusBadge = new Label(loan.getStatus().name());
        statusBadge.getStyleClass().addAll("status-badge", 
                loan.getStatus().name().toLowerCase() + "-status");

        headerRow.getChildren().addAll(loanInfo, spacer, statusBadge);

        // Details grid
        GridPane detailsGrid = new GridPane();
        detailsGrid.setHgap(30);
        detailsGrid.setVgap(10);

        addDetailItem(detailsGrid, 0, 0, "Principal", String.format("$%.2f", loan.getPrincipalAmount()));
        addDetailItem(detailsGrid, 1, 0, "Interest Rate", loan.getInterestRate() + "%");
        addDetailItem(detailsGrid, 2, 0, "Tenure", loan.getTenureMonths() + " months");
        addDetailItem(detailsGrid, 0, 1, "EMI", String.format("$%.2f", loan.getEmiAmount()));
        addDetailItem(detailsGrid, 1, 1, "Total Amount", String.format("$%.2f", loan.getTotalAmount()));
        addDetailItem(detailsGrid, 2, 1, "Outstanding", String.format("$%.2f", loan.getOutstandingAmount()));

        // Progress bar (for active loans)
        VBox progressBox = new VBox(5);
        if (loan.getStatus() == LoanStatus.ACTIVE) {
            Label progressLabel = new Label(String.format("Repayment Progress: %.1f%%", loan.getProgressPercentage()));
            progressLabel.getStyleClass().add("progress-label");
            ProgressBar progressBar = new ProgressBar(loan.getProgressPercentage() / 100);
            progressBar.setPrefWidth(Double.MAX_VALUE);
            progressBar.getStyleClass().add("loan-progress");
            progressBox.getChildren().addAll(progressLabel, progressBar);
        }

        // Actions
        HBox actionsRow = new HBox(10);
        if (loan.getStatus() == LoanStatus.ACTIVE) {
            Button payEmiBtn = new Button("Pay EMI");
            payEmiBtn.getStyleClass().add("action-btn");
            payEmiBtn.setOnAction(e -> showPayEMIDialog(loan));

            Button prepayBtn = new Button("Prepay");
            prepayBtn.getStyleClass().add("action-btn-secondary");
            prepayBtn.setOnAction(e -> showPrepayDialog(loan));

            actionsRow.getChildren().addAll(payEmiBtn, prepayBtn);
        }

        card.getChildren().addAll(headerRow, new Separator(), detailsGrid, progressBox, actionsRow);
        return card;
    }

    private void addDetailItem(GridPane grid, int col, int row, String label, String value) {
        VBox box = new VBox(3);
        Label labelNode = new Label(label);
        labelNode.getStyleClass().add("detail-label");
        Label valueNode = new Label(value);
        valueNode.getStyleClass().add("detail-value");
        box.getChildren().addAll(labelNode, valueNode);
        grid.add(box, col, row);
    }

    private VBox createEMICalculator() {
        VBox calculator = new VBox(15);
        calculator.getStyleClass().add("calculator-pane");
        calculator.setPadding(new Insets(20));
        calculator.setPrefWidth(350);

        Label title = new Label("EMI Calculator");
        title.getStyleClass().add("section-title");

        // Loan Type
        ComboBox<LoanType> typeCombo = new ComboBox<>();
        typeCombo.setItems(FXCollections.observableArrayList(LoanType.values()));
        typeCombo.setPromptText("Select Loan Type");
        typeCombo.setPrefWidth(Double.MAX_VALUE);

        // Amount
        TextField amountField = new TextField();
        amountField.setPromptText("Loan Amount ($)");

        // Tenure
        TextField tenureField = new TextField();
        tenureField.setPromptText("Tenure (months)");

        // Interest Rate (auto-filled based on type)
        TextField rateField = new TextField();
        rateField.setPromptText("Interest Rate (%)");

        typeCombo.setOnAction(e -> {
            if (typeCombo.getValue() != null) {
                rateField.setText(String.valueOf(typeCombo.getValue().getDefaultRate()));
            }
        });

        // Result labels
        Label emiResult = new Label("Monthly EMI: -");
        emiResult.getStyleClass().add("calculator-result");
        Label totalResult = new Label("Total Amount: -");
        totalResult.getStyleClass().add("calculator-result");
        Label interestResult = new Label("Total Interest: -");
        interestResult.getStyleClass().add("calculator-result");

        // Calculate button
        Button calculateBtn = new Button("Calculate");
        calculateBtn.getStyleClass().add("secondary-button");
        calculateBtn.setPrefWidth(Double.MAX_VALUE);
        calculateBtn.setOnAction(e -> {
            try {
                BigDecimal amount = new BigDecimal(amountField.getText().trim());
                BigDecimal rate = new BigDecimal(rateField.getText().trim());
                int tenure = Integer.parseInt(tenureField.getText().trim());

                LoanService.EMICalculation calc = loanService.calculateEMI(amount, rate, tenure);
                
                emiResult.setText(String.format("Monthly EMI: $%.2f", calc.getEmi()));
                totalResult.setText(String.format("Total Amount: $%.2f", calc.getTotalAmount()));
                interestResult.setText(String.format("Total Interest: $%.2f", calc.getTotalInterest()));
            } catch (Exception ex) {
                ViewManager.getInstance().showError("Please enter valid values");
            }
        });

        calculator.getChildren().addAll(
                title, 
                new Label("Loan Type:"), typeCombo,
                new Label("Amount:"), amountField,
                new Label("Tenure (months):"), tenureField,
                new Label("Interest Rate (%):"), rateField,
                calculateBtn,
                new Separator(),
                emiResult, totalResult, interestResult
        );

        return calculator;
    }

    private void showApplyLoanDialog() {
        Dialog<Loan> dialog = new Dialog<>();
        dialog.setTitle("Apply for Loan");
        dialog.setHeaderText("Fill in loan details");

        ButtonType applyButtonType = new ButtonType("Apply", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(applyButtonType, ButtonType.CANCEL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setPrefWidth(400);

        ComboBox<LoanType> typeCombo = new ComboBox<>();
        typeCombo.setItems(FXCollections.observableArrayList(LoanType.values()));
        typeCombo.setPromptText("Select Loan Type");
        typeCombo.setPrefWidth(Double.MAX_VALUE);

        TextField amountField = new TextField();
        amountField.setPromptText("Enter loan amount");

        TextField tenureField = new TextField();
        tenureField.setPromptText("Enter tenure in months");

        Label rateLabel = new Label("Interest Rate: -");
        typeCombo.setOnAction(e -> {
            if (typeCombo.getValue() != null) {
                rateLabel.setText("Interest Rate: " + typeCombo.getValue().getDefaultRate() + "%");
            }
        });

        content.getChildren().addAll(
                new Label("Loan Type:"), typeCombo,
                new Label("Amount ($):"), amountField,
                new Label("Tenure (months):"), tenureField,
                rateLabel
        );

        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == applyButtonType) {
                try {
                    LoanType type = typeCombo.getValue();
                    BigDecimal amount = new BigDecimal(amountField.getText().trim());
                    int tenure = Integer.parseInt(tenureField.getText().trim());

                    if (type == null) {
                        ViewManager.getInstance().showError("Please select loan type");
                        return null;
                    }

                    String userId = AuthService.getInstance().getCurrentUser().getId();
                    LoanService.LoanApplicationResult result = loanService.applyForLoan(
                            userId, type, amount, tenure);

                    if (result.isSuccess()) {
                        ViewManager.getInstance().showSuccess(result.getMessage());
                        return result.getLoan();
                    } else {
                        ViewManager.getInstance().showError(result.getMessage());
                    }
                } catch (NumberFormatException e) {
                    ViewManager.getInstance().showError("Please enter valid numbers");
                }
            }
            return null;
        });

        dialog.showAndWait();
        loadLoans();
    }

    private void showPayEMIDialog(Loan loan) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Pay EMI");
        dialog.setHeaderText("Pay EMI for Loan #" + loan.getLoanNumber());

        ButtonType payButtonType = new ButtonType("Pay", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(payButtonType, ButtonType.CANCEL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        Label emiLabel = new Label(String.format("EMI Amount: $%.2f", loan.getEmiAmount()));
        emiLabel.getStyleClass().add("info-label");

        String userId = AuthService.getInstance().getCurrentUser().getId();
        ComboBox<Account> accountCombo = new ComboBox<>();
        accountCombo.setItems(FXCollections.observableArrayList(accountService.getAccountsByUserId(userId)));
        accountCombo.setPromptText("Select account to pay from");
        accountCombo.setPrefWidth(300);

        content.getChildren().addAll(emiLabel, new Label("Pay from:"), accountCombo);
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == payButtonType && accountCombo.getValue() != null) {
                LoanService.PaymentResult result = loanService.payEMI(
                        loan.getId(), accountCombo.getValue().getId());
                
                if (result.isSuccess()) {
                    ViewManager.getInstance().showSuccess(result.getMessage());
                } else {
                    ViewManager.getInstance().showError(result.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait();
        loadLoans();
    }

    private void showPrepayDialog(Loan loan) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Prepay Loan");
        dialog.setHeaderText("Prepay Loan #" + loan.getLoanNumber());

        ButtonType payButtonType = new ButtonType("Prepay", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(payButtonType, ButtonType.CANCEL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        Label outstandingLabel = new Label(String.format("Outstanding: $%.2f", loan.getOutstandingAmount()));
        outstandingLabel.getStyleClass().add("info-label");

        TextField amountField = new TextField();
        amountField.setPromptText("Enter prepayment amount");

        String userId = AuthService.getInstance().getCurrentUser().getId();
        ComboBox<Account> accountCombo = new ComboBox<>();
        accountCombo.setItems(FXCollections.observableArrayList(accountService.getAccountsByUserId(userId)));
        accountCombo.setPromptText("Select account");
        accountCombo.setPrefWidth(300);

        content.getChildren().addAll(outstandingLabel, 
                new Label("Amount ($):"), amountField,
                new Label("Pay from:"), accountCombo);
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == payButtonType && accountCombo.getValue() != null) {
                try {
                    BigDecimal amount = new BigDecimal(amountField.getText().trim());
                    LoanService.PaymentResult result = loanService.prepayLoan(
                            loan.getId(), accountCombo.getValue().getId(), amount);
                    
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
        loadLoans();
    }

    public void refresh() {
        loadLoans();
    }

    public VBox getView() {
        return view;
    }
}
