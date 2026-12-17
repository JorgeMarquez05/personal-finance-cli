package ui;

import model.Category;
import model.Transaction;
import model.TransactionType;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Scanner;

public final class ConsoleInput {

    public static int readInt(Scanner scanner, String prompt) {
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

    public static double readDouble(Scanner scanner, String prompt) {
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

    public static LocalDate readDate(Scanner scanner, String prompt) {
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

    private static void printCategories() {
        Category[] categories = Category.values();
        System.out.print("Category (");
        for (int i = 0; i < categories.length; ++i) {
            System.out.print(i + 1 + ": " + categories[i].name() + (i < categories.length - 1 ? ", " : ""));
        }
        System.out.print("): ");

    }

    public static Category readCategory(Scanner scanner) {
        Category[] categories = Category.values();

        while (true) {
            printCategories();
            String input = scanner.nextLine().trim().toUpperCase();

            try {
                int choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= categories.length) {
                    return categories[choice - 1];
                } else {
                    System.out.println("Number out of range. Pick between 1 and " + categories.length + ".");
                }
            } catch (NumberFormatException ignored) {
            }

            try {
                return Category.valueOf(input);
            } catch (IllegalArgumentException e) {
                System.out.println("Unknown category. Pick one from the list");
            }
        }
    }

    public static String readNonEmptyString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("This field cannot be empty");
        }
    }

    public static TransactionType readTransactionType(Scanner scanner) {
        while (true) {
            System.out.println("Type (INCOME/I or EXPENSE/E): ");
            TransactionType type = TransactionType.fromInput(scanner.nextLine());
            if (type != null) {
                return type;
            }
            System.out.println("Invalid type");
        }
    }

    public static YearMonth readYearMonth(Scanner scanner, String prompt) {
        while (true) {
            System.out.println(prompt);
            String input = scanner.nextLine().trim();
            try {
                return YearMonth.parse(input);
            } catch (DateTimeException e) {
                System.out.println("Invalid month format. Use YYYY-MM (ex. 2026-12)");
            }
        }
    }

}
