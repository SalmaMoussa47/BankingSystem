package com.bankingsystem.dao;

import com.bankingsystem.config.DatabaseConfig;
import com.bankingsystem.model.transaction.Transaction;
import com.bankingsystem.model.transaction.Transaction.TransactionType;
import com.bankingsystem.model.transaction.Transaction.TransactionStatus;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

public class TransactionDAO {

    private MongoCollection<Document> getCollection() {
        return DatabaseConfig.getCollection(DatabaseConfig.TRANSACTIONS);
    }

    public Optional<Transaction> findById(String id) {
        Document doc = getCollection().find(Filters.eq("_id", new ObjectId(id))).first();
        return doc != null ? Optional.of(documentToTransaction(doc)) : Optional.empty();
    }

    public Optional<Transaction> findByTransactionId(String transactionId) {
        Document doc = getCollection().find(Filters.eq("transactionId", transactionId)).first();
        return doc != null ? Optional.of(documentToTransaction(doc)) : Optional.empty();
    }

    public List<Transaction> findByAccountId(String accountId) {
        List<Transaction> transactions = new ArrayList<>();
        Bson filter = Filters.or(
            Filters.eq("fromAccountId", accountId),
            Filters.eq("toAccountId", accountId)
        );
        for (Document doc : getCollection().find(filter).sort(Sorts.descending("createdAt"))) {
            transactions.add(documentToTransaction(doc));
        }
        return transactions;
    }

    public List<Transaction> findRecentByUserId(String userId, int limit) {
        List<Transaction> transactions = new ArrayList<>();
        // Get user's accounts first, then find transactions
        AccountDAO accountDAO = new AccountDAO();
        List<com.bankingsystem.model.account.Account> accounts = accountDAO.findByUserId(userId);
        
        Set<String> accountIds = new HashSet<>();
        for (var account : accounts) {
            accountIds.add(account.getId());
        }
        
        if (accountIds.isEmpty()) {
            return transactions;
        }
        
        Bson filter = Filters.or(
            Filters.in("fromAccountId", accountIds),
            Filters.in("toAccountId", accountIds)
        );
        
        for (Document doc : getCollection().find(filter).sort(Sorts.descending("createdAt")).limit(limit)) {
            transactions.add(documentToTransaction(doc));
        }
        return transactions;
    }

    public Transaction save(Transaction transaction) {
        Document doc = transactionToDocument(transaction);
        getCollection().insertOne(doc);
        transaction.setId(doc.getObjectId("_id").toString());
        return transaction;
    }

    public int getTodayTransactionCount() {
        LocalDate today = LocalDate.now();
        Date startOfDay = Date.from(today.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date endOfDay = Date.from(today.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
        
        Bson filter = Filters.and(
            Filters.gte("createdAt", startOfDay),
            Filters.lt("createdAt", endOfDay)
        );
        return (int) getCollection().countDocuments(filter);
    }

    public BigDecimal getTodayTransactionVolume() {
        LocalDate today = LocalDate.now();
        Date startOfDay = Date.from(today.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date endOfDay = Date.from(today.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
        
        Bson filter = Filters.and(
            Filters.gte("createdAt", startOfDay),
            Filters.lt("createdAt", endOfDay)
        );
        
        double total = 0;
        for (Document doc : getCollection().find(filter)) {
            total += doc.getDouble("amount");
        }
        return BigDecimal.valueOf(total);
    }

    public String generateTransactionId() {
        return "TXN" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }

    private Document transactionToDocument(Transaction transaction) {
        Document doc = new Document();
        if (transaction.getId() != null && !transaction.getId().isEmpty()) {
            doc.put("_id", new ObjectId(transaction.getId()));
        }
        doc.put("transactionId", transaction.getTransactionId());
        doc.put("fromAccountId", transaction.getFromAccountId());
        doc.put("toAccountId", transaction.getToAccountId());
        doc.put("transactionType", transaction.getTransactionType().name());
        doc.put("amount", transaction.getAmount().doubleValue());
        doc.put("currency", transaction.getCurrency());
        doc.put("description", transaction.getDescription());
        doc.put("status", transaction.getStatus().name());
        doc.put("referenceNumber", transaction.getReferenceNumber());
        doc.put("createdAt", new Date());
        return doc;
    }

    private Transaction documentToTransaction(Document doc) {
        Transaction transaction = new Transaction();
        transaction.setId(doc.getObjectId("_id").toString());
        transaction.setTransactionId(doc.getString("transactionId"));
        transaction.setFromAccountId(doc.getString("fromAccountId"));
        transaction.setToAccountId(doc.getString("toAccountId"));
        transaction.setTransactionType(TransactionType.valueOf(doc.getString("transactionType")));
        transaction.setAmount(BigDecimal.valueOf(doc.getDouble("amount")));
        transaction.setCurrency(doc.getString("currency"));
        transaction.setDescription(doc.getString("description"));
        transaction.setStatus(TransactionStatus.valueOf(doc.getString("status")));
        transaction.setReferenceNumber(doc.getString("referenceNumber"));
        
        Date createdAt = doc.getDate("createdAt");
        if (createdAt != null) {
            transaction.setCreatedAt(createdAt.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }
        
        return transaction;
    }
}
