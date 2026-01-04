package com.bankingsystem.controller;

import com.bankingsystem.model.account.Account;
import com.bankingsystem.model.common.Beneficiary;
import com.bankingsystem.service.AccountService;
import com.bankingsystem.service.AuthService;
import com.bankingsystem.service.BeneficiaryService;
import com.bankingsystem.view.ViewManager;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.util.List;

public class TransferController {
    private VBox view;
    private final AccountService accountService;
    private final BeneficiaryService beneficiaryService;
    
    private ComboBox<Account> fromAccountCombo;
    private ComboBox<Account> toAccountCombo;
    private ComboBox<Beneficiary> beneficiaryCombo;
    private TextField amountField;
    private TextArea descriptionField;
    private ToggleGroup transferTypeGroup;
    private VBox internalTransferPane;
    private VBox externalTransferPane;

    public TransferController() {
        this.accountService = AccountService.getInstance();
        this.beneficiaryService = BeneficiaryService.getInstance();
        createView();
    }

    private void createView() {
        view = new VBox(25);
        view.getStyleClass().add("transfer-view");
        view.setPadding(new Insets(30));

        // Header
        Label headerLabel = new Label("Transfer Funds");
        headerLabel.getStyleClass().add("page-header");

        // Transfer type selection
        HBox transferTypeBox = createTransferTypeSelection();

        // Transfer forms container
        StackPane formsContainer = new StackPane();
        internalTransferPane = createInternalTransferForm();
        externalTransferPane = createExternalTransferForm();
        externalTransferPane.setVisible(false);
        externalTransferPane.setManaged(false);
        formsContainer.getChildren().addAll(internalTransferPane, externalTransferPane);

        view.getChildren().addAll(headerLabel, transferTypeBox, formsContainer);
    }

