package com.bankingsystem.controller;

import com.bankingsystem.model.common.Beneficiary;
import com.bankingsystem.service.AuthService;
import com.bankingsystem.service.BeneficiaryService;
import com.bankingsystem.view.ViewManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

public class BeneficiaryController {
    private VBox view;
    private final BeneficiaryService beneficiaryService;
    private VBox beneficiariesContainer;

    public BeneficiaryController() {
        this.beneficiaryService = BeneficiaryService.getInstance();
        createView();
    }

    private void createView() {
        view = new VBox(25);
        view.getStyleClass().add("beneficiaries-view");
        view.setPadding(new Insets(30));

        // Header
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        Label headerLabel = new Label("Beneficiaries");
        headerLabel.getStyleClass().add("page-header");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button addBtn = new Button("+ Add Beneficiary");
        addBtn.getStyleClass().add("primary-button");
        addBtn.setOnAction(e -> showAddBeneficiaryDialog());
        header.getChildren().addAll(headerLabel, spacer, addBtn);

        // Beneficiaries container
        beneficiariesContainer = new VBox(15);
        
        ScrollPane scrollPane = new ScrollPane(beneficiariesContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("beneficiaries-scroll");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        view.getChildren().addAll(header, scrollPane);
        loadBeneficiaries();
    }

    private void loadBeneficiaries() {
        beneficiariesContainer.getChildren().clear();
        String userId = AuthService.getInstance().getCurrentUser().getId();
        List<Beneficiary> beneficiaries = beneficiaryService.getBeneficiaries(userId);

        if (beneficiaries.isEmpty()) {
            Label emptyLabel = new Label("No beneficiaries found. Add a beneficiary to start transferring!");
            emptyLabel.getStyleClass().add("empty-message");
            beneficiariesContainer.getChildren().add(emptyLabel);
        } else {
            // Favorites section
            List<Beneficiary> favorites = beneficiaries.stream()
                    .filter(Beneficiary::isFavorite)
                    .toList();
            
            if (!favorites.isEmpty()) {
                Label favTitle = new Label("⭐ Favorites");
                favTitle.getStyleClass().add("section-subtitle");
                beneficiariesContainer.getChildren().add(favTitle);
                
                for (Beneficiary b : favorites) {
                    beneficiariesContainer.getChildren().add(createBeneficiaryCard(b));
                }
                
                beneficiariesContainer.getChildren().add(new Separator());
            }

            // All beneficiaries
            Label allTitle = new Label("All Beneficiaries");
            allTitle.getStyleClass().add("section-subtitle");
            beneficiariesContainer.getChildren().add(allTitle);
            
            for (Beneficiary b : beneficiaries) {
                if (!b.isFavorite()) {
                    beneficiariesContainer.getChildren().add(createBeneficiaryCard(b));
                }
            }
        }
    }

    private HBox createBeneficiaryCard(Beneficiary beneficiary) {
        HBox card = new HBox(15);
        card.getStyleClass().add("beneficiary-card");
        card.setPadding(new Insets(15));
        card.setAlignment(Pos.CENTER_LEFT);

        // Avatar
        StackPane avatar = new StackPane();
        avatar.getStyleClass().add("beneficiary-avatar");
        avatar.setPrefSize(50, 50);
        Label initials = new Label(getInitials(beneficiary.getName()));
        initials.getStyleClass().add("avatar-initials");
        avatar.getChildren().add(initials);

        // Details
        VBox details = new VBox(5);
        HBox.setHgrow(details, Priority.ALWAYS);

        HBox nameRow = new HBox(10);
        nameRow.setAlignment(Pos.CENTER_LEFT);
        Label nameLabel = new Label(beneficiary.getDisplayName());
        nameLabel.getStyleClass().add("beneficiary-name");
        if (beneficiary.isFavorite()) {
            Label starLabel = new Label("⭐");
            nameRow.getChildren().addAll(nameLabel, starLabel);
        } else {
            nameRow.getChildren().add(nameLabel);
        }

        Label accountLabel = new Label(beneficiary.getMaskedAccountNumber() + " • " + beneficiary.getBankName());
        accountLabel.getStyleClass().add("beneficiary-account");

        if (beneficiary.getNickname() != null && !beneficiary.getNickname().isEmpty() 
                && !beneficiary.getNickname().equals(beneficiary.getName())) {
            Label nicknameLabel = new Label("(" + beneficiary.getName() + ")");
            nicknameLabel.getStyleClass().add("beneficiary-nickname");
            details.getChildren().addAll(nameRow, nicknameLabel, accountLabel);
        } else {
            details.getChildren().addAll(nameRow, accountLabel);
        }

        // Actions
        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_RIGHT);

        Button transferBtn = new Button("Transfer");
        transferBtn.getStyleClass().add("action-btn");
        transferBtn.setOnAction(e -> ViewManager.getInstance().showTransfer());

        Button favoriteBtn = new Button(beneficiary.isFavorite() ? "★" : "☆");
        favoriteBtn.getStyleClass().add("icon-btn");
        favoriteBtn.setOnAction(e -> {
            beneficiaryService.toggleFavorite(beneficiary.getId());
            loadBeneficiaries();
        });

        Button editBtn = new Button("✎");
        editBtn.getStyleClass().add("icon-btn");
        editBtn.setOnAction(e -> showEditBeneficiaryDialog(beneficiary));

        Button deleteBtn = new Button("🗑");
        deleteBtn.getStyleClass().add("icon-btn-danger");
        deleteBtn.setOnAction(e -> {
            if (ViewManager.getInstance().showConfirmation("Delete Beneficiary",
                    "Are you sure you want to delete " + beneficiary.getDisplayName() + "?")) {
                beneficiaryService.deleteBeneficiary(beneficiary.getId());
                loadBeneficiaries();
            }
        });

        actions.getChildren().addAll(transferBtn, favoriteBtn, editBtn, deleteBtn);

        card.getChildren().addAll(avatar, details, actions);
        return card;
    }

