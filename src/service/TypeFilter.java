package service;

import model.Transaction;
import model.TransactionType;

public class TypeFilter implements TransactionFilter {
    private final TransactionType type;

    public TypeFilter(TransactionType type) {
        if (type == null) {
            throw new IllegalArgumentException("Invalid type");
        }
        this.type = type;
    }

    @Override
    public boolean matches(Transaction transaction) {
        return type == transaction.getType();
    }
}
