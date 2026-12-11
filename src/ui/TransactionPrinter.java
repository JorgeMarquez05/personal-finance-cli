package ui;

import model.Transaction;

import java.util.List;
import java.util.Objects;

public class TransactionPrinter {
    private static final String HEADER_FORMAT = "%-10s | %-10s | %-7s | %-9s | %-10s | %s";
    private static final String ROW_FORMAT = "[%s] | %s | %-7s | %9.2f | %-10s | %s";
    private static final String EMPTY_MESSAGE = "No transactions to display.";

    private TransactionPrinter() {
    }

    public static String formatHeader() {
        return String.format(HEADER_FORMAT, "[ID]", "DATE", "TYPE", "AMOUNT", "CATEGORY", "DESCRIPTION");
    }

    private static void printHeader() {
        String header = formatHeader();
        System.out.println(header);
        System.out.println("-".repeat(header.length()));
    }

    private static void printHeader(String formattedHeader) {
        System.out.println(formattedHeader);
        System.out.println("-".repeat(formattedHeader.length()));
    }

    public static String formatRow(Transaction tx) {
        Objects.requireNonNull(tx, "Transaction cannot be null");
        return (String.format(ROW_FORMAT, tx.getId(), tx.getDate(), tx.getType(), tx.signedAmount(), tx.getCategory(), tx.getDescription()));
    }

    private static void printRows(List<Transaction> transactions) {
        for (Transaction tx : transactions) {
            System.out.println(formatRow(tx));
        }
    }

    private static String formatTitle(String title, int width) {
        String safeTitle = (title == null || title.isBlank()) ? "" : " " + title.trim().toUpperCase() + " ";
        if (safeTitle.length() >= width)
            return safeTitle;
        int totalDashes = width - safeTitle.length();
        int leftDashes = totalDashes / 2;
        int rightDashes = totalDashes - leftDashes;
        return "-".repeat(leftDashes) + safeTitle + "-".repeat(rightDashes);
    }

    private static void printTitle(String title, int width) {
        System.out.println(formatTitle(title, width));
    }

    public static void printTable(String title, List<Transaction> transactions) {
        String formattedHeader = formatHeader();

        if (title != null && !title.isBlank()) {
            printTitle(title, formattedHeader.length());
        }
        if (transactions == null || transactions.isEmpty()) {
            System.out.println(EMPTY_MESSAGE);
            return;
        }
        printHeader(formattedHeader);
        printRows(transactions);
    }
}
