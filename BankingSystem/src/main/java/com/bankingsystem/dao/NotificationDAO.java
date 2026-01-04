package com.bankingsystem.dao;

import com.bankingsystem.config.DatabaseConfig;
import com.bankingsystem.model.common.Notification;
import com.bankingsystem.model.common.Notification.NotificationType;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class NotificationDAO {

    private MongoCollection<Document> getCollection() {
        return DatabaseConfig.getCollection(DatabaseConfig.NOTIFICATIONS);
    }

    public List<Notification> findByUserId(String userId) {
        List<Notification> notifications = new ArrayList<>();
        for (Document doc : getCollection().find(Filters.eq("userId", userId))
                .sort(Sorts.descending("createdAt")).limit(50)) {
            notifications.add(documentToNotification(doc));
        }
        return notifications;
    }

    public List<Notification> findUnreadByUserId(String userId) {
        List<Notification> notifications = new ArrayList<>();
        Bson filter = Filters.and(
            Filters.eq("userId", userId),
            Filters.eq("isRead", false)
        );
        for (Document doc : getCollection().find(filter).sort(Sorts.descending("createdAt"))) {
            notifications.add(documentToNotification(doc));
        }
        return notifications;
    }

    public int getUnreadCount(String userId) {
        Bson filter = Filters.and(
            Filters.eq("userId", userId),
            Filters.eq("isRead", false)
        );
        return (int) getCollection().countDocuments(filter);
    }

    public Notification save(Notification notification) {
        Document doc = notificationToDocument(notification);
        getCollection().insertOne(doc);
        notification.setId(doc.getObjectId("_id").toString());
        return notification;
    }

    public void markAsRead(String notificationId) {
        Bson filter = Filters.eq("_id", new ObjectId(notificationId));
        Bson update = Updates.set("isRead", true);
        getCollection().updateOne(filter, update);
    }

    public void markAllAsRead(String userId) {
        Bson filter = Filters.eq("userId", userId);
        Bson update = Updates.set("isRead", true);
        getCollection().updateMany(filter, update);
    }

    public void delete(String notificationId) {
        getCollection().deleteOne(Filters.eq("_id", new ObjectId(notificationId)));
    }

    private Document notificationToDocument(Notification notification) {
        Document doc = new Document();
        if (notification.getId() != null && !notification.getId().isEmpty()) {
            doc.put("_id", new ObjectId(notification.getId()));
        }
        doc.put("userId", notification.getUserId());
        doc.put("title", notification.getTitle());
        doc.put("message", notification.getMessage());
        doc.put("type", notification.getType().name());
        doc.put("isRead", notification.isRead());
        doc.put("createdAt", new Date());
        return doc;
    }

    private Notification documentToNotification(Document doc) {
        Notification notification = new Notification();
        notification.setId(doc.getObjectId("_id").toString());
        notification.setUserId(doc.getString("userId"));
        notification.setTitle(doc.getString("title"));
        notification.setMessage(doc.getString("message"));
        notification.setType(NotificationType.valueOf(doc.getString("type")));
        notification.setRead(doc.getBoolean("isRead", false));
        
        Date createdAt = doc.getDate("createdAt");
        if (createdAt != null) {
            notification.setCreatedAt(createdAt.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }
        
        return notification;
    }
}
