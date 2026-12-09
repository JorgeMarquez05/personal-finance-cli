import exception.InvalidTransactionException;
import model.Category;
import model.Expense;
import model.Income;
import model.Transaction;
import service.CategoryFilter;
import service.LedgerService;

import java.nio.file.LinkOption;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        LedgerService ledger = new LedgerService();
        ledger.addTransaction(new Income(1000, LocalDate.now(), Category.SALARY, "Monthly Salary"));
        ledger.addTransaction(new Expense(45.50, LocalDate.now(), Category.FOOD, "Groceries"));
        ledger.addTransaction(new Expense(18.00, LocalDate.now(), Category.FOOD, "Lunch"));
        ledger.addTransaction(new Expense(600.0, LocalDate.now(), Category.RENT, "Room rent"));

        try {
            ledger.addTransaction(new Income(8, LocalDate.now(), null, "Invalid"));
        } catch (InvalidTransactionException e) {
            System.out.println("Caught expected error: " + e.getMessage());
        }

        System.out.println("-------All Transactions---------");
        for (Transaction tx : ledger.getTransactions()) {
            System.out.println(tx);
        }
        System.out.printf("%nCurrent Balance: %.2f%n", ledger.getBalance());

        System.out.println("%n------- Total by Category ---------");
        for (Map.Entry<Category, Double> entry : ledger.getSignedTotalsByCategory().entrySet()) {
            System.out.printf("%s: %.2f%n", entry.getKey(), entry.getValue());
        }

        System.out.println("%n---- Food Filter ----- ");
        List<Transaction> foodTxs = ledger.filter(new CategoryFilter(Category.FOOD));
        for (Transaction tx : foodTxs) {
            System.out.println(tx);
        }
    }
}
