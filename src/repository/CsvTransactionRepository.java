package repository;

import exception.StorageException;
import model.Transaction;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static repository.CsvParser.getHeader;
import static repository.CsvParser.parseTransaction;
import static repository.CsvWriter.writeCsv;

public class CsvTransactionRepository implements TransactionRepository {

    private final Path mainFile;


    public CsvTransactionRepository(Path mainFile) {
        if (mainFile == null) {
            throw new IllegalArgumentException("Main Csv file path cannot be null");
        }
        this.mainFile = mainFile;
    }


    @Override
    public void saveAll(List<Transaction> transactions) {
        if (transactions == null) {
            throw new IllegalArgumentException("Transaction list cannot be null");
        }
        writeCsv(mainFile, transactions);
    }

    @Override
    public List<Transaction> loadAll() {
        if (!Files.exists(mainFile)) {
            return new ArrayList<>();
        }
        try {
            List<String> lines = Files.readAllLines(mainFile, StandardCharsets.UTF_8);
            List<Transaction> loaded = new ArrayList<>();

            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty() || line.equalsIgnoreCase(getHeader())) {
                    continue;
                }
                loaded.add(parseTransaction(line, i + 1));
            }
            return loaded;
        } catch (IOException e) {
            throw new StorageException("Failed to load CSV from: " + mainFile, e);
        }
    }
}


