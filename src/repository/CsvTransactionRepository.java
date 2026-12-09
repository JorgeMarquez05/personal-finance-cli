package repository;

import exception.InvalidTransactionException;
import exception.StorageException;
import model.Category;
import model.Expense;
import model.Income;
import model.Transaction;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CsvTransactionRepository implements TransactionRepository {
    private static final String DELIMITER = ";";
    private static final String HEADER = "type;amount;date;category;description";

    private final Path filePath;

    public CsvTransactionRepository(Path filePath) {
        if (filePath == null) {
            throw new IllegalArgumentException("File path cannot be null");
        }
        this.filePath = filePath;
    }


    @Override
    public void saveAll(List<Transaction> transactions) {
        if (transactions == null) {
            throw new IllegalArgumentException("Transaction list cannot be null");
        }

        try {
            ensureParentDirectory();

            List<String> lines = new ArrayList<>();
            lines.add(HEADER);

            for (Transaction tx : transactions) {
                if (tx != null) {
                    lines.add(toCsvLine(tx));
                }
            }

            Files.write(filePath, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new StorageException("Failed to save transaction to: " + filePath, e);
        }
    }

    private void ensureParentDirectory() throws IOException {
        Path parent = filePath.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectory(parent);
        }
    }

    private String toCsvLine(Transaction tx) {
        String type = (tx instanceof Income) ? "INCOME" : "EXPENSE";
        String cleanDescription = sanitizeDescription(tx.getDescription());
        return String.join(DELIMITER, type, Double.toString(tx.getAmount()), tx.getDate().toString(), tx.getCategory().name(), cleanDescription);
    }

    @Override
    public List<Transaction> loadAll() {
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }

        try {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            List<Transaction> loaded = new ArrayList<>();

            for (int i = 0; i < lines.size(); ++i) {
                String line = lines.get(i).trim();

                if (line.isEmpty() || line.equalsIgnoreCase(HEADER)) {
                    continue;
                }
                loaded.add(parseTransaction(line, i + 1));


            }

            return loaded;
        } catch (IOException e) {
            throw new StorageException("Failed to load transaction from " + filePath, e);
        }
    }

    private Transaction parseTransaction(String line, int lineNbr) {
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length < 4) {
            throw new InvalidTransactionException("Malformed CSV line " + lineNbr + ": " + line);
        }

        String type = parts[0].trim().toUpperCase();
        double amount = parseAmount(parts[1].trim(), lineNbr);
        LocalDate date = parseDate(parts[2].trim(), lineNbr);
        Category category = parseCategory(parts[3].trim(), lineNbr);
        String description = (parts.length > 5) ? parts[4] : "";

        return switch (type) {
            case "INCOME" -> (new Income(amount, date, category, description));
            case "EXPENSE" -> new Expense(amount, date, category, description);
            default ->
                    throw new InvalidTransactionException("Unknown transaction type on line " + lineNbr + ": " + type);
        };
    }

    private Double parseAmount(String rawAmount, int lineNbr) {
        try {
            return Double.parseDouble(rawAmount);
        } catch (NumberFormatException e) {
            throw new InvalidTransactionException("Invalid amout on line " + lineNbr + ": " + rawAmount);
        }
    }

    private LocalDate parseDate(String rawDate, int lineNbr) {
        try {
            return LocalDate.parse(rawDate);
        } catch (DateTimeException e) {
            throw new InvalidTransactionException("Invalid date on line " + lineNbr + ": " + rawDate);
        }
    }

    private Category parseCategory(String rawCategory, int lineNbr) {
        try {
            return Category.valueOf(rawCategory);
        } catch (IllegalArgumentException e) {
            throw new InvalidTransactionException("Invalid Category on line " + lineNbr + ": " + rawCategory);
        }
    }

    private String sanitizeDescription(String description) {
        if (description == null) {
            return "";
        }
        return description.replace("\r\n", "").replace("\n", "").replace("\r", "").replace(DELIMITER, ",");
    }
}
