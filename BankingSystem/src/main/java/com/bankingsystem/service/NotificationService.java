package com.bankingsystem.service;

import com.bankingsystem.dao.NotificationDAO;
import com.bankingsystem.model.common.Notification;
import com.bankingsystem.model.common.Notification.NotificationType;

import java.util.List;

public class NotificationService {
    private static NotificationService instance;
    private final NotificationDAO notificationDAO;

    private NotificationService() {
        this.notificationDAO = new NotificationDAO();
    }

    public static NotificationService getInstance() {
        if (instance == null) {
            instance = new NotificationService();
        }
        return instance;
    }

    public List<Notification> getNotifications(String userId) {
        return notificationDAO.findByUserId(userId);
    }

    public List<Notification> getUnreadNotifications(String userId) {
        return notificationDAO.findUnreadByUserId(userId);
    }

    public int getUnreadCount(String userId) {
        return notificationDAO.getUnreadCount(userId);
    }

    public void markAsRead(String notificationId) {
        notificationDAO.markAsRead(notificationId);
    }

    public void markAllAsRead(String userId) {
        notificationDAO.markAllAsRead(userId);
    }

    public void deleteNotification(String notificationId) {
        notificationDAO.delete(notificationId);
    }

    public void sendNotification(String userId, String title, String message, NotificationType type) {
        Notification notification = new Notification(userId, title, message, type);
        notificationDAO.save(notification);
    }

    public void sendTransactionNotification(String userId, String title, String message) {
        sendNotification(userId, title, message, NotificationType.TRANSACTION);
    }

    public void sendSecurityNotification(String userId, String title, String message) {
        sendNotification(userId, title, message, NotificationType.SECURITY);
    }

    public void sendLoanNotification(String userId, String title, String message) {
        sendNotification(userId, title, message, NotificationType.LOAN);
    }

    public void sendCardNotification(String userId, String title, String message) {
        sendNotification(userId, title, message, NotificationType.CARD);
    }

    public void sendAlertNotification(String userId, String title, String message) {
        sendNotification(userId, title, message, NotificationType.ALERT);
    }

    public void sendReminderNotification(String userId, String title, String message) {
        sendNotification(userId, title, message, NotificationType.REMINDER);
    }

    public void sendPromotionNotification(String userId, String title, String message) {
        sendNotification(userId, title, message, NotificationType.PROMOTION);
    }

    public void sendSystemNotification(String userId, String title, String message) {
        sendNotification(userId, title, message, NotificationType.SYSTEM);
    }
}
