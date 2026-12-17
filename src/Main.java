import repository.CsvStorage;
import repository.CsvTransactionRepository;
import repository.TransactionExporter;
import repository.TransactionRepository;
import service.LedgerService;
import ui.CliMenu;

import java.nio.file.Path;
import java.util.Scanner;

public class Main {
    private static final String DEFAULT_SOURCE = "csv";
    private static final String DEFAULT_EXPORT_FORMAT = "csv";


    public static void main(String[] args) {
        checkArguments(args);

        String sourceType = args.length >= 1 ? args[0].toLowerCase() : DEFAULT_SOURCE;
        String exportFormat = args.length >= 2 ? args[1].toLowerCase() : DEFAULT_EXPORT_FORMAT;

        System.out.println("Active config -> source: " + sourceType + " | export: " + exportFormat);

        TransactionRepository repository = createRepository(sourceType);
        TransactionExporter exporter = createExporter(exportFormat);

        LedgerService ledger = new LedgerService();

        try (Scanner scanner = new Scanner(System.in)) {
            CliMenu menu = new CliMenu(ledger, repository, exporter, scanner);
            menu.start();
        }
    }

    private static TransactionRepository createRepository(String sourceType) {
        return switch (sourceType) {
            case "csv" -> new CsvTransactionRepository(Path.of("data/transactions.csv"));
            case "json" -> throw new UnsupportedOperationException("JSON repository not implemented yet");
            default -> throw new IllegalArgumentException("Unsupported source format: " + sourceType);
        };
    }

    private static TransactionExporter createExporter(String exportFormat) {
        return switch (exportFormat) {
            case "csv" -> new CsvStorage(Path.of("data/transactions.csv"));
            case "json" -> throw new UnsupportedOperationException("JSON exporter not implemented yet");
            default -> throw new IllegalArgumentException("Unsupported export format: " + exportFormat);
        };
    }

    private static void checkArguments(String[] args) {
        if (args.length == 0) {
            System.out.println("No arguments provided. Using defaults: source=" + DEFAULT_SOURCE + ", export=" + DEFAULT_EXPORT_FORMAT);
        } else if (args.length == 1) {
            System.out.println("Only source provided. Using default export format: " + DEFAULT_EXPORT_FORMAT);
        }
    }
}
