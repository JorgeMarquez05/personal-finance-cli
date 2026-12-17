package repository;

import model.Transaction;

import java.nio.file.Path;
import java.util.List;

public class CsvTransactionRepository implements TransactionRepository {
    private static final String DELIMITER = ";";
    private static final String HEADER = "type;amount;date;category;description";

    private final CsvStorage storage;

    public CsvTransactionRepository(Path filePath) {
        this.storage = new CsvStorage(filePath);
    }


    @Override
    public void saveAll(List<Transaction> transactions) {
        storage.saveMain(transactions);
    }

    @Override
    public List<Transaction> loadAll() {
        return storage.loadMain();
    }

    public Path exportYear(List<Transaction> transactions, int year, Path outputDir) {
        return storage.exportYear(transactions, year, outputDir);
    }

    public List<Path> exportMonthly(List<Transaction> transactions, Path outputDir) {
        return storage.exportMonthly(transactions, outputDir);
    }


}
