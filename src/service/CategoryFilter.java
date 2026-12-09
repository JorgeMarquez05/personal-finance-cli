package service;

import model.Category;
import model.Transaction;

public class CategoryFilter implements TransactionFilter {
    private final Category targetCategory;

    public CategoryFilter(Category targetCategory) {
        if (targetCategory == null) {
            throw new IllegalArgumentException("Target category cannot be null");
        }
        this.targetCategory = targetCategory;
    }

    @Override
    public boolean matches(Transaction transaction) {
        return transaction != null && transaction.getCategory() == targetCategory;
    }
}
