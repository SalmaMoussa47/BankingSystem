package com.bankingsystem.controller;

import com.bankingsystem.model.account.Account;
import com.bankingsystem.model.card.Card;
import com.bankingsystem.model.card.Card.CardType;
import com.bankingsystem.model.card.Card.CardStatus;
import com.bankingsystem.service.AccountService;
import com.bankingsystem.service.AuthService;
import com.bankingsystem.service.CardService;
import com.bankingsystem.view.ViewManager;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.List;

public class CardController {
    private VBox view;
    private final CardService cardService;
    private final AccountService accountService;
    private FlowPane cardsContainer;

    public CardController() {
        this.cardService = CardService.getInstance();
        this.accountService = AccountService.getInstance();
        createView();
    }

    private void createView() {
        view = new VBox(25);
        view.getStyleClass().add("cards-view");
        view.setPadding(new Insets(30));

        // Header
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        Label headerLabel = new Label("My Cards");
        headerLabel.getStyleClass().add("page-header");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button newCardBtn = new Button("+ Request New Card");
        newCardBtn.getStyleClass().add("primary-button");
        newCardBtn.setOnAction(e -> showNewCardDialog());
        header.getChildren().addAll(headerLabel, spacer, newCardBtn);

        // Cards container
        cardsContainer = new FlowPane(20, 20);
        cardsContainer.setPadding(new Insets(10));

        ScrollPane scrollPane = new ScrollPane(cardsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("cards-scroll");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        view.getChildren().addAll(header, scrollPane);
        loadCards();
    }

    private void loadCards() {
        cardsContainer.getChildren().clear();
        String userId = AuthService.getInstance().getCurrentUser().getId();
        List<Card> cards = cardService.getCardsByUserId(userId);

        if (cards.isEmpty()) {
            Label emptyLabel = new Label("No cards found. Request a new card to get started!");
            emptyLabel.getStyleClass().add("empty-message");
            cardsContainer.getChildren().add(emptyLabel);
        } else {
            for (Card card : cards) {
                cardsContainer.getChildren().add(createCardVisual(card));
            }
        }
    }

    private VBox createCardVisual(Card card) {
        VBox cardContainer = new VBox(15);
        cardContainer.setAlignment(Pos.CENTER);

        // Card visual
        StackPane cardVisual = new StackPane();
        cardVisual.setPrefSize(340, 200);
        cardVisual.getStyleClass().add("credit-card");
        
        // Gradient background based on card type
        String gradientClass = switch (card.getCardType()) {
            case DEBIT -> "card-gradient-blue";
            case CREDIT -> "card-gradient-gold";
            case PREPAID -> "card-gradient-green";
            case VIRTUAL -> "card-gradient-purple";
        };
        cardVisual.getStyleClass().add(gradientClass);

        VBox cardContent = new VBox(15);
        cardContent.setPadding(new Insets(25));
        cardContent.setAlignment(Pos.TOP_LEFT);

        // Card type and bank name
        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label bankLabel = new Label("SecureBank");
        bankLabel.getStyleClass().add("card-bank-name");
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);
        Label typeLabel = new Label(card.getCardType().getDisplayName());
        typeLabel.getStyleClass().add("card-type-badge");
        topRow.getChildren().addAll(bankLabel, topSpacer, typeLabel);

        // Card number
        Label numberLabel = new Label(card.getMaskedCardNumber());
        numberLabel.getStyleClass().add("card-number-display");

        // Card details row
        HBox detailsRow = new HBox(40);
        detailsRow.setAlignment(Pos.BOTTOM_LEFT);

        VBox holderBox = new VBox(3);
        Label holderTitle = new Label("CARD HOLDER");
        holderTitle.getStyleClass().add("card-detail-title");
        Label holderName = new Label(AuthService.getInstance().getCurrentUser().getFullName().toUpperCase());
        holderName.getStyleClass().add("card-detail-value");
        holderBox.getChildren().addAll(holderTitle, holderName);

        VBox expiryBox = new VBox(3);
        Label expiryTitle = new Label("EXPIRES");
        expiryTitle.getStyleClass().add("card-detail-title");
        Label expiryValue = new Label(card.getFormattedExpiry());
        expiryValue.getStyleClass().add("card-detail-value");
        expiryBox.getChildren().addAll(expiryTitle, expiryValue);

        VBox cvvBox = new VBox(3);
        Label cvvTitle = new Label("CVV");
        cvvTitle.getStyleClass().add("card-detail-title");
        Label cvvValue = new Label("***");
        cvvValue.getStyleClass().add("card-detail-value");
        cvvBox.getChildren().addAll(cvvTitle, cvvValue);

        detailsRow.getChildren().addAll(holderBox, expiryBox, cvvBox);

        Region middleSpacer = new Region();
        VBox.setVgrow(middleSpacer, Priority.ALWAYS);

        cardContent.getChildren().addAll(topRow, middleSpacer, numberLabel, detailsRow);
        cardVisual.getChildren().add(cardContent);

        // Status badge
        if (card.getStatus() != CardStatus.ACTIVE) {
            Label statusOverlay = new Label(card.getStatus().name());
            statusOverlay.getStyleClass().add("card-status-overlay");
            cardVisual.getChildren().add(statusOverlay);
        }

        // Card actions
        HBox actionsRow = new HBox(10);
        actionsRow.setAlignment(Pos.CENTER);

        if (card.getStatus() == CardStatus.ACTIVE) {
            Button blockBtn = new Button("Block");
            blockBtn.getStyleClass().add("action-btn-danger");
            blockBtn.setOnAction(e -> {
                if (ViewManager.getInstance().showConfirmation("Block Card", 
                        "Are you sure you want to block this card?")) {
                    cardService.blockCard(card.getId());
                    loadCards();
                }
            });

            Button settingsBtn = new Button("Settings");
            settingsBtn.getStyleClass().add("action-btn-secondary");
            settingsBtn.setOnAction(e -> showCardSettings(card));

            actionsRow.getChildren().addAll(blockBtn, settingsBtn);
        } else if (card.getStatus() == CardStatus.BLOCKED) {
            Button unblockBtn = new Button("Unblock");
            unblockBtn.getStyleClass().add("action-btn");
            unblockBtn.setOnAction(e -> {
                cardService.unblockCard(card.getId());
                loadCards();
            });
            actionsRow.getChildren().add(unblockBtn);
        }

        // Card info
        HBox infoRow = new HBox(20);
        infoRow.setAlignment(Pos.CENTER);
        Label limitLabel = new Label(String.format("Daily Limit: $%.2f", card.getDailyLimit()));
        limitLabel.getStyleClass().add("card-info-label");
        Label intlLabel = new Label("International: " + (card.isInternationalEnabled() ? "✓" : "✗"));
        intlLabel.getStyleClass().add("card-info-label");
        infoRow.getChildren().addAll(limitLabel, intlLabel);

        cardContainer.getChildren().addAll(cardVisual, actionsRow, infoRow);
        return cardContainer;
    }

