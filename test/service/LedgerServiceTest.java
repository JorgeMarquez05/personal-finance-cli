package service;

import model.Category;
import model.Expense;
import model.Income;
import model.Transaction;
import model.TransactionType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LedgerServiceTest {

    @Test
    void addTransactionAndCalculateBalance() {
        LedgerService service = new LedgerService();

        service.addTransaction(new Income(1000.0, LocalDate.of(2026, 4, 1), Category.SALARY, "Pay"));
        service.addTransaction(new Expense(150.0, LocalDate.of(2026, 4, 5), Category.FOOD, "Groceries"));

        assertEquals(2, service.getTransactions().size());
        assertEquals(850.0, service.getBalance());
    }

    @Test
    void addNullTransactionThrowsException() {
        LedgerService service = new LedgerService();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.addTransaction(null)
        );
    }

    @Test
    void filterByCategoryAndType() {
        LedgerService service = new LedgerService();
        Transaction foodExpense = new Expense(40.0, LocalDate.of(2026, 4, 2), Category.FOOD, "Lunch");
        Transaction salaryIncome = new Income(2000.0, LocalDate.of(2026, 4, 1), Category.SALARY, "Salary");

        service.addTransaction(foodExpense);
        service.addTransaction(salaryIncome);

        List<Transaction> onlyFood = service.filter(new CategoryFilter(Category.FOOD));
        List<Transaction> onlyExpenses = service.filter(new TypeFilter(TransactionType.EXPENSE));
        List<Transaction> aprilTx = service.filter(new MonthFilter(YearMonth.of(2026, 4)));

        assertEquals(List.of(foodExpense), onlyFood);
        assertEquals(List.of(foodExpense), onlyExpenses);
        assertEquals(2, aprilTx.size());
    }

    @Test
    void filterWithNullThrowsException() {
        LedgerService service = new LedgerService();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.filter(null)
        );
    }

    @Test
    void signedTotalsByCategoryAggregatesProperly() {
        LedgerService service = new LedgerService();
        service.addTransaction(new Expense(30.0, LocalDate.of(2026, 4, 1), Category.FOOD, "Coffee"));
        service.addTransaction(new Expense(20.0, LocalDate.of(2026, 4, 2), Category.FOOD, "Snack"));
        service.addTransaction(new Income(500.0, LocalDate.of(2026, 4, 3), Category.OTHER, "Bonus"));

        Map<Category, Double> totals = service.getSignedTotalsByCategory();

        assertEquals(-50.0, totals.get(Category.FOOD));
        assertEquals(500.0, totals.get(Category.OTHER));
    }
}
