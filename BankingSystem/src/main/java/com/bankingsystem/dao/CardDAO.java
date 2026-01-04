package com.bankingsystem.dao;

import com.bankingsystem.config.DatabaseConfig;
import com.bankingsystem.model.card.Card;
import com.bankingsystem.model.card.Card.CardType;
import com.bankingsystem.model.card.Card.CardStatus;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class CardDAO {

    private MongoCollection<Document> getCollection() {
        return DatabaseConfig.getCollection(DatabaseConfig.CARDS);
    }

    public Optional<Card> findById(String id) {
        try {
            Document doc = getCollection().find(Filters.eq("_id", new ObjectId(id))).first();
            if (doc != null) {
                return Optional.of(documentToCard(doc));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    public Optional<Card> findByCardNumber(String cardNumber) {
        Document doc = getCollection().find(Filters.eq("cardNumber", cardNumber)).first();
        if (doc != null) {
            return Optional.of(documentToCard(doc));
        }
        return Optional.empty();
    }

    public List<Card> findByUserId(String userId) {
        List<Card> cards = new ArrayList<>();
        for (Document doc : getCollection().find(Filters.eq("userId", userId))) {
            cards.add(documentToCard(doc));
        }
        return cards;
    }

    public List<Card> findByAccountId(String accountId) {
        List<Card> cards = new ArrayList<>();
        for (Document doc : getCollection().find(Filters.eq("accountId", accountId))) {
            cards.add(documentToCard(doc));
        }
        return cards;
    }

    public Card save(Card card) {
        Document doc = cardToDocument(card);
        getCollection().insertOne(doc);
        card.setId(doc.getObjectId("_id").toString());
        return card;
    }

    public void update(Card card) {
        getCollection().updateOne(
            Filters.eq("_id", new ObjectId(card.getId())),
            Updates.combine(
                Updates.set("cardName", card.getCardName()),
                Updates.set("dailyLimit", card.getDailyLimit().doubleValue()),
                Updates.set("internationalEnabled", card.isInternationalEnabled()),
                Updates.set("status", card.getStatus().name())
            )
        );
    }

    public void updateStatus(String cardId, CardStatus status) {
        getCollection().updateOne(
            Filters.eq("_id", new ObjectId(cardId)),
            Updates.set("status", status.name())
        );
    }

    public void updatePin(String cardId, String newPin) {
        getCollection().updateOne(
            Filters.eq("_id", new ObjectId(cardId)),
            Updates.set("pin", newPin)
        );
    }

    public String generateCardNumber() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder("4"); // Visa-like prefix
        for (int i = 0; i < 15; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    public String generateCVV() {
        Random random = new Random();
        return String.format("%03d", random.nextInt(1000));
    }

    private Document cardToDocument(Card card) {
        Document doc = new Document();
        doc.append("cardNumber", card.getCardNumber());
        doc.append("userId", card.getUserId());
        doc.append("accountId", card.getAccountId());
        doc.append("cardType", card.getCardType().name());
        doc.append("cardName", card.getCardName());
        doc.append("cvv", card.getCvv());
        doc.append("pin", card.getPin());
        doc.append("expiryDate", Date.from(card.getExpiryDate().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        doc.append("dailyLimit", card.getDailyLimit().doubleValue());
        doc.append("internationalEnabled", card.isInternationalEnabled());
        doc.append("status", card.getStatus().name());
        doc.append("createdAt", new Date());
        return doc;
    }

    private Card documentToCard(Document doc) {
        Card card = new Card();
        card.setId(doc.getObjectId("_id").toString());
        card.setCardNumber(doc.getString("cardNumber"));
        card.setUserId(doc.getString("userId"));
        card.setAccountId(doc.getString("accountId"));
        card.setCardType(CardType.valueOf(doc.getString("cardType")));
        card.setCardName(doc.getString("cardName"));
        card.setCvv(doc.getString("cvv"));
        card.setPin(doc.getString("pin"));
        
        Date expiryDate = doc.getDate("expiryDate");
        if (expiryDate != null) {
            card.setExpiryDate(expiryDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
        }
        
        Double dailyLimit = doc.getDouble("dailyLimit");
        if (dailyLimit != null) {
            card.setDailyLimit(BigDecimal.valueOf(dailyLimit));
        }
        
        card.setInternationalEnabled(doc.getBoolean("internationalEnabled", false));
        card.setStatus(CardStatus.valueOf(doc.getString("status")));
        
        Date createdAt = doc.getDate("createdAt");
        if (createdAt != null) {
            card.setCreatedAt(createdAt.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }
        
        // Fetch account number
        String accountId = doc.getString("accountId");
        if (accountId != null) {
            try {
                Document accountDoc = DatabaseConfig.getCollection(DatabaseConfig.ACCOUNTS)
                    .find(Filters.eq("_id", new ObjectId(accountId))).first();
                if (accountDoc != null) {
                    card.setAccountNumber(accountDoc.getString("accountNumber"));
                }
            } catch (Exception ignored) {}
        }
        
        return card;
    }
}
