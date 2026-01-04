package com.bankingsystem.controller;

import com.bankingsystem.model.common.Notification;
import com.bankingsystem.service.AuthService;
import com.bankingsystem.service.NotificationService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

public class NotificationController {
    private VBox view;
    private final NotificationService notificationService;
    private VBox notificationsContainer;

    public NotificationController() {
        this.notificationService = NotificationService.getInstance();
        createView();
    }

    private void createView() {
        view = new VBox(25);
        view.getStyleClass().add("notifications-view");
        view.setPadding(new Insets(30));

        // Header
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        Label headerLabel = new Label("Notifications");
        headerLabel.getStyleClass().add("page-header");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button markAllReadBtn = new Button("Mark All as Read");
        markAllReadBtn.getStyleClass().add("secondary-button");
        markAllReadBtn.setOnAction(e -> {
            String userId = AuthService.getInstance().getCurrentUser().getId();
            notificationService.markAllAsRead(userId);
            loadNotifications();
        });
        
        header.getChildren().addAll(headerLabel, spacer, markAllReadBtn);

        // Notifications container
        notificationsContainer = new VBox(10);
        
        ScrollPane scrollPane = new ScrollPane(notificationsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("notifications-scroll");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        view.getChildren().addAll(header, scrollPane);
        loadNotifications();
    }

    private void loadNotifications() {
        notificationsContainer.getChildren().clear();
        String userId = AuthService.getInstance().getCurrentUser().getId();
        List<Notification> notifications = notificationService.getNotifications(userId);

        if (notifications.isEmpty()) {
            Label emptyLabel = new Label("No notifications");
            emptyLabel.getStyleClass().add("empty-message");
            notificationsContainer.getChildren().add(emptyLabel);
        } else {
            // Unread section
            List<Notification> unread = notifications.stream()
                    .filter(n -> !n.isRead())
                    .toList();
            
            if (!unread.isEmpty()) {
                Label unreadTitle = new Label("Unread (" + unread.size() + ")");
                unreadTitle.getStyleClass().add("section-subtitle");
                notificationsContainer.getChildren().add(unreadTitle);
                
                for (Notification n : unread) {
                    notificationsContainer.getChildren().add(createNotificationCard(n));
                }
                
                notificationsContainer.getChildren().add(new Separator());
            }

            // Read section
            List<Notification> read = notifications.stream()
                    .filter(Notification::isRead)
                    .toList();
            
            if (!read.isEmpty()) {
                Label readTitle = new Label("Earlier");
                readTitle.getStyleClass().add("section-subtitle");
                notificationsContainer.getChildren().add(readTitle);
                
                for (Notification n : read) {
                    notificationsContainer.getChildren().add(createNotificationCard(n));
                }
            }
        }
    }

    private HBox createNotificationCard(Notification notification) {
        HBox card = new HBox(15);
        card.getStyleClass().add("notification-card");
        if (!notification.isRead()) {
            card.getStyleClass().add("unread");
        }
        card.setPadding(new Insets(15));
        card.setAlignment(Pos.CENTER_LEFT);

        // Icon
        Label iconLabel = new Label(notification.getIcon());
        iconLabel.getStyleClass().add("notification-icon");

        // Content
        VBox content = new VBox(5);
        HBox.setHgrow(content, Priority.ALWAYS);

        Label titleLabel = new Label(notification.getTitle());
        titleLabel.getStyleClass().add("notification-title");
        if (!notification.isRead()) {
            titleLabel.getStyleClass().add("unread-title");
        }

        Label messageLabel = new Label(notification.getMessage());
        messageLabel.getStyleClass().add("notification-message");
        messageLabel.setWrapText(true);

        Label dateLabel = new Label(notification.getFormattedDate());
        dateLabel.getStyleClass().add("notification-date");

        content.getChildren().addAll(titleLabel, messageLabel, dateLabel);

        // Actions
        VBox actions = new VBox(5);
        actions.setAlignment(Pos.CENTER);

        if (!notification.isRead()) {
            Button markReadBtn = new Button("✓");
            markReadBtn.getStyleClass().add("icon-btn");
            markReadBtn.setTooltip(new Tooltip("Mark as read"));
            markReadBtn.setOnAction(e -> {
                notificationService.markAsRead(notification.getId());
                loadNotifications();
            });
            actions.getChildren().add(markReadBtn);
        }

        Button deleteBtn = new Button("×");
        deleteBtn.getStyleClass().add("icon-btn-danger");
        deleteBtn.setTooltip(new Tooltip("Delete"));
        deleteBtn.setOnAction(e -> {
            notificationService.deleteNotification(notification.getId());
            loadNotifications();
        });
        actions.getChildren().add(deleteBtn);

        card.getChildren().addAll(iconLabel, content, actions);
        
        // Click to mark as read
        card.setOnMouseClicked(e -> {
            if (!notification.isRead()) {
                notificationService.markAsRead(notification.getId());
                loadNotifications();
            }
        });

        return card;
    }

    public void refresh() {
        loadNotifications();
    }

    public VBox getView() {
        return view;
    }
}
