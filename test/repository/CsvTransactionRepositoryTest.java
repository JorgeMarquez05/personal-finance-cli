package repository;

import model.Category;
import model.Expense;
import model.Income;
import model.Transaction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvTransactionRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void loadAllReturnsEmptyListWhenFileDoesNotExist() {
        Path missingFile = tempDir.resolve("nonexistent.csv");
        CsvTransactionRepository repository = new CsvTransactionRepository(missingFile);

        List<Transaction> result = repository.loadAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void saveAllAndLoadAllRoundTrip() {
        Path file = tempDir.resolve("transactions.csv");
        CsvTransactionRepository repository = new CsvTransactionRepository(file);

        List<Transaction> transactions = List.of(
                new Income(1200.0, LocalDate.of(2026, 4, 1), Category.SALARY, "April pay"),
                new Expense(35.0, LocalDate.of(2026, 4, 2), Category.FOOD, "Lunch; downtown")
        );

        repository.saveAll(transactions);
        List<Transaction> loaded = repository.loadAll();

        assertEquals(2, loaded.size());
        assertInstanceOf(Income.class, loaded.get(0));
        assertInstanceOf(Expense.class, loaded.get(1));
        assertEquals("Lunch, downtown", loaded.get(1).getDescription());
    }
}
