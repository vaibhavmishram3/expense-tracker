package utils;

import model.Expense;
import model.User;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CSVExporter {

    private static final String EXPORT_PATH = FileManager.EXPORTS_DIR + "expenses.csv";

    // ── Export expenses to CSV ────────────────────────────────────────────────
    public static String export(List<Expense> expenses, User user) {
        String filePath = FileManager.EXPORTS_DIR + "expenses_"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
                + ".csv";

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            // Header
            bw.write("ID,Date,Category,Description,Amount (" + user.getCurrencySymbol()
                    + "),Payment Method,Notes");
            bw.newLine();

            // Rows
            for (Expense e : expenses) {
                bw.write(String.join(",",
                        escapeCsv(e.getId()),
                        escapeCsv(e.getDate().format(Expense.DATE_FORMATTER)),
                        escapeCsv(e.getCategory().name()),
                        escapeCsv(e.getDescription()),
                        String.format("%.2f", e.getAmount()),
                        escapeCsv(e.getPaymentMethod()),
                        escapeCsv(e.getNotes() == null ? "" : e.getNotes())
                ));
                bw.newLine();
            }

            // Summary footer
            bw.newLine();
            bw.write(",,,,,,");
            bw.newLine();
            bw.write("Total,,,," + String.format("%.2f", expenses.stream()
                    .mapToDouble(Expense::getAmount).sum()) + ",,");
            bw.newLine();
            bw.write("Exported:,,,,"
                    + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + ",,");
            bw.newLine();

            System.out.println("CSV exported to: " + filePath);
            return filePath;

        } catch (IOException e) {
            System.err.println("CSV export failed: " + e.getMessage());
            return null;
        }
    }

    // ── Export to default fixed path ──────────────────────────────────────────
    public static String exportToDefault(List<Expense> expenses, User user) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(EXPORT_PATH))) {
            bw.write("ID,Date,Category,Description,Amount,Payment Method,Notes");
            bw.newLine();
            for (Expense e : expenses) {
                bw.write(String.join(",",
                        escapeCsv(e.getId()),
                        escapeCsv(e.getDate().format(Expense.DATE_FORMATTER)),
                        escapeCsv(e.getCategory().name()),
                        escapeCsv(e.getDescription()),
                        String.format("%.2f", e.getAmount()),
                        escapeCsv(e.getPaymentMethod()),
                        escapeCsv(e.getNotes() == null ? "" : e.getNotes())
                ));
                bw.newLine();
            }
            return EXPORT_PATH;
        } catch (IOException e) {
            System.err.println("CSV export failed: " + e.getMessage());
            return null;
        }
    }

    // ── Escape a value for CSV (wrap in quotes if it contains commas/quotes) ──
    private static String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}