package service;

import model.Category;
import model.Transaction;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class LedgerService {
    private final List<Transaction> transactions = new ArrayList<>();

    public void addTransaction(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null");
        }
        transactions.add(transaction);
    }

    public List<Transaction> getTransactions() {
        return List.copyOf(transactions);
    }

    public double getBalance() {
        double total = 0.0;
        for (Transaction tx : transactions) {
            total += tx.signedAmount();
        }
        return total;
    }

    public List<Transaction> filter(TransactionFilter filter) {
        if (filter == null) {
            throw new IllegalArgumentException("Filter cannot be null");
        }
        List<Transaction> result = new ArrayList<>();
        for (Transaction tx : transactions) {
            if (filter.matches(tx)) {
                result.add(tx);
            }
        }
        return result;
    }

    public Map<Category, Double> getSignedTotalsByCategory() {
        Map<Category, Double> totals = new EnumMap<>(Category.class);
        for (Transaction tx : transactions) {
            Category category = tx.getCategory();
            double current = totals.getOrDefault(category, 0.0);
            totals.put(category, current + tx.signedAmount());
        }
        return totals;
    }
}
