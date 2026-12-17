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
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class CsvStorage implements TransactionExporter {
    private static final String DELIMITER = ";";
    private static final String HEADER = "type;amount;date;category;description";

    private final Path mainFile;

    public CsvStorage(Path mainFile) {
        if (mainFile == null) {
            throw new IllegalArgumentException("Main Csv file path cannot be null");
        }
        this.mainFile = mainFile;
    }

    public void saveMain(List<Transaction> transactions) {
        if (transactions == null) {
            throw new IllegalArgumentException("Transaction list cannot be null");
        }
        writeCsv(mainFile, transactions);
    }

    public List<Transaction> loadMain() {
        if (!Files.exists(mainFile)) {
            return new ArrayList<>();
        }
        try {
            List<String> lines = Files.readAllLines(mainFile, StandardCharsets.UTF_8);
            List<Transaction> loaded = new ArrayList<>();

            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty() || line.equalsIgnoreCase(HEADER)) {
                    continue;
                }
                loaded.add(parseTransaction(line, i + 1));
            }
            return loaded;
        } catch (IOException e) {
            throw new StorageException("Failed to load CSV from: " + mainFile, e);
        }
    }

    @Override
    public Path exportYear(List<Transaction> transactions, int year, Path outputDir) {
        validateExportArgs(transactions, outputDir);

        List<Transaction> filtered = new ArrayList<>();
        for (Transaction tx : transactions) {
            if (tx != null && tx.getDate() != null && tx.getDate().getYear() == year) {
                filtered.add(tx);
            }
        }

        Path targetFile = outputDir.resolve(year + ".csv");
        writeCsv(targetFile, filtered);
        return targetFile;
    }

    @Override
    public List<Path> exportMonthly(List<Transaction> transactions, Path outputDir) {
        validateExportArgs(transactions, outputDir);

        Map<YearMonth, List<Transaction>> byMonth = new TreeMap<>();
        for (Transaction tx : transactions) {
            if (tx != null && tx.getDate() != null) {
                YearMonth ym = YearMonth.from(tx.getDate());
                byMonth.computeIfAbsent(ym, k -> new ArrayList<>()).add(tx);
            }
        }

        List<Path> createdFiles = new ArrayList<>();
        for (Map.Entry<YearMonth, List<Transaction>> entry : byMonth.entrySet()) {
            Path targetFile = outputDir.resolve(entry.getKey() + ".csv");
            writeCsv(targetFile, entry.getValue());
            createdFiles.add(targetFile);
        }
        return createdFiles;
    }

    private void validateExportArgs(List<Transaction> transactions, Path outputDir) {
        if (transactions == null) {
            throw new IllegalArgumentException("Transaction list cannot be null");
        }
        if (outputDir == null) {
            throw new IllegalArgumentException("Output directory cannot be null");
        }
    }

    private void writeCsv(Path targetFile, List<Transaction> transactions) {
        try {
            ensureParentDirectory(targetFile);

            List<String> lines = new ArrayList<>();
            lines.add(HEADER);
            for (Transaction tx : transactions) {
                if (tx != null) {
                    lines.add(formatRow(tx));
                }
            }
            Files.write(targetFile, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new StorageException("Failed to write CSV to: " + targetFile, e);
        }
    }

    private void ensureParentDirectory(Path filePath) throws IOException {
        Path parent = filePath.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
    }

    private String formatRow(Transaction tx) {
        String type = tx.getType().getLabel();
        String cleanDescription = sanitizeDescription(tx.getDescription());
        return String.join(DELIMITER, type, Double.toString(tx.getAmount()), tx.getDate().toString(), tx.getCategory().name(), cleanDescription);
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
        String description = (parts.length >= 5) ? parts[4] : "";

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
            throw new InvalidTransactionException("Invalid amount on line " + lineNbr + ": " + rawAmount);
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
