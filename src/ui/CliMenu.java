package ui;

import exception.InvalidTransactionException;
import exception.StorageException;
import model.*;
import repository.TransactionRepository;
import service.CategoryFilter;
import service.LedgerService;
import service.TransactionFilter;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

import static ui.TransactionPrinter.printTable;


public class CliMenu {
    private final LedgerService ledger;
    private final TransactionRepository repository;
    private final Scanner scanner;

    public CliMenu(LedgerService ledgerService, TransactionRepository repository, Scanner scanner) {
        this.ledger = ledgerService;
        this.repository = repository;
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

    private void printMenuOptions(String menuOption) {
        System.out.println(menuOption);
    }

    private void printMenu() {
        printMenuOptions("\n----------------Personal Finance CLI----------------");
        for (MenuOption option : MenuOption.values()) {
            printMenuOptions(option.getCode() + ": " + option.getLabel());
        }
    }

    private MenuOption readMenuOption() {
        int rawCode = readInt("Choose an option: ");
        MenuOption option = MenuOption.fromCode(rawCode);
        if (option == null) {
            System.out.println("Invalid option please try again");
        }
        return option;
    }

    private boolean handleChoice(MenuOption selected) {
        switch (selected) {
            case ADD_INCOME -> addTransaction(true);
            case ADD_EXPENSE -> addTransaction(false);
            case LIST_ALL -> listTransactions();
            case FILTER_BY_CATEGORY -> filterByCategory();
//            case SHOW_SUMMARY -> showSummary();
//            case SAVE -> saveTransactions();
            case EXIT -> {
                saveTransactions();
                System.out.println("Goodbye!");
            }

        }
        return selected != MenuOption.EXIT;
    }

    private void addTransaction(boolean isIncome) {
        try {
            double amount = readDouble("Amount: ");
            LocalDate date = readDate("Date (YYYY-MM-DD, blank for today): ");
            Category category = readCategory();
            String description = readNonEmptyString("Description: ");
            Transaction tx = isIncome ? new Income(amount, date, category, description) : new Expense(amount, date, category, description);

            ledger.addTransaction(tx);
            System.out.println((isIncome ? "Income" : "Expense") + " added.");
        } catch (InvalidTransactionException e) {
            System.out.println("Validation error: " + e.getMessage());
        }
    }

    private void listTransactions() {
        List<Transaction> transactions = ledger.getTransactions();
        if (transactions.isEmpty()) {
            System.out.println("No transactions record yet");
            return;
        }
        printTable("All transactions", transactions);
    }


    private void filterByCategory() {
        Category category = readCategory();
        List<Transaction> transactions = ledger.filter(new CategoryFilter(category));
        printTable("Filter by " + category.name(), transactions);
    }

    private void saveTransactions() {
        try {
            repository.saveAll(ledger.getTransactions());
            System.out.println("Transaction saved successfully");
        } catch (StorageException e) {
            System.out.println("Error saving transaction: " + e.getMessage());
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please insert a valid integer");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().replace(",", ".");
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Please insert a valid number");
            }
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return LocalDate.now();
            try {
                return LocalDate.parse(input);
            } catch (DateTimeException e) {
                System.out.println("Invalid date format. Use YYYY-MM-DD or leave it blank");
            }
        }
    }

    private void printCategories() {
        Category[] categories = Category.values();
        System.out.print("Category (");
        for (int i = 0; i < categories.length; ++i) {
            System.out.print(categories[i].name() + (i < categories.length - 1 ? ", " : ""));
        }
        System.out.print("): ");
    }

    private Category readCategory() {
        while (true) {
            printCategories();
            String input = scanner.nextLine().trim().toUpperCase();
            try {
                return Category.valueOf(input);
            } catch (IllegalArgumentException e) {
                System.out.println("Unknown category. Pick one from the list");
            }
        }
    }

    private String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("This field cannot be empty");
        }
    }
}