    private HBox createTransferTypeSelection() {
        HBox box = new HBox(20);
        box.setAlignment(Pos.CENTER_LEFT);
        box.getStyleClass().add("transfer-type-box");
        box.setPadding(new Insets(15));

        transferTypeGroup = new ToggleGroup();

        RadioButton internalRadio = new RadioButton("Transfer to Own Account");
        internalRadio.setToggleGroup(transferTypeGroup);
        internalRadio.setSelected(true);
        internalRadio.getStyleClass().add("transfer-radio");

        RadioButton externalRadio = new RadioButton("Transfer to Beneficiary");
        externalRadio.setToggleGroup(transferTypeGroup);
        externalRadio.getStyleClass().add("transfer-radio");

        transferTypeGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            boolean isInternal = newVal == internalRadio;
            internalTransferPane.setVisible(isInternal);
            internalTransferPane.setManaged(isInternal);
            externalTransferPane.setVisible(!isInternal);
            externalTransferPane.setManaged(!isInternal);
        });

        box.getChildren().addAll(internalRadio, externalRadio);
        return box;
    }

    private VBox createInternalTransferForm() {
        VBox form = new VBox(20);
        form.getStyleClass().add("transfer-form");
        form.setPadding(new Insets(25));
        form.setMaxWidth(600);

        Label formTitle = new Label("Internal Transfer");
        formTitle.getStyleClass().add("form-section-title");

        // From Account
        VBox fromBox = new VBox(8);
        Label fromLabel = new Label("From Account");
        fromLabel.getStyleClass().add("field-label");
        fromAccountCombo = new ComboBox<>();
        fromAccountCombo.setPromptText("Select source account");
        fromAccountCombo.setPrefWidth(400);
        fromAccountCombo.setCellFactory(lv -> new AccountListCell());
        fromAccountCombo.setButtonCell(new AccountListCell());
        fromBox.getChildren().addAll(fromLabel, fromAccountCombo);

        // To Account
        VBox toBox = new VBox(8);
        Label toLabel = new Label("To Account");
        toLabel.getStyleClass().add("field-label");
        toAccountCombo = new ComboBox<>();
        toAccountCombo.setPromptText("Select destination account");
        toAccountCombo.setPrefWidth(400);
        toAccountCombo.setCellFactory(lv -> new AccountListCell());
        toAccountCombo.setButtonCell(new AccountListCell());
        toBox.getChildren().addAll(toLabel, toAccountCombo);

        // Amount
        VBox amountBox = new VBox(8);
        Label amountLabel = new Label("Amount ($)");
        amountLabel.getStyleClass().add("field-label");
        amountField = new TextField();
        amountField.setPromptText("Enter amount");
        amountField.getStyleClass().add("amount-field");
        amountBox.getChildren().addAll(amountLabel, amountField);

        // Description
        VBox descBox = new VBox(8);
        Label descLabel = new Label("Description (Optional)");
        descLabel.getStyleClass().add("field-label");
        descriptionField = new TextArea();
        descriptionField.setPromptText("Enter transfer description");
        descriptionField.setPrefRowCount(2);
        descBox.getChildren().addAll(descLabel, descriptionField);

        // Transfer button
        Button transferBtn = new Button("Transfer Now");
        transferBtn.getStyleClass().add("primary-button");
        transferBtn.setPrefWidth(200);
        transferBtn.setOnAction(e -> handleInternalTransfer());

        form.getChildren().addAll(formTitle, fromBox, toBox, amountBox, descBox, transferBtn);
        return form;
    }

    private VBox createExternalTransferForm() {
        VBox form = new VBox(20);
        form.getStyleClass().add("transfer-form");
        form.setPadding(new Insets(25));
        form.setMaxWidth(600);

        Label formTitle = new Label("Transfer to Beneficiary");
        formTitle.getStyleClass().add("form-section-title");

        // From Account
        VBox fromBox = new VBox(8);
        Label fromLabel = new Label("From Account");
        fromLabel.getStyleClass().add("field-label");
        ComboBox<Account> fromAccCombo = new ComboBox<>();
        fromAccCombo.setPromptText("Select source account");
        fromAccCombo.setPrefWidth(400);
        fromAccCombo.setCellFactory(lv -> new AccountListCell());
        fromAccCombo.setButtonCell(new AccountListCell());
        fromBox.getChildren().addAll(fromLabel, fromAccCombo);

        // Beneficiary
        VBox beneficiaryBox = new VBox(8);
        Label beneficiaryLabel = new Label("Beneficiary");
        beneficiaryLabel.getStyleClass().add("field-label");
        beneficiaryCombo = new ComboBox<>();
        beneficiaryCombo.setPromptText("Select beneficiary");
        beneficiaryCombo.setPrefWidth(400);
        beneficiaryCombo.setCellFactory(lv -> new BeneficiaryListCell());
        beneficiaryCombo.setButtonCell(new BeneficiaryListCell());
        
        Hyperlink addBeneficiaryLink = new Hyperlink("+ Add New Beneficiary");
        addBeneficiaryLink.setOnAction(e -> ViewManager.getInstance().showBeneficiaries());
        
        beneficiaryBox.getChildren().addAll(beneficiaryLabel, beneficiaryCombo, addBeneficiaryLink);

        // Amount
        VBox amountBox = new VBox(8);
        Label amountLabel = new Label("Amount ($)");
        amountLabel.getStyleClass().add("field-label");
        TextField extAmountField = new TextField();
        extAmountField.setPromptText("Enter amount");
        extAmountField.getStyleClass().add("amount-field");
        amountBox.getChildren().addAll(amountLabel, extAmountField);

        // Description
        VBox descBox = new VBox(8);
        Label descLabel = new Label("Description (Optional)");
        descLabel.getStyleClass().add("field-label");
        TextArea extDescField = new TextArea();
        extDescField.setPromptText("Enter transfer description");
        extDescField.setPrefRowCount(2);
        descBox.getChildren().addAll(descLabel, extDescField);

        // Transfer button
        Button transferBtn = new Button("Transfer Now");
        transferBtn.getStyleClass().add("primary-button");
        transferBtn.setPrefWidth(200);
        transferBtn.setOnAction(e -> {
            if (fromAccCombo.getValue() == null || beneficiaryCombo.getValue() == null) {
                ViewManager.getInstance().showError("Please select account and beneficiary");
                return;
            }
            try {
                BigDecimal amount = new BigDecimal(extAmountField.getText().trim());
                BeneficiaryService.TransferResult result = beneficiaryService.transferToBeneficiary(
                        fromAccCombo.getValue().getId(),
                        beneficiaryCombo.getValue().getId(),
                        amount,
                        extDescField.getText().trim()
                );
                if (result.isSuccess()) {
                    ViewManager.getInstance().showSuccess(result.getMessage());
                    extAmountField.clear();
                    extDescField.clear();
                    refresh();
                } else {
                    ViewManager.getInstance().showError(result.getMessage());
                }
            } catch (NumberFormatException ex) {
                ViewManager.getInstance().showError("Invalid amount");
            }
        });

        form.getChildren().addAll(formTitle, fromBox, beneficiaryBox, amountBox, descBox, transferBtn);
        
        // Load data for external form
        String userId = AuthService.getInstance().getCurrentUser().getId();
        fromAccCombo.setItems(FXCollections.observableArrayList(accountService.getAccountsByUserId(userId)));
        
        return form;
    }

    private void handleInternalTransfer() {
        Account fromAccount = fromAccountCombo.getValue();
        Account toAccount = toAccountCombo.getValue();

        if (fromAccount == null || toAccount == null) {
            ViewManager.getInstance().showError("Please select both accounts");
            return;
        }

        if (fromAccount.getId() == toAccount.getId()) {
            ViewManager.getInstance().showError("Cannot transfer to the same account");
            return;
        }

        try {
            BigDecimal amount = new BigDecimal(amountField.getText().trim());
            
            if (ViewManager.getInstance().showConfirmation("Confirm Transfer",
                    String.format("Transfer $%.2f from %s to %s?", 
                            amount, fromAccount.getMaskedAccountNumber(), toAccount.getMaskedAccountNumber()))) {
                
                AccountService.TransactionResult result = accountService.transfer(
                        fromAccount.getId(), toAccount.getId(), amount, descriptionField.getText().trim());

                if (result.isSuccess()) {
                    ViewManager.getInstance().showSuccess(result.getMessage());
                    amountField.clear();
                    descriptionField.clear();
                    refresh();
                } else {
                    ViewManager.getInstance().showError(result.getMessage());
                }
            }
        } catch (NumberFormatException e) {
            ViewManager.getInstance().showError("Invalid amount");
        }
    }

    public void refresh() {
        String userId = AuthService.getInstance().getCurrentUser().getId();
        List<Account> accounts = accountService.getAccountsByUserId(userId);
        List<Beneficiary> beneficiaries = beneficiaryService.getBeneficiaries(userId);

        fromAccountCombo.setItems(FXCollections.observableArrayList(accounts));
        toAccountCombo.setItems(FXCollections.observableArrayList(accounts));
        beneficiaryCombo.setItems(FXCollections.observableArrayList(beneficiaries));
    }

    public VBox getView() {
        return view;
    }

    // Custom cell for Account ComboBox
    private static class AccountListCell extends ListCell<Account> {
        @Override
        protected void updateItem(Account account, boolean empty) {
            super.updateItem(account, empty);
            if (empty || account == null) {
                setText(null);
            } else {
                setText(String.format("%s - %s ($%.2f)", 
                        account.getAccountType().getDisplayName(),
                        account.getMaskedAccountNumber(),
                        account.getBalance()));
            }
        }
    }

    // Custom cell for Beneficiary ComboBox
    private static class BeneficiaryListCell extends ListCell<Beneficiary> {
        @Override
        protected void updateItem(Beneficiary beneficiary, boolean empty) {
            super.updateItem(beneficiary, empty);
            if (empty || beneficiary == null) {
                setText(null);
            } else {
                setText(String.format("%s - %s (%s)", 
                        beneficiary.getDisplayName(),
                        beneficiary.getMaskedAccountNumber(),
                        beneficiary.getBankName()));
            }
        }
    }
}
