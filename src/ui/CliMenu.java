package ui;

import exception.InvalidTransactionException;
import exception.StorageException;
import model.*;
import repository.TransactionExporter;
import repository.TransactionRepository;
import service.*;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import static model.MenuOption.printMenuOptions;
import static ui.ConsoleInput.*;
import static ui.TransactionPrinter.printTable;
import static ui.TransactionPrinter.printTitle;


public class CliMenu {
    private final LedgerService ledger;
    private final TransactionRepository repository;
    private final TransactionExporter exporter;
    private final Scanner scanner;
    private static final int HEADER_LENGTH = 40;
    private static final Path EXPORTS_DIR = Path.of("exports");


    public CliMenu(LedgerService ledgerService, TransactionRepository repository, TransactionExporter exporter, Scanner scanner) {
        this.ledger = ledgerService;
        this.repository = repository;
        this.exporter = exporter;
        this.scanner = scanner;
    }

    public void start() {
        loadInitialTransaction();
        boolean running = true;
        while (running) {
            printMenu();
            MenuOption selected = readMenuOption();
            if (selected != null) {
                running = handleChoice(selected);
            }
        }
    }

    private void loadInitialTransaction() {
        try {
            List<Transaction> saved = repository.loadAll();
            for (Transaction tx : saved) {
                ledger.addTransaction(tx);
            }
            System.out.println("Loaded :" + saved.size() + " transaction(s) from storage");
        } catch (StorageException | InvalidTransactionException e) {
            System.out.println("Couldn't load saved transactions: " + e.getMessage());
        }
    }

    private void printMenu() {
        printTitle("Personal Finance CLI", HEADER_LENGTH);
        printMenuOptions();
    }

    private MenuOption readMenuOption() {
        int rawCode = readInt(scanner, "Choose an option: ");
        MenuOption option = MenuOption.fromCode(rawCode);
        if (option == null) {
            System.out.println("Invalid option please try again");
        }
        return option;
    }

    private boolean handleChoice(MenuOption selected) {
        switch (selected) {
            case ADD_INCOME -> addTransaction(TransactionType.INCOME);
            case ADD_EXPENSE -> addTransaction(TransactionType.EXPENSE);
            case LIST_ALL -> listTransactions();
            case FILTER_BY_CATEGORY -> filterByCategory();
            case FILTER_BY_TYPE -> filterByType();
            case FILTER_BY_MONTH -> filterByYearMonth();
            case EXPORT_MONTHLY_CSV -> exportMonthlyCsvs();
            case EXPORT_YEAR_CSV -> exportYearCsv();
            case SHOW_SUMMARY -> showSummary();
            case SAVE -> saveTransactions();
            case EXIT -> {
                saveTransactions();
                System.out.println("Goodbye!");
            }

        }
        return selected != MenuOption.EXIT;
    }

    private void addTransaction(TransactionType type) {
        try {
            double amount = readDouble(scanner, "Amount: ");
            LocalDate date = readDate(scanner, "Date (YYYY-MM-DD, blank for today): ");
            Category category = readCategory(scanner);
            String description = readNonEmptyString(scanner, "Description: ");

            Transaction tx = switch (type) {
                case INCOME -> new Income(amount, date, category, description);
                case EXPENSE -> new Expense(amount, date, category, description);
            };

            ledger.addTransaction(tx);
            System.out.println(type.getLabel() + " added.");
        } catch (InvalidTransactionException e) {
            System.out.println("Validation error: " + e.getMessage());
        }
    }

    private void listTransactions() {
        List<Transaction> transactions = ledger.getTransactions();
        printTable("All transactions", transactions);
    }

    private void runFilter(String title, TransactionFilter filter) {
        List<Transaction> transactions = ledger.filter(filter);
        printTable(title, transactions);
    }

    private void filterByCategory() {
        Category category = readCategory(scanner);
        runFilter("Filter by " + category.name(), new CategoryFilter(category));
    }

    private void filterByYearMonth() {
        YearMonth yearMonth = readYearMonth(scanner, "Month (YYYY-MM): ");
        runFilter("Filter by " + yearMonth, new MonthFilter(yearMonth));
    }

    private void filterByType() {
        TransactionType type = readTransactionType(scanner);
        runFilter("Filter by " + type, new TypeFilter(type));
    }

    private void exportYearCsv() {
        int year = ConsoleInput.readInt(scanner, "Year (YYYY): ");
        try {
            Path exportedFile = exporter.exportYear(ledger.getTransactions(), year, EXPORTS_DIR);
            System.out.println("Year CSV exported to: " + exportedFile);
        } catch (StorageException e) {
            System.out.println("Failed to export year CSV: " + e.getMessage());
        }
    }

    private void exportMonthlyCsvs() {
        try {
            List<Path> exportedFiles = exporter.exportMonthly(ledger.getTransactions(), EXPORTS_DIR);
            if (exportedFiles.isEmpty()) {
                System.out.println("No transactions found to export monthly CSVs.");
                return;
            }
            System.out.println("Monthly CSVs exported:");
            for (Path file : exportedFiles) {
                System.out.println(" - " + file);
            }
        } catch (StorageException e) {
            System.out.println("Failed to export monthly CSVs: " + e.getMessage());
        }
    }

    private void showSummary() {
        printTitle("Show Summary", HEADER_LENGTH);
        System.out.printf("\nCurrent Balance: %.2f\n", ledger.getBalance());
        printTitle("Totals by Category", HEADER_LENGTH);
        for (Map.Entry<Category, Double> entry : ledger.getSignedTotalsByCategory().entrySet()) {
            System.out.printf("%s: %.2f%n", entry.getKey(), entry.getValue());
        }
    }

    private void saveTransactions() {
        try {
            repository.saveAll(ledger.getTransactions());
            System.out.println("Transaction saved successfully");
        } catch (StorageException e) {
            System.out.println("Error saving transaction: " + e.getMessage());
        }
    }
}
