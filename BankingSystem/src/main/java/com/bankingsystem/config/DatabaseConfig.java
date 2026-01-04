package com.bankingsystem.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoCollection;
import org.bson.Document;

public class DatabaseConfig {
    private static final String CONNECTION_STRING = "mongodb://localhost:27017";
    private static final String DATABASE_NAME = "bankingsys";
    
    private static MongoClient mongoClient;
    private static MongoDatabase database;

    public static void initialize() {
        try {
            mongoClient = MongoClients.create(CONNECTION_STRING);
            database = mongoClient.getDatabase(DATABASE_NAME);
            
            // Create collections if they don't exist (MongoDB creates them automatically on first insert)
            // But we can create indexes here
            createIndexes();
            
            System.out.println("Connected to MongoDB: " + DATABASE_NAME);
        } catch (Exception e) {
            System.err.println("Failed to connect to MongoDB: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static MongoDatabase getDatabase() {
        if (database == null) {
            initialize();
        }
        return database;
    }

    public static MongoCollection<Document> getCollection(String collectionName) {
        return getDatabase().getCollection(collectionName);
    }

    private static void createIndexes() {
        // Users collection indexes
        getCollection("users").createIndex(new Document("username", 1));
        getCollection("users").createIndex(new Document("email", 1));
        
        // Accounts collection indexes
        getCollection("accounts").createIndex(new Document("accountNumber", 1));
        getCollection("accounts").createIndex(new Document("userId", 1));
        
        // Transactions collection indexes
        getCollection("transactions").createIndex(new Document("transactionId", 1));
        getCollection("transactions").createIndex(new Document("fromAccountId", 1));
        getCollection("transactions").createIndex(new Document("toAccountId", 1));
        
        // Loans collection indexes
        getCollection("loans").createIndex(new Document("loanNumber", 1));
        getCollection("loans").createIndex(new Document("userId", 1));
        
        // Cards collection indexes
        getCollection("cards").createIndex(new Document("cardNumber", 1));
        getCollection("cards").createIndex(new Document("userId", 1));
        
        // Beneficiaries collection indexes
        getCollection("beneficiaries").createIndex(new Document("userId", 1));
        
        // Notifications collection indexes
        getCollection("notifications").createIndex(new Document("userId", 1));
    }

    public static void closeConnection() {
        if (mongoClient != null) {
            mongoClient.close();
            System.out.println("MongoDB connection closed");
        }
    }
    
    // Collection names as constants
    public static final String USERS = "users";
    public static final String ACCOUNTS = "accounts";
    public static final String TRANSACTIONS = "transactions";
    public static final String LOANS = "loans";
    public static final String CARDS = "cards";
    public static final String BENEFICIARIES = "beneficiaries";
    public static final String NOTIFICATIONS = "notifications";
    public static final String FIXED_DEPOSITS = "fixed_deposits";
    public static final String SUPPORT_TICKETS = "support_tickets";
    public static final String REWARDS = "rewards";
}
