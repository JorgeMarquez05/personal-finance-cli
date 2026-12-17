package repository;

import model.Transaction;

import java.nio.file.Path;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static repository.CsvWriter.writeCsv;

public class CsvExporter implements TransactionExporter {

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
}
