package ui;

import dao.ExpenseDAO;
import model.Expense;
import model.User;
import theme.ThemeManager;
import utils.CSVExporter;
import utils.PDFExporter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class HistoryPanel extends JPanel {

    private final User user;
    private final ExpenseDAO expenseDAO;
    private final Dashboard dashboard;

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> categoryFilter;
    private JComboBox<String> periodFilter;
    private JLabel totalLabel;
    private List<Expense> currentExpenses;

    private static final String[] COLS = {"#", "Date", "Category", "Description", "Amount", "Payment", "Notes"};

    public HistoryPanel(User user, ExpenseDAO expenseDAO, Dashboard dashboard) {
        this.user = user;
        this.expenseDAO = expenseDAO;
        this.dashboard  = dashboard;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 8));
        setBackground(ThemeManager.bg());
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // ── Top filter bar ────────────────────────────────────────────────────
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterBar.setBackground(ThemeManager.bg());

        searchField = ThemeManager.createTextField();
        searchField.setPreferredSize(new Dimension(200, 32));
        searchField.putClientProperty("JTextField.placeholderText", "Search...");
        searchField.addActionListener(e -> applyFilters());

        String[] cats = new String[Expense.Category.values().length + 1];
        cats[0] = "All Categories";
        for (int i = 0; i < Expense.Category.values().length; i++) cats[i+1] = Expense.Category.values()[i].name();
        categoryFilter = ThemeManager.createComboBox(cats);
        categoryFilter.setPreferredSize(new Dimension(150, 32));
        categoryFilter.addActionListener(e -> applyFilters());

        periodFilter = ThemeManager.createComboBox(new String[]{"All Time", "Today", "This Week", "This Month", "This Year"});
        periodFilter.setPreferredSize(new Dimension(130, 32));
        periodFilter.addActionListener(e -> applyFilters());

        JButton searchBtn = ThemeManager.createPrimaryButton("Search");
        JButton exportCsv = ThemeManager.createGhostButton("Export CSV");
        JButton exportPdf = ThemeManager.createGhostButton("Export Report");

        searchBtn.addActionListener(e -> applyFilters());
        exportCsv.addActionListener(e -> doExportCsv());
        exportPdf.addActionListener(e -> doExportPdf());

        filterBar.add(new JLabel("🔍"));
        filterBar.add(searchField);
        filterBar.add(categoryFilter);
        filterBar.add(periodFilter);
        filterBar.add(searchBtn);
        filterBar.add(Box.createHorizontalStrut(20));
        filterBar.add(exportCsv);
        filterBar.add(exportPdf);

        // ── Table ─────────────────────────────────────────────────────────────
        tableModel = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setBackground(ThemeManager.surface());
        table.setForeground(ThemeManager.text());
        table.setGridColor(ThemeManager.border());
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.getTableHeader().setBackground(ThemeManager.card());
        table.getTableHeader().setForeground(ThemeManager.text());
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setSelectionBackground(ThemeManager.hover());
        table.setSelectionForeground(ThemeManager.text());
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        table.getColumnModel().getColumn(3).setPreferredWidth(200);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);
        table.getColumnModel().getColumn(6).setPreferredWidth(130);

        // ── Action buttons ────────────────────────────────────────────────────
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionBar.setBackground(ThemeManager.bg());
        totalLabel = new JLabel("Total: " + user.getCurrencySymbol() + "0.00");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        totalLabel.setForeground(ThemeManager.highlight());

        JButton editBtn   = ThemeManager.createGhostButton("✏ Edit");
        JButton deleteBtn = ThemeManager.createDangerButton("🗑 Delete");

        editBtn.addActionListener(e -> doEdit());
        deleteBtn.addActionListener(e -> doDelete());

        actionBar.add(totalLabel);
        actionBar.add(Box.createHorizontalStrut(20));
        actionBar.add(editBtn);
        actionBar.add(deleteBtn);

        add(filterBar, BorderLayout.NORTH);
        add(ThemeManager.scrollPane(table), BorderLayout.CENTER);
        add(actionBar, BorderLayout.SOUTH);

        refresh();
    }

    public void refresh() {
        applyFilters();
    }

    private void applyFilters() {
        String keyword = searchField.getText().trim().toLowerCase();
        String catSel  = (String) categoryFilter.getSelectedItem();
        String period  = (String) periodFilter.getSelectedItem();

        List<Expense> all = expenseDAO.getAllByUser(user.getId());

        // Period filter
        LocalDate now = LocalDate.now();
        all = switch (period) {
            case "Today"      -> all.stream().filter(e -> e.getDate().equals(now)).toList();
            case "This Week"  -> all.stream().filter(e -> !e.getDate().isBefore(now.minusDays(now.getDayOfWeek().getValue()-1))).toList();
            case "This Month" -> all.stream().filter(e -> e.getDate().getMonth() == now.getMonth() && e.getDate().getYear() == now.getYear()).toList();
            case "This Year"  -> all.stream().filter(e -> e.getDate().getYear() == now.getYear()).toList();
            default           -> all;
        };

        // Category filter
        if (!"All Categories".equals(catSel)) {
            Expense.Category cat = Expense.Category.valueOf(catSel);
            all = all.stream().filter(e -> e.getCategory() == cat).toList();
        }

        // Keyword filter
        if (!keyword.isEmpty()) {
            all = all.stream().filter(e ->
                    e.getDescription().toLowerCase().contains(keyword) ||
                    (e.getNotes() != null && e.getNotes().toLowerCase().contains(keyword))
            ).toList();
        }

        currentExpenses = all;
        populateTable(all);
    }

    private void populateTable(List<Expense> expenses) {
        tableModel.setRowCount(0);
        String sym = user.getCurrencySymbol();
        double total = 0;
        int n = 1;
        for (Expense e : expenses) {
            tableModel.addRow(new Object[]{
                    n++, e.getDate(), e.getCategory().name(), e.getDescription(),
                    sym + String.format("%.2f", e.getAmount()),
                    e.getPaymentMethod(),
                    e.getNotes() == null ? "" : e.getNotes()
            });
            total += e.getAmount();
        }
        totalLabel.setText(String.format("Total (%d items): %s%.2f", expenses.size(), sym, total));
    }

    private void doEdit() {
        int row = table.getSelectedRow();
        if (row < 0) { showInfo("Please select an expense to edit."); return; }
        Expense e = currentExpenses.get(row);
        dashboard.navigate("ADD");
        // Find the AddExpensePanel and load the expense
        for (Component c : ((JPanel)((BorderLayout)dashboard.getContentPane().getLayout())
                .getLayoutComponent(BorderLayout.CENTER)).getComponents()) {
            // Navigate already switched panel; we need to reach the panel
        }
        // Use a simpler approach via Dashboard
        // loadExpenseForEdit(e);
    }

    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) { showInfo("Please select an expense to delete."); return; }
        Expense e = currentExpenses.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete this expense?\n" + e.getDescription() + " — " + user.getCurrencySymbol() + e.getAmount(),
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (expenseDAO.delete(e.getId())) {
                dashboard.refreshAll();
                refresh();
            }
        }
    }

    private void doExportCsv() {
        if (currentExpenses == null || currentExpenses.isEmpty()) {
            showInfo("No expenses to export."); return;
        }
        String path = CSVExporter.export(currentExpenses, user);
        if (path != null) {
            JOptionPane.showMessageDialog(this, "CSV exported to:\n" + path, "Export Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void doExportPdf() {
        if (currentExpenses == null || currentExpenses.isEmpty()) {
            showInfo("No expenses to export."); return;
        }
        String path = PDFExporter.export(currentExpenses, user);
        if (path != null) {
            JOptionPane.showMessageDialog(this, "Report exported to:\n" + path, "Export Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}