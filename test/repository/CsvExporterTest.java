package repository;

import model.Category;
import model.Expense;
import model.Income;
import model.Transaction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvExporterTest {

    @TempDir
    Path tempDir;

    @Test
    void exportYearFiltersOnlyRequestedYear() throws Exception {
        CsvExporter exporter = new CsvExporter();
        Path outputDir = tempDir.resolve("exports");

        List<Transaction> txs = List.of(new Income(2000.0, LocalDate.of(2025, 11, 10), Category.SALARY, "Last year"), new Expense(50.0, LocalDate.of(2026, 4, 3), Category.FOOD, "Dinner"), new Expense(20.0, LocalDate.of(2026, 4, 8), Category.TRANSPORT, "Bus"));

        Path exportedFile = exporter.exportYear(txs, 2026, outputDir);

        assertTrue(Files.exists(exportedFile));
        assertEquals(outputDir.resolve("2026.csv"), exportedFile);

        List<String> lines = Files.readAllLines(exportedFile);
        assertEquals(3, lines.size());
        assertEquals(CsvParser.getHeader(), lines.get(0));
    }

    @Test
    void exportMonthlyGroupsTransactionsByYearMonth() {
        CsvExporter exporter = new CsvExporter();
        Path outputDir = tempDir.resolve("monthly");

        List<Transaction> txs = List.of(new Expense(15.0, LocalDate.of(2026, 2, 14), Category.FOOD, "Feb item"),
                new Income(900.0, LocalDate.of(2026, 3, 1), Category.SALARY, "Mar item"));

        List<Path> createdFiles = exporter.exportMonthly(txs, outputDir);

        assertEquals(2, createdFiles.size());
        assertTrue(createdFiles.contains(outputDir.resolve("2026-02.csv")));
        assertTrue(createdFiles.contains(outputDir.resolve("2026-03.csv")));
    }

    @Test
    void exportYearWithNoMatchesCreatesHeaderOnlyFile() throws Exception {
        CsvExporter exporter = new CsvExporter();
        Path outputDir = tempDir.resolve("exports");

        List<Transaction> txs = List.of(
                new Expense(50.0, LocalDate.of(2026, 4, 3), Category.FOOD, "Dinner")
        );

        Path exportedFile = exporter.exportYear(txs, 2099, outputDir);

        List<String> lines = Files.readAllLines(exportedFile);
        assertEquals(1, lines.size());
        assertEquals(CsvParser.getHeader(), lines.get(0));
    }

    @Test
    void exportWithNullArgumentsThrowsIllegalArgumentException() {
        CsvExporter exporter = new CsvExporter();

        assertThrows(
                IllegalArgumentException.class,
                () -> exporter.exportYear(null, 2026, tempDir)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> exporter.exportMonthly(List.of(), null)
        );
    }

}
