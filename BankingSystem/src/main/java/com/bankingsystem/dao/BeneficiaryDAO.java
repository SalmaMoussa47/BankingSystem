package com.bankingsystem.dao;

import com.bankingsystem.config.DatabaseConfig;
import com.bankingsystem.model.common.Beneficiary;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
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

public class BeneficiaryDAO {

    private MongoCollection<Document> getCollection() {
        return DatabaseConfig.getCollection(DatabaseConfig.BENEFICIARIES);
    }

    public Optional<Beneficiary> findById(String id) {
        try {
            Document doc = getCollection().find(Filters.eq("_id", new ObjectId(id))).first();
            if (doc != null) {
                return Optional.of(documentToBeneficiary(doc));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    public List<Beneficiary> findByUserId(String userId) {
        List<Beneficiary> beneficiaries = new ArrayList<>();
        Bson filter = Filters.and(
            Filters.eq("userId", userId),
            Filters.eq("status", "ACTIVE")
        );
        for (Document doc : getCollection().find(filter).sort(Sorts.descending("isFavorite"))) {
            beneficiaries.add(documentToBeneficiary(doc));
        }
        return beneficiaries;
    }

    public List<Beneficiary> findFavoritesByUserId(String userId) {
        List<Beneficiary> beneficiaries = new ArrayList<>();
        Bson filter = Filters.and(
            Filters.eq("userId", userId),
            Filters.eq("isFavorite", true),
            Filters.eq("status", "ACTIVE")
        );
        for (Document doc : getCollection().find(filter).sort(Sorts.ascending("name"))) {
            beneficiaries.add(documentToBeneficiary(doc));
        }
        return beneficiaries;
    }

    public Beneficiary save(Beneficiary beneficiary) {
        Document doc = beneficiaryToDocument(beneficiary);
        getCollection().insertOne(doc);
        beneficiary.setId(doc.getObjectId("_id").toString());
        return beneficiary;
    }

    public void update(Beneficiary beneficiary) {
        getCollection().updateOne(
            Filters.eq("_id", new ObjectId(beneficiary.getId())),
            Updates.combine(
                Updates.set("name", beneficiary.getName()),
                Updates.set("nickname", beneficiary.getNickname()),
                Updates.set("accountNumber", beneficiary.getAccountNumber()),
                Updates.set("bankName", beneficiary.getBankName()),
                Updates.set("ifscCode", beneficiary.getIfscCode()),
                Updates.set("isFavorite", beneficiary.isFavorite()),
                Updates.set("transferLimit", beneficiary.getTransferLimit().doubleValue()),
                Updates.set("status", beneficiary.getStatus())
            )
        );
    }

    public void delete(String id) {
        getCollection().updateOne(
            Filters.eq("_id", new ObjectId(id)),
            Updates.set("status", "DELETED")
        );
    }

    public void toggleFavorite(String id, boolean isFavorite) {
        getCollection().updateOne(
            Filters.eq("_id", new ObjectId(id)),
            Updates.set("isFavorite", isFavorite)
        );
    }

    private Document beneficiaryToDocument(Beneficiary beneficiary) {
        Document doc = new Document();
        doc.append("userId", beneficiary.getUserId());
        doc.append("name", beneficiary.getName());
        doc.append("nickname", beneficiary.getNickname());
        doc.append("accountNumber", beneficiary.getAccountNumber());
        doc.append("bankName", beneficiary.getBankName());
        doc.append("ifscCode", beneficiary.getIfscCode());
        doc.append("isFavorite", beneficiary.isFavorite());
        doc.append("transferLimit", beneficiary.getTransferLimit().doubleValue());
        doc.append("status", beneficiary.getStatus());
        doc.append("createdAt", new Date());
        return doc;
    }

    private Beneficiary documentToBeneficiary(Document doc) {
        Beneficiary beneficiary = new Beneficiary();
        beneficiary.setId(doc.getObjectId("_id").toString());
        beneficiary.setUserId(doc.getString("userId"));
        beneficiary.setName(doc.getString("name"));
        beneficiary.setNickname(doc.getString("nickname"));
        beneficiary.setAccountNumber(doc.getString("accountNumber"));
        beneficiary.setBankName(doc.getString("bankName"));
        beneficiary.setIfscCode(doc.getString("ifscCode"));
        beneficiary.setFavorite(doc.getBoolean("isFavorite", false));
        
        Double transferLimit = doc.getDouble("transferLimit");
        if (transferLimit != null) {
            beneficiary.setTransferLimit(BigDecimal.valueOf(transferLimit));
        }
        
        beneficiary.setStatus(doc.getString("status"));
        
        Date createdAt = doc.getDate("createdAt");
        if (createdAt != null) {
            beneficiary.setCreatedAt(createdAt.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }
        
        return beneficiary;
    }
}