    private String getInitials(String name) {
        if (name == null || name.isEmpty()) return "?";
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) {
            return (parts[0].charAt(0) + "" + parts[parts.length - 1].charAt(0)).toUpperCase();
        }
        return name.substring(0, Math.min(2, name.length())).toUpperCase();
    }

    private void showAddBeneficiaryDialog() {
        Dialog<Beneficiary> dialog = new Dialog<>();
        dialog.setTitle("Add Beneficiary");
        dialog.setHeaderText("Enter beneficiary details");

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setPrefWidth(400);

        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");

        TextField nicknameField = new TextField();
        nicknameField.setPromptText("Nickname (optional)");

        TextField accountField = new TextField();
        accountField.setPromptText("Account Number");

        TextField bankField = new TextField();
        bankField.setPromptText("Bank Name");

        TextField ifscField = new TextField();
        ifscField.setPromptText("IFSC/Routing Code (optional)");

        content.getChildren().addAll(
                new Label("Name:"), nameField,
                new Label("Nickname:"), nicknameField,
                new Label("Account Number:"), accountField,
                new Label("Bank Name:"), bankField,
                new Label("IFSC/Routing Code:"), ifscField
        );

        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                String userId = AuthService.getInstance().getCurrentUser().getId();
                BeneficiaryService.BeneficiaryResult result = beneficiaryService.addBeneficiary(
                        userId,
                        nameField.getText().trim(),
                        accountField.getText().trim(),
                        bankField.getText().trim(),
                        ifscField.getText().trim(),
                        nicknameField.getText().trim()
                );

                if (result.isSuccess()) {
                    ViewManager.getInstance().showSuccess(result.getMessage());
                    return result.getBeneficiary();
                } else {
                    ViewManager.getInstance().showError(result.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait();
        loadBeneficiaries();
    }

    private void showEditBeneficiaryDialog(Beneficiary beneficiary) {
        Dialog<Beneficiary> dialog = new Dialog<>();
        dialog.setTitle("Edit Beneficiary");
        dialog.setHeaderText("Update beneficiary details");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setPrefWidth(400);

        TextField nameField = new TextField(beneficiary.getName());
        TextField nicknameField = new TextField(beneficiary.getNickname());
        TextField accountField = new TextField(beneficiary.getAccountNumber());
        TextField bankField = new TextField(beneficiary.getBankName());
        TextField ifscField = new TextField(beneficiary.getIfscCode());
        TextField limitField = new TextField(beneficiary.getTransferLimit().toString());

        content.getChildren().addAll(
                new Label("Name:"), nameField,
                new Label("Nickname:"), nicknameField,
                new Label("Account Number:"), accountField,
                new Label("Bank Name:"), bankField,
                new Label("IFSC/Routing Code:"), ifscField,
                new Label("Transfer Limit ($):"), limitField
        );

        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                beneficiary.setName(nameField.getText().trim());
                beneficiary.setNickname(nicknameField.getText().trim());
                beneficiary.setAccountNumber(accountField.getText().trim());
                beneficiary.setBankName(bankField.getText().trim());
                beneficiary.setIfscCode(ifscField.getText().trim());
                
                try {
                    beneficiary.setTransferLimit(new java.math.BigDecimal(limitField.getText().trim()));
                } catch (NumberFormatException ignored) {}

                if (beneficiaryService.updateBeneficiary(beneficiary)) {
                    ViewManager.getInstance().showSuccess("Beneficiary updated successfully");
                    return beneficiary;
                } else {
                    ViewManager.getInstance().showError("Failed to update beneficiary");
                }
            }
            return null;
        });

        dialog.showAndWait();
        loadBeneficiaries();
    }

    public void refresh() {
        loadBeneficiaries();
    }

    public VBox getView() {
        return view;
    }
}
