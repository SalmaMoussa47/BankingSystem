package com.bankingsystem.dao;

import com.bankingsystem.config.DatabaseConfig;
import com.bankingsystem.model.user.User;
import com.bankingsystem.model.user.User.UserRole;
import com.bankingsystem.model.user.User.UserStatus;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class UserDAO {
    
    private MongoCollection<Document> getCollection() {
        return DatabaseConfig.getCollection(DatabaseConfig.USERS);
    }

    public Optional<User> findByUsername(String username) {
        Document doc = getCollection().find(Filters.eq("username", username)).first();
        return doc != null ? Optional.of(documentToUser(doc)) : Optional.empty();
    }

    public Optional<User> findById(String id) {
        Document doc = getCollection().find(Filters.eq("_id", new ObjectId(id))).first();
        return doc != null ? Optional.of(documentToUser(doc)) : Optional.empty();
    }

    public Optional<User> findByEmail(String email) {
        Document doc = getCollection().find(Filters.eq("email", email)).first();
        return doc != null ? Optional.of(documentToUser(doc)) : Optional.empty();
    }

    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        for (Document doc : getCollection().find()) {
            users.add(documentToUser(doc));
        }
        return users;
    }

    public List<User> findByRole(UserRole role) {
        List<User> users = new ArrayList<>();
        for (Document doc : getCollection().find(Filters.eq("role", role.name()))) {
            users.add(documentToUser(doc));
        }
        return users;
    }

    public User save(User user) {
        Document doc = userToDocument(user);
        getCollection().insertOne(doc);
        user.setId(doc.getObjectId("_id").toString());
        return user;
    }

    public void update(User user) {
        Bson filter = Filters.eq("_id", new ObjectId(user.getId()));
        Document updateDoc = userToDocument(user);
        updateDoc.remove("_id");
        updateDoc.put("updatedAt", new Date());
        getCollection().replaceOne(filter, updateDoc);
    }

    public void updatePassword(String userId, String newPassword) {
        Bson filter = Filters.eq("_id", new ObjectId(userId));
        Bson update = Updates.combine(
            Updates.set("password", newPassword),
            Updates.set("updatedAt", new Date())
        );
        getCollection().updateOne(filter, update);
    }

    public void incrementFailedAttempts(String userId) {
        Bson filter = Filters.eq("_id", new ObjectId(userId));
        Bson update = Updates.inc("failedLoginAttempts", 1);
        getCollection().updateOne(filter, update);
    }

    public void resetFailedAttempts(String userId) {
        Bson filter = Filters.eq("_id", new ObjectId(userId));
        Bson update = Updates.combine(
            Updates.set("failedLoginAttempts", 0),
            Updates.unset("lockedUntil")
        );
        getCollection().updateOne(filter, update);
    }

    public void lockUser(String userId, LocalDateTime until) {
        Bson filter = Filters.eq("_id", new ObjectId(userId));
        Bson update = Updates.set("lockedUntil", Date.from(until.atZone(ZoneId.systemDefault()).toInstant()));
        getCollection().updateOne(filter, update);
    }

    public int getTotalCustomers() {
        return (int) getCollection().countDocuments(Filters.eq("role", "CUSTOMER"));
    }

    private Document userToDocument(User user) {
        Document doc = new Document();
        if (user.getId() != null && !user.getId().isEmpty()) {
            doc.put("_id", new ObjectId(user.getId()));
        }
        doc.put("username", user.getUsername());
        doc.put("password", user.getPassword());
        doc.put("email", user.getEmail());
        doc.put("phone", user.getPhone());
        doc.put("fullName", user.getFullName());
        doc.put("address", user.getAddress());
        if (user.getDateOfBirth() != null) {
            doc.put("dateOfBirth", Date.from(user.getDateOfBirth().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        }
        doc.put("idNumber", user.getIdNumber());
        doc.put("role", user.getRole().name());
        doc.put("status", user.getStatus().name());
        doc.put("securityQuestion", user.getSecurityQuestion());
        doc.put("securityAnswer", user.getSecurityAnswer());
        doc.put("failedLoginAttempts", user.getFailedLoginAttempts());
        if (user.getLockedUntil() != null) {
            doc.put("lockedUntil", Date.from(user.getLockedUntil().atZone(ZoneId.systemDefault()).toInstant()));
        }
        doc.put("createdAt", new Date());
        doc.put("updatedAt", new Date());
        return doc;
    }

    private User documentToUser(Document doc) {
        User user = new User();
        user.setId(doc.getObjectId("_id").toString());
        user.setUsername(doc.getString("username"));
        user.setPassword(doc.getString("password"));
        user.setEmail(doc.getString("email"));
        user.setPhone(doc.getString("phone"));
        user.setFullName(doc.getString("fullName"));
        user.setAddress(doc.getString("address"));
        
        Date dob = doc.getDate("dateOfBirth");
        if (dob != null) {
            user.setDateOfBirth(dob.toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
        }
        
        user.setIdNumber(doc.getString("idNumber"));
        
        String role = doc.getString("role");
        if (role != null) {
            user.setRole(UserRole.valueOf(role));
        }
        
        String status = doc.getString("status");
        if (status != null) {
            user.setStatus(UserStatus.valueOf(status));
        }
        
        user.setSecurityQuestion(doc.getString("securityQuestion"));
        user.setSecurityAnswer(doc.getString("securityAnswer"));
        user.setFailedLoginAttempts(doc.getInteger("failedLoginAttempts", 0));
        
        Date lockedUntil = doc.getDate("lockedUntil");
        if (lockedUntil != null) {
            user.setLockedUntil(lockedUntil.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }
        
        Date createdAt = doc.getDate("createdAt");
        if (createdAt != null) {
            user.setCreatedAt(createdAt.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }
        
        Date updatedAt = doc.getDate("updatedAt");
        if (updatedAt != null) {
            user.setUpdatedAt(updatedAt.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }
        
        return user;
    }
}
