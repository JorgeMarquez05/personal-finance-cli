package service;


import model.Transaction;

import java.time.YearMonth;

public class MonthFilter implements TransactionFilter {
    private final YearMonth targetMonth;

    public MonthFilter(YearMonth targetMonth) {
        if (targetMonth == null) {
            throw new IllegalArgumentException("Target Date cannot be null");
        }
        this.targetMonth = targetMonth;
    }

    @Override
    public boolean matches(Transaction transaction) {
        return transaction != null && transaction.getDate() != null && targetMonth.equals(YearMonth.from(transaction.getDate()));
    }
}
