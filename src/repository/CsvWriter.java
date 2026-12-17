package repository;

import exception.StorageException;
import model.Transaction;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static repository.CsvParser.getDelimiter;
import static repository.CsvParser.getHeader;

public class CsvWriter {


    private CsvWriter() {
    }

    public static void writeCsv(Path targetFile, List<Transaction> transactions) {
        if (targetFile == null) {
            throw new IllegalArgumentException("Target file path cannot be null");
        }
        if (transactions == null) {
            throw new IllegalArgumentException("Transaction list cannot be null");
        }

        try {
            ensureParentDirectory(targetFile);

            List<String> lines = new ArrayList<>();
            lines.add(getHeader());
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

    private static void ensureParentDirectory(Path filePath) throws IOException {
        Path parent = filePath.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
    }

    private static String formatRow(Transaction tx) {
        String type = tx.getType().getLabel();
        String cleanDescription = sanitizeDescription(tx.getDescription());
        return String.join(getDelimiter(), type, Double.toString(tx.getAmount()), tx.getDate().toString(), tx.getCategory().name(), cleanDescription);
    }

    private static String sanitizeDescription(String description) {
        if (description == null) {
            return "";
        }
        return description.replace("\r\n", "").replace("\n", "").replace("\r", "").replace(getDelimiter(), ",");
    }
}


