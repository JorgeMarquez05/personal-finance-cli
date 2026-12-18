package repository;

import exception.InvalidTransactionException;
import model.Category;
import model.Expense;
import model.Income;
import model.Transaction;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class CsvParserTest {

    @Test
    void parseValidExpenseLine() {
        String line = "EXPENSE;25.50;2026-04-10;FOOD;Coffee and toast";

        Transaction tx = CsvParser.parseTransaction(line, 1);

        assertInstanceOf(Expense.class, tx);
        assertEquals(25.50, tx.getAmount());
        assertEquals(LocalDate.of(2026, 4, 10), tx.getDate());
        assertEquals(Category.FOOD, tx.getCategory());
        assertEquals("Coffee and toast", tx.getDescription());
    }

    @Test
    void parseValidIncomeLine() {
        String line = "Income;1000.0;2026-12-12;SALARY;Monthly Salary";

        Transaction tx = CsvParser.parseTransaction(line, 1);

        assertInstanceOf(Income.class, tx);
        assertEquals(1000.0, tx.getAmount());
        assertEquals(LocalDate.of(2026, 12, 12), tx.getDate());
        assertEquals(Category.SALARY, tx.getCategory());
        assertEquals("Monthly Salary", tx.getDescription());
    }

    @Test
    void parseValidLineWithoutDescription() {
        String line = "Income;1000.0;2026-12-12;SALARY;";

        Transaction tx = CsvParser.parseTransaction(line, 1);

        assertInstanceOf(Income.class, tx);
        assertEquals(1000.0, tx.getAmount());
        assertEquals(LocalDate.of(2026, 12, 12), tx.getDate());
        assertEquals(Category.SALARY, tx.getCategory());
        assertEquals("", tx.getDescription());
    }

    @Test
    void parseUnknownTypeThrowsException() {
        String line = "BLOWS;25.50;2026-04-10;FOOD;Coffee and toast";

        InvalidTransactionException ex = assertThrows(InvalidTransactionException.class, () -> CsvParser.parseTransaction(line, 1));
        assertNotNull(ex.getMessage());
        assertTrue(ex.getMessage().contains("line 1"));
    }

    @Test
    void parseFewerThanFourColumnsThrowsException() {
        String line = "EXPENSE;10.0;2026-01-01";

        InvalidTransactionException ex = assertThrows(InvalidTransactionException.class, () -> CsvParser.parseTransaction(line, 2));
        assertNotNull(ex.getMessage());
        assertTrue(ex.getMessage().contains("line 2"));
    }

    @Test
    void parseNonNumericAmountIncludesLineNumberInMessage() {
        String line = "EXPENSE;abc;2026-01-01;FOOD;Test";

        InvalidTransactionException ex = assertThrows(InvalidTransactionException.class, () -> CsvParser.parseTransaction(line, 3));

        assertNotNull(ex.getMessage());
        assertTrue(ex.getMessage().contains("line 3"));
    }

    @Test
    void parseInvalidDateThrowsException() {
        String line = "EXPENSE;10.0;2026-13-45;FOOD;Bad date";

        InvalidTransactionException ex = assertThrows(InvalidTransactionException.class, () -> CsvParser.parseTransaction(line, 4));
        assertNotNull(ex.getMessage());
        assertTrue(ex.getMessage().contains("line 4"));
    }

    @Test
    void parseUnknownCategoryThrowsException() {
        String line = "EXPENSE;10.0;2026-01-01;NON_EXISTENT_CATEGORY;Test";

        InvalidTransactionException ex = assertThrows(InvalidTransactionException.class, () -> CsvParser.parseTransaction(line, 5));
        assertNotNull(ex.getMessage());
        assertTrue(ex.getMessage().contains("line 5"));
    }
}