    private void showNewCardDialog() {
        Dialog<Card> dialog = new Dialog<>();
        dialog.setTitle("Request New Card");
        dialog.setHeaderText("Select card details");

        ButtonType requestButtonType = new ButtonType("Request", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(requestButtonType, ButtonType.CANCEL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setPrefWidth(350);

        // Account selection
        String userId = AuthService.getInstance().getCurrentUser().getId();
        ComboBox<Account> accountCombo = new ComboBox<>();
        accountCombo.setItems(FXCollections.observableArrayList(accountService.getAccountsByUserId(userId)));
        accountCombo.setPromptText("Select Account");
        accountCombo.setPrefWidth(Double.MAX_VALUE);

        // Card type
        ComboBox<CardType> typeCombo = new ComboBox<>();
        typeCombo.setItems(FXCollections.observableArrayList(CardType.values()));
        typeCombo.setPromptText("Select Card Type");
        typeCombo.setPrefWidth(Double.MAX_VALUE);

        // PIN
        PasswordField pinField = new PasswordField();
        pinField.setPromptText("Set 4-digit PIN");

        PasswordField confirmPinField = new PasswordField();
        confirmPinField.setPromptText("Confirm PIN");

        content.getChildren().addAll(
                new Label("Link to Account:"), accountCombo,
                new Label("Card Type:"), typeCombo,
                new Label("Set PIN:"), pinField,
                new Label("Confirm PIN:"), confirmPinField
        );

        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == requestButtonType) {
                if (accountCombo.getValue() == null || typeCombo.getValue() == null) {
                    ViewManager.getInstance().showError("Please select account and card type");
                    return null;
                }

                String pin = pinField.getText();
                String confirmPin = confirmPinField.getText();

                if (!pin.equals(confirmPin)) {
                    ViewManager.getInstance().showError("PINs do not match");
                    return null;
                }

                CardService.CardResult result = cardService.createCard(
                        userId, accountCombo.getValue().getId(), typeCombo.getValue(), pin);

                if (result.isSuccess()) {
                    ViewManager.getInstance().showSuccess(result.getMessage() + 
                            "\nCard Number: " + result.getCard().getMaskedCardNumber());
                    return result.getCard();
                } else {
                    ViewManager.getInstance().showError(result.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait();
        loadCards();
    }

    private void showCardSettings(Card card) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Card Settings");
        dialog.setHeaderText("Manage card: " + card.getMaskedCardNumber());

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        content.setPrefWidth(350);

        // Daily limit
        VBox limitBox = new VBox(5);
        Label limitLabel = new Label("Daily Limit ($)");
        TextField limitField = new TextField(card.getDailyLimit().toString());
        limitBox.getChildren().addAll(limitLabel, limitField);

        // International toggle
        CheckBox intlCheckbox = new CheckBox("Enable International Transactions");
        intlCheckbox.setSelected(card.isInternationalEnabled());

        // Change PIN section
        TitledPane pinPane = new TitledPane();
        pinPane.setText("Change PIN");
        pinPane.setExpanded(false);

        VBox pinContent = new VBox(10);
        pinContent.setPadding(new Insets(10));
        PasswordField currentPinField = new PasswordField();
        currentPinField.setPromptText("Current PIN");
        PasswordField newPinField = new PasswordField();
        newPinField.setPromptText("New PIN");
        PasswordField confirmNewPinField = new PasswordField();
        confirmNewPinField.setPromptText("Confirm New PIN");
        Button changePinBtn = new Button("Change PIN");
        changePinBtn.setOnAction(e -> {
            if (!newPinField.getText().equals(confirmNewPinField.getText())) {
                ViewManager.getInstance().showError("New PINs do not match");
                return;
            }
            if (cardService.changePin(card.getId(), currentPinField.getText(), newPinField.getText())) {
                ViewManager.getInstance().showSuccess("PIN changed successfully");
                currentPinField.clear();
                newPinField.clear();
                confirmNewPinField.clear();
            } else {
                ViewManager.getInstance().showError("Failed to change PIN. Check current PIN.");
            }
        });
        pinContent.getChildren().addAll(currentPinField, newPinField, confirmNewPinField, changePinBtn);
        pinPane.setContent(pinContent);

        content.getChildren().addAll(limitBox, intlCheckbox, pinPane);
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    java.math.BigDecimal newLimit = new java.math.BigDecimal(limitField.getText().trim());
                    cardService.updateDailyLimit(card.getId(), newLimit);
                    cardService.toggleInternational(card.getId(), intlCheckbox.isSelected());
                    ViewManager.getInstance().showSuccess("Card settings updated");
                } catch (NumberFormatException e) {
                    ViewManager.getInstance().showError("Invalid limit amount");
                }
            }
            return null;
        });

        dialog.showAndWait();
        loadCards();
    }

    public void refresh() {
        loadCards();
    }

    public VBox getView() {
        return view;
    }
}
