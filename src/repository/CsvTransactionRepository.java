package repository;

import exception.InvalidTransactionException;
import exception.StorageException;
import model.Category;
import model.Expense;
import model.Income;
import model.Transaction;

import java.io.IOException;
import java.lang.classfile.instruction.TableSwitchInstruction;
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
