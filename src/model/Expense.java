package model;

import java.time.LocalDate;

public class Expense extends Transaction {
    public Expense(double amount, LocalDate date, Category category, String description) {
        super(amount, date, category, description);
    }

    @Override
    public double signedAmount() {
        return -getAmount();
    }

    @Override
    public TransactionType getType() {
        return TransactionType.EXPENSE;
    }
}
