package com.bankingsystem.service;

import com.bankingsystem.dao.CardDAO;
import com.bankingsystem.model.card.Card;
import com.bankingsystem.model.card.Card.CardType;
import com.bankingsystem.model.card.Card.CardStatus;
import org.mindrot.jbcrypt.BCrypt;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class CardService {
    private static CardService instance;
    private final CardDAO cardDAO;
    private final NotificationService notificationService;

    private CardService() {
        this.cardDAO = new CardDAO();
        this.notificationService = NotificationService.getInstance();
    }

    public static CardService getInstance() {
        if (instance == null) {
            instance = new CardService();
        }
        return instance;
    }

    public List<Card> getCardsByUserId(String userId) {
        return cardDAO.findByUserId(userId);
    }

    public List<Card> getCardsByAccountId(String accountId) {
        return cardDAO.findByAccountId(accountId);
    }

    public Optional<Card> getCardById(String cardId) {
        return cardDAO.findById(cardId);
    }

    public CardResult createCard(String userId, String accountId, CardType cardType, String pin) {
        if (pin == null || pin.length() != 4 || !pin.matches("\\d{4}")) {
            return new CardResult(false, "PIN must be exactly 4 digits");
        }

        List<Card> existingCards = cardDAO.findByAccountId(accountId);
        boolean hasType = existingCards.stream()
                .anyMatch(c -> c.getCardType() == cardType && c.getStatus() == CardStatus.ACTIVE);
        
        if (hasType) {
            return new CardResult(false, "You already have an active " + cardType.getDisplayName() + " for this account");
        }

        Card card = new Card();
        card.setCardNumber(cardDAO.generateCardNumber());
        card.setUserId(userId);
        card.setAccountId(accountId);
        card.setCardType(cardType);
        card.setCvv(cardDAO.generateCVV());
        card.setPin(BCrypt.hashpw(pin, BCrypt.gensalt()));
        card.setExpiryDate(LocalDate.now().plusYears(5));
        card.setDailyLimit(new BigDecimal("5000.00"));
        card.setStatus(CardStatus.ACTIVE);

        card = cardDAO.save(card);

        notificationService.sendCardNotification(userId, "New Card Issued",
                String.format("Your new %s ending in %s has been issued.",
                        cardType.getDisplayName(), card.getCardNumber().substring(12)));

        return new CardResult(true, "Card created successfully", card);
    }

    public boolean blockCard(String cardId) {
        Optional<Card> cardOpt = cardDAO.findById(cardId);
        if (cardOpt.isEmpty()) return false;

        Card card = cardOpt.get();
        cardDAO.updateStatus(cardId, CardStatus.BLOCKED);

        notificationService.sendCardNotification(card.getUserId(), "Card Blocked",
                String.format("Your card ending in %s has been blocked.", card.getCardNumber().substring(12)));

        return true;
    }

    public boolean unblockCard(String cardId) {
        Optional<Card> cardOpt = cardDAO.findById(cardId);
        if (cardOpt.isEmpty()) return false;

        Card card = cardOpt.get();
        if (card.isExpired()) return false;

        cardDAO.updateStatus(cardId, CardStatus.ACTIVE);

        notificationService.sendCardNotification(card.getUserId(), "Card Unblocked",
                String.format("Your card ending in %s has been unblocked.", card.getCardNumber().substring(12)));

        return true;
    }

    public boolean changePin(String cardId, String currentPin, String newPin) {
        Optional<Card> cardOpt = cardDAO.findById(cardId);
        if (cardOpt.isEmpty()) return false;

        Card card = cardOpt.get();
        if (!BCrypt.checkpw(currentPin, card.getPin())) return false;
        if (newPin == null || newPin.length() != 4 || !newPin.matches("\\d{4}")) return false;

        cardDAO.updatePin(cardId, BCrypt.hashpw(newPin, BCrypt.gensalt()));

        notificationService.sendSecurityNotification(card.getUserId(), "PIN Changed",
                String.format("PIN for your card ending in %s has been changed.", card.getCardNumber().substring(12)));

        return true;
    }

    public boolean updateDailyLimit(String cardId, BigDecimal newLimit) {
        Optional<Card> cardOpt = cardDAO.findById(cardId);
        if (cardOpt.isEmpty()) return false;

        if (newLimit.compareTo(BigDecimal.ZERO) <= 0 || newLimit.compareTo(new BigDecimal("50000")) > 0) {
            return false;
        }

        Card card = cardOpt.get();
        card.setDailyLimit(newLimit);
        cardDAO.update(card);
        return true;
    }

    public boolean toggleInternational(String cardId, boolean enabled) {
        Optional<Card> cardOpt = cardDAO.findById(cardId);
        if (cardOpt.isEmpty()) return false;

        Card card = cardOpt.get();
        card.setInternationalEnabled(enabled);
        cardDAO.update(card);

        String status = enabled ? "enabled" : "disabled";
        notificationService.sendCardNotification(card.getUserId(),
                "International Usage " + (enabled ? "Enabled" : "Disabled"),
                String.format("International usage has been %s for your card ending in %s.",
                        status, card.getCardNumber().substring(12)));

        return true;
    }

    public boolean verifyPin(String cardId, String pin) {
        Optional<Card> cardOpt = cardDAO.findById(cardId);
        if (cardOpt.isEmpty()) return false;
        return BCrypt.checkpw(pin, cardOpt.get().getPin());
    }

    public static class CardResult {
        private final boolean success;
        private final String message;
        private final Card card;

        public CardResult(boolean success, String message) {
            this(success, message, null);
        }

        public CardResult(boolean success, String message, Card card) {
            this.success = success;
            this.message = message;
            this.card = card;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public Card getCard() { return card; }
    }
}
