package com.bankingsystem.dao;

import com.bankingsystem.config.DatabaseConfig;
import com.bankingsystem.model.loan.Loan;
import com.bankingsystem.model.loan.Loan.LoanType;
import com.bankingsystem.model.loan.Loan.LoanStatus;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class LoanDAO {

    private MongoCollection<Document> getCollection() {
        return DatabaseConfig.getCollection(DatabaseConfig.LOANS);
    }

    public Optional<Loan> findById(String id) {
        try {
            Document doc = getCollection().find(Filters.eq("_id", new ObjectId(id))).first();
            if (doc != null) {
                return Optional.of(documentToLoan(doc));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    public Optional<Loan> findByLoanNumber(String loanNumber) {
        Document doc = getCollection().find(Filters.eq("loanNumber", loanNumber)).first();
        if (doc != null) {
            return Optional.of(documentToLoan(doc));
        }
        return Optional.empty();
    }

    public List<Loan> findByUserId(String userId) {
        List<Loan> loans = new ArrayList<>();
        for (Document doc : getCollection().find(Filters.eq("userId", userId))) {
            loans.add(documentToLoan(doc));
        }
        return loans;
    }

    public List<Loan> findAll() {
        List<Loan> loans = new ArrayList<>();
        for (Document doc : getCollection().find()) {
            loans.add(documentToLoan(doc));
        }
        return loans;
    }

    public List<Loan> findByStatus(LoanStatus status) {
        List<Loan> loans = new ArrayList<>();
        for (Document doc : getCollection().find(Filters.eq("status", status.name()))) {
            loans.add(documentToLoan(doc));
        }
        return loans;
    }

    public Loan save(Loan loan) {
        Document doc = loanToDocument(loan);
        getCollection().insertOne(doc);
        loan.setId(doc.getObjectId("_id").toString());
        return loan;
    }

    public void update(Loan loan) {
        getCollection().updateOne(
            Filters.eq("_id", new ObjectId(loan.getId())),
            Updates.combine(
                Updates.set("amountPaid", loan.getAmountPaid().doubleValue()),
                Updates.set("nextEmiDate", loan.getNextEmiDate() != null ? 
                    Date.from(loan.getNextEmiDate().atStartOfDay(ZoneId.systemDefault()).toInstant()) : null),
                Updates.set("status", loan.getStatus().name()),
                Updates.set("approvedBy", loan.getApprovedBy()),
                Updates.set("approvedAt", loan.getApprovedAt() != null ?
                    Date.from(loan.getApprovedAt().atZone(ZoneId.systemDefault()).toInstant()) : null)
            )
        );
    }

    public void updateStatus(String loanId, LoanStatus status) {
        getCollection().updateOne(
            Filters.eq("_id", new ObjectId(loanId)),
            Updates.set("status", status.name())
        );
    }

    public void recordPayment(String loanId, BigDecimal amount) {
        getCollection().updateOne(
            Filters.eq("_id", new ObjectId(loanId)),
            Updates.inc("amountPaid", amount.doubleValue())
        );
    }

    public int getPendingLoanCount() {
        return (int) getCollection().countDocuments(Filters.eq("status", "PENDING"));
    }

    public BigDecimal getTotalActiveLoans() {
        BigDecimal total = BigDecimal.ZERO;
        for (Document doc : getCollection().find(Filters.eq("status", "ACTIVE"))) {
            double totalAmount = doc.getDouble("totalAmount");
            double amountPaid = doc.getDouble("amountPaid");
            total = total.add(BigDecimal.valueOf(totalAmount - amountPaid));
        }
        return total;
    }

    public String generateLoanNumber() {
        String prefix = "LN" + String.valueOf(java.time.Year.now().getValue()).substring(2);
        long count = getCollection().countDocuments(Filters.regex("loanNumber", "^" + prefix));
        return prefix + String.format("%06d", count + 1);
    }

    private Document loanToDocument(Loan loan) {
        Document doc = new Document();
        doc.append("loanNumber", loan.getLoanNumber());
        doc.append("userId", loan.getUserId());
        doc.append("loanType", loan.getLoanType().name());
        doc.append("principalAmount", loan.getPrincipalAmount().doubleValue());
        doc.append("interestRate", loan.getInterestRate().doubleValue());
        doc.append("tenureMonths", loan.getTenureMonths());
        doc.append("emiAmount", loan.getEmiAmount().doubleValue());
        doc.append("totalAmount", loan.getTotalAmount().doubleValue());
        doc.append("amountPaid", loan.getAmountPaid().doubleValue());
        doc.append("nextEmiDate", loan.getNextEmiDate() != null ?
            Date.from(loan.getNextEmiDate().atStartOfDay(ZoneId.systemDefault()).toInstant()) : null);
        doc.append("status", loan.getStatus().name());
        doc.append("approvedBy", loan.getApprovedBy());
        doc.append("approvedAt", loan.getApprovedAt() != null ?
            Date.from(loan.getApprovedAt().atZone(ZoneId.systemDefault()).toInstant()) : null);
        doc.append("createdAt", new Date());
        return doc;
    }

    private Loan documentToLoan(Document doc) {
        Loan loan = new Loan();
        loan.setId(doc.getObjectId("_id").toString());
        loan.setLoanNumber(doc.getString("loanNumber"));
        loan.setUserId(doc.getString("userId"));
        loan.setLoanType(LoanType.valueOf(doc.getString("loanType")));
        loan.setPrincipalAmount(BigDecimal.valueOf(doc.getDouble("principalAmount")));
        loan.setInterestRate(BigDecimal.valueOf(doc.getDouble("interestRate")));
        loan.setTenureMonths(doc.getInteger("tenureMonths"));
        loan.setEmiAmount(BigDecimal.valueOf(doc.getDouble("emiAmount")));
        loan.setTotalAmount(BigDecimal.valueOf(doc.getDouble("totalAmount")));
        loan.setAmountPaid(BigDecimal.valueOf(doc.getDouble("amountPaid")));
        
        Date nextEmiDate = doc.getDate("nextEmiDate");
        if (nextEmiDate != null) {
            loan.setNextEmiDate(nextEmiDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
        }
        
        loan.setStatus(LoanStatus.valueOf(doc.getString("status")));
        loan.setApprovedBy(doc.getString("approvedBy"));
        
        Date approvedAt = doc.getDate("approvedAt");
        if (approvedAt != null) {
            loan.setApprovedAt(approvedAt.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }
        
        Date createdAt = doc.getDate("createdAt");
        if (createdAt != null) {
            loan.setCreatedAt(createdAt.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }
        
        // Fetch user name
        Document userDoc = DatabaseConfig.getCollection(DatabaseConfig.USERS)
            .find(Filters.eq("_id", new ObjectId(loan.getUserId()))).first();
        if (userDoc != null) {
            loan.setUserName(userDoc.getString("fullName"));
        }
        
        return loan;
    }
}
