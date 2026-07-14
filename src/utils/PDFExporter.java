package utils;

import model.Expense;
import model.User;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Generates a simple HTML-based "PDF" report (saved as .html with print-to-PDF note).
 * For a real PDF, integrate iText or Apache PDFBox. This keeps the project dependency-free.
 */
public class PDFExporter {

    private static final String EXPORT_PATH = FileManager.EXPORTS_DIR + "report.html";

    public static String export(List<Expense> expenses, User user) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filePath = FileManager.EXPORTS_DIR + "report_" + timestamp + ".html";
        return writeReport(expenses, user, filePath);
    }

    public static String exportToDefault(List<Expense> expenses, User user) {
        return writeReport(expenses, user, EXPORT_PATH);
    }

    private static String writeReport(List<Expense> expenses, User user, String filePath) {
        String sym = user.getCurrencySymbol();
        double total = expenses.stream().mapToDouble(Expense::getAmount).sum();
        String generated = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

        // Category breakdown
        Map<String, Double> catTotals = expenses.stream()
                .collect(Collectors.groupingBy(e -> e.getCategory().name(),
                        Collectors.summingDouble(Expense::getAmount)));

        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head><meta charset='UTF-8'>");
        sb.append("<title>Expense Report — ").append(user.getFullName()).append("</title>");
        sb.append("<style>");
        sb.append("body{font-family:Arial,sans-serif;margin:32px;color:#222;background:#fff;}");
        sb.append("h1{color:#4f46e5;} h2{color:#374151;border-bottom:1px solid #e5e7eb;padding-bottom:6px;}");
        sb.append("table{width:100%;border-collapse:collapse;margin-bottom:24px;}");
        sb.append("th{background:#4f46e5;color:#fff;padding:8px 12px;text-align:left;}");
        sb.append("td{padding:7px 12px;border-bottom:1px solid #e5e7eb;}");
        sb.append("tr:nth-child(even){background:#f9fafb;}");
        sb.append(".summary{display:flex;gap:24px;margin-bottom:24px;}");
        sb.append(".card{background:#f3f4f6;border-radius:8px;padding:16px 24px;min-width:160px;}");
        sb.append(".card .label{font-size:12px;color:#6b7280;} .card .value{font-size:22px;font-weight:bold;color:#4f46e5;}");
        sb.append(".footer{margin-top:32px;font-size:11px;color:#9ca3af;}");
        sb.append("@media print{body{margin:16px;}}");
        sb.append("</style></head><body>");

        sb.append("<h1>&#128200; Expense Report</h1>");
        sb.append("<p><strong>User:</strong> ").append(esc(user.getFullName()))
          .append(" (@").append(esc(user.getUsername())).append(")</p>");
        sb.append("<p><strong>Generated:</strong> ").append(generated).append("</p>");

        // Summary cards
        sb.append("<div class='summary'>");
        sb.append(card("Total Expenses", sym + String.format("%.2f", total)));
        sb.append(card("Transactions", String.valueOf(expenses.size())));
        double avg = expenses.isEmpty() ? 0 : total / expenses.size();
        sb.append(card("Avg per Expense", sym + String.format("%.2f", avg)));
        sb.append("</div>");

        // Category breakdown
        sb.append("<h2>Category Breakdown</h2>");
        sb.append("<table><tr><th>Category</th><th>Amount</th><th>% of Total</th></tr>");
        catTotals.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .forEach(e -> {
                    double pct = total > 0 ? (e.getValue() / total * 100) : 0;
                    sb.append("<tr><td>").append(esc(e.getKey())).append("</td><td>")
                      .append(sym).append(String.format("%.2f", e.getValue())).append("</td><td>")
                      .append(String.format("%.1f%%", pct)).append("</td></tr>");
                });
        sb.append("</table>");

        // Expense list
        sb.append("<h2>All Expenses</h2>");
        sb.append("<table><tr><th>#</th><th>Date</th><th>Category</th><th>Description</th><th>Amount</th><th>Method</th></tr>");
        int n = 1;
        for (Expense e : expenses) {
            sb.append("<tr><td>").append(n++).append("</td>")
              .append("<td>").append(e.getDate()).append("</td>")
              .append("<td>").append(esc(e.getCategory().name())).append("</td>")
              .append("<td>").append(esc(e.getDescription())).append("</td>")
              .append("<td>").append(sym).append(String.format("%.2f", e.getAmount())).append("</td>")
              .append("<td>").append(esc(e.getPaymentMethod())).append("</td></tr>");
        }
        sb.append("</table>");

        sb.append("<div class='footer'>Generated by ExpenseTrackerProMax &bull; ")
          .append(generated).append("</div>");
        sb.append("</body></html>");

        boolean ok = FileManager.writeString(filePath, sb.toString());
        return ok ? filePath : null;
    }

    private static String card(String label, String value) {
        return "<div class='card'><div class='label'>" + esc(label)
                + "</div><div class='value'>" + esc(value) + "</div></div>";
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}