package com.bankingsystem.dao;

import com.bankingsystem.config.DatabaseConfig;
import com.bankingsystem.model.account.Account;
import com.bankingsystem.model.account.Account.AccountType;
import com.bankingsystem.model.account.Account.AccountStatus;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class AccountDAO {

    private MongoCollection<Document> getCollection() {
        return DatabaseConfig.getCollection(DatabaseConfig.ACCOUNTS);
    }

    public Optional<Account> findById(String id) {
        Document doc = getCollection().find(Filters.eq("_id", new ObjectId(id))).first();
        return doc != null ? Optional.of(documentToAccount(doc)) : Optional.empty();
    }

    public Optional<Account> findByAccountNumber(String accountNumber) {
        Document doc = getCollection().find(Filters.eq("accountNumber", accountNumber)).first();
        return doc != null ? Optional.of(documentToAccount(doc)) : Optional.empty();
    }

    public List<Account> findByUserId(String userId) {
        List<Account> accounts = new ArrayList<>();
        Bson filter = Filters.and(
            Filters.eq("userId", userId),
            Filters.ne("status", "CLOSED")
        );
        for (Document doc : getCollection().find(filter)) {
            accounts.add(documentToAccount(doc));
        }
        return accounts;
    }

    public List<Account> findAll() {
        List<Account> accounts = new ArrayList<>();
        for (Document doc : getCollection().find()) {
            accounts.add(documentToAccount(doc));
        }
        return accounts;
    }

    public Account save(Account account) {
        Document doc = accountToDocument(account);
        getCollection().insertOne(doc);
        account.setId(doc.getObjectId("_id").toString());
        return account;
    }

    public void updateBalance(String accountId, BigDecimal newBalance) {
        Bson filter = Filters.eq("_id", new ObjectId(accountId));
        Bson update = Updates.combine(
            Updates.set("balance", newBalance.doubleValue()),
            Updates.set("updatedAt", new Date())
        );
        getCollection().updateOne(filter, update);
    }

    public void updateStatus(String accountId, AccountStatus status) {
        Bson filter = Filters.eq("_id", new ObjectId(accountId));
        Bson update = Updates.combine(
            Updates.set("status", status.name()),
            Updates.set("updatedAt", new Date())
        );
        getCollection().updateOne(filter, update);
    }

    public void update(Account account) {
        Bson filter = Filters.eq("_id", new ObjectId(account.getId()));
        Document updateDoc = accountToDocument(account);
        updateDoc.remove("_id");
        updateDoc.put("updatedAt", new Date());
        getCollection().replaceOne(filter, updateDoc);
    }

    public BigDecimal getTotalBalance(String userId) {
        double total = 0;
        Bson filter = Filters.and(
            Filters.eq("userId", userId),
            Filters.eq("status", "ACTIVE")
        );
        for (Document doc : getCollection().find(filter)) {
            total += doc.getDouble("balance");
        }
        return BigDecimal.valueOf(total);
    }

    public int getTotalAccounts() {
        return (int) getCollection().countDocuments(Filters.eq("status", "ACTIVE"));
    }

    public BigDecimal getTotalDeposits() {
        double total = 0;
        for (Document doc : getCollection().find(Filters.eq("status", "ACTIVE"))) {
            total += doc.getDouble("balance");
        }
        return BigDecimal.valueOf(total);
    }

    public String generateAccountNumber() {
        String prefix = String.valueOf(java.time.Year.now().getValue()).substring(2);
        return prefix + String.format("%08d", System.currentTimeMillis() % 100000000);
    }

    private Document accountToDocument(Account account) {
        Document doc = new Document();
        if (account.getId() != null && !account.getId().isEmpty()) {
            doc.put("_id", new ObjectId(account.getId()));
        }
        doc.put("accountNumber", account.getAccountNumber());
        doc.put("userId", account.getUserId());
        doc.put("accountType", account.getAccountType().name());
        doc.put("balance", account.getBalance().doubleValue());
        doc.put("currency", account.getCurrency());
        doc.put("interestRate", account.getInterestRate().doubleValue());
        doc.put("status", account.getStatus().name());
        doc.put("dailyLimit", account.getDailyLimit().doubleValue());
        doc.put("createdAt", new Date());
        doc.put("updatedAt", new Date());
        return doc;
    }

    private Account documentToAccount(Document doc) {
        Account account = new Account();
        account.setId(doc.getObjectId("_id").toString());
        account.setAccountNumber(doc.getString("accountNumber"));
        account.setUserId(doc.getString("userId"));
        account.setAccountType(AccountType.valueOf(doc.getString("accountType")));
        account.setBalance(BigDecimal.valueOf(doc.getDouble("balance")));
        account.setCurrency(doc.getString("currency"));
        account.setInterestRate(BigDecimal.valueOf(doc.getDouble("interestRate")));
        account.setStatus(AccountStatus.valueOf(doc.getString("status")));
        account.setDailyLimit(BigDecimal.valueOf(doc.getDouble("dailyLimit")));
        
        Date createdAt = doc.getDate("createdAt");
        if (createdAt != null) {
            account.setCreatedAt(createdAt.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }
        
        Date updatedAt = doc.getDate("updatedAt");
        if (updatedAt != null) {
            account.setUpdatedAt(updatedAt.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }
        
        return account;
    }
}
