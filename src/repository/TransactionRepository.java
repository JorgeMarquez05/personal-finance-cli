package repository;

import model.Transaction;

import java.util.List;

public interface TransactionRepository {
    void saveAll(List<Transaction> transactions);

    List<Transaction> loadAll();
}
