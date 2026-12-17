import repository.CsvTransactionRepository;
import repository.TransactionRepository;
import service.LedgerService;
import ui.CliMenu;

import java.nio.file.Path;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        LedgerService ledger = new LedgerService();
        CsvTransactionRepository repository = new CsvTransactionRepository(Path.of("data/transactions.csv"));

        try (Scanner scanner = new Scanner(System.in)) {
            CliMenu menu = new CliMenu(ledger, repository, scanner);
            menu.start();
        }
    }
}
