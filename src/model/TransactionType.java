package model;

import java.util.Locale;

public enum TransactionType {
    INCOME("Income"), EXPENSE("Expense");
    private final String label;

    TransactionType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static TransactionType fromInput(String raw) {
        if (raw == null) {
            return null;
        }
        String normalized = raw.trim().toUpperCase();
        return switch (normalized) {
            case "INCOME", "I" -> INCOME;
            case "EXPENSE", "E" -> EXPENSE;
            default -> null;
        };
    }
}
