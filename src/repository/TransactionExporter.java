package repository;

import model.Transaction;

import java.nio.file.Path;
import java.util.List;

public interface TransactionExporter {
    Path exportYear(List<Transaction> transactions, int year, Path outputDir);

    List<Path> exportMonthly(List<Transaction> transactions, Path outputDir);
}

