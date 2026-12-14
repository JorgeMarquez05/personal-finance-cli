package model;

import exception.InvalidTransactionException;

import java.time.LocalDate;
import java.util.UUID;

public abstract class Transaction {
    private final String id;
    private final double amount;
    private final Category category;
    private final LocalDate date;
    private final String description;

    protected Transaction(double amount, LocalDate date, Category category, String description) {
        if (amount <= 0) {
            throw new InvalidTransactionException("Amount must be greater than 0");
        }
        if (date == null) {
            throw new InvalidTransactionException("Date cannot be null");
        }
        if (category == null) {
            throw new InvalidTransactionException("The transaction must be on one category ");
        }
        this.id = UUID.randomUUID().toString().substring(0, 8);
        this.amount = amount;
        this.date = date;
        this.category = category;
        this.description = (description == null) ? "" : description.trim();
    }

    public String getId() {
        return this.id;
    }

    public double getAmount() {
        return this.amount;
    }

    public LocalDate getDate() {
        return this.date;
    }

    public String getDescription() {
        return this.description;
    }

    public Category getCategory() {
        return this.category;
    }

    public abstract double signedAmount();

    public abstract TransactionType getType();

    @Override
    public String toString() {
        return String.format("[%s] %s | %-7s | %9.2f | %-10s | %s", id, date, getType(), signedAmount(), category, description);
    }
}
