package repository;

import exception.InvalidTransactionException;
import model.Category;
import model.Expense;
import model.Income;
import model.Transaction;

import java.time.DateTimeException;
import java.time.LocalDate;

public class CsvParser {
    private static final String DELIMITER = ";";
    private static final String HEADER = "type;amount;date;category;description";

    private CsvParser() {
    }

    public static String getHeader() {
        return HEADER;
    }

    public static String getDelimiter() {
        return DELIMITER;
    }

    public static Transaction parseTransaction(String line, int lineNbr) {
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length < 4) {
            throw new InvalidTransactionException("Malformed CSV line " + lineNbr + ": " + line);
        }

        String type = parts[0].trim().toUpperCase();
        double amount = parseAmount(parts[1].trim(), lineNbr);
        LocalDate date = parseDate(parts[2].trim(), lineNbr);
        Category category = parseCategory(parts[3].trim(), lineNbr);
        String description = (parts.length >= 5) ? parts[4] : "";

        return switch (type) {
            case "INCOME" -> (new Income(amount, date, category, description));
            case "EXPENSE" -> new Expense(amount, date, category, description);
            default ->
                    throw new InvalidTransactionException("Unknown transaction type on line " + lineNbr + ": " + type);
        };
    }

    private static double parseAmount(String rawAmount, int lineNbr) {
        try {
            return Double.parseDouble(rawAmount);
        } catch (NumberFormatException e) {
            throw new InvalidTransactionException("Invalid amount on line " + lineNbr + ": " + rawAmount);
        }
    }

    private static LocalDate parseDate(String rawDate, int lineNbr) {
        try {
            return LocalDate.parse(rawDate);
        } catch (DateTimeException e) {
            throw new InvalidTransactionException("Invalid date on line " + lineNbr + ": " + rawDate);
        }
    }

    private static Category parseCategory(String rawCategory, int lineNbr) {
        try {
            return Category.valueOf(rawCategory);
        } catch (IllegalArgumentException e) {
            throw new InvalidTransactionException("Invalid Category on line " + lineNbr + ": " + rawCategory);
        }
    }


}
