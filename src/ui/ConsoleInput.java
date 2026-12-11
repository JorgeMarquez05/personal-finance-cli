package ui;

import model.Category;

import java.time.DateTimeException;
import java.time.LocalDate;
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
            System.out.print(categories[i].name() + (i < categories.length - 1 ? ", " : ""));
        }
        System.out.print("): ");
    }

    public static Category readCategory(Scanner scanner) {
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

}
