package ui;

import dao.ExpenseDAO;
import model.Expense;
import model.User;
import theme.ThemeManager;
import utils.ChartGenerator;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Map;

public class StatisticsPanel extends JPanel {

    private final User user;
    private final ExpenseDAO expenseDAO;

    private JPanel chartArea;

    public StatisticsPanel(User user, ExpenseDAO expenseDAO) {
        this.user = user;
        this.expenseDAO = expenseDAO;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 12));
        setBackground(ThemeManager.bg());
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // ── Toolbar ───────────────────────────────────────────────────────────
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setBackground(ThemeManager.bg());

        JButton pie   = ThemeManager.createPrimaryButton("\uD83C\uDF67 Category Breakdown");
        JButton bar   = ThemeManager.createGhostButton("\uD83D\uDCCA Daily Spending (30d)");
        JButton line  = ThemeManager.createGhostButton("\uD83D\uDCC8 Monthly Trend (6m)");
        JButton save  = ThemeManager.createGhostButton("\uD83D\uDCBE Save Chart");

        pie.addActionListener(e  -> showPieChart());
        bar.addActionListener(e  -> showBarChart());
        line.addActionListener(e -> showLineChart());
        save.addActionListener(e -> saveCurrentChart());

        toolbar.add(pie);
        toolbar.add(bar);
        toolbar.add(line);
        toolbar.add(Box.createHorizontalStrut(16));
        toolbar.add(save);

        // ── Summary row ───────────────────────────────────────────────────────
        JPanel summaryRow = new JPanel(new GridLayout(1, 4, 12, 0));
        summaryRow.setBackground(ThemeManager.bg());
        summaryRow.setPreferredSize(new Dimension(0, 72));

        String sym = user.getCurrencySymbol();
        double monthTotal = expenseDAO.getCurrentMonthTotal(user.getId());
        double todayTotal = expenseDAO.getTodayTotal(user.getId());
        double avgDaily   = expenseDAO.getAverageDailySpending(user.getId());
        Map<Expense.Category, Double> catTotals = expenseDAO.getMonthlyCategoryTotals(user.getId());
        Expense.Category topCat = catTotals.entrySet().stream()
                .filter(e -> e.getValue() > 0)
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey).orElse(null);

        summaryRow.add(statCard("This Month",   sym + String.format("%.2f", monthTotal), ThemeManager.highlight()));
        summaryRow.add(statCard("Today",         sym + String.format("%.2f", todayTotal),  ThemeManager.success()));
        summaryRow.add(statCard("Daily Avg",     sym + String.format("%.2f", avgDaily),    ThemeManager.warning()));
        summaryRow.add(statCard("Top Category",  topCat != null ? topCat.name() : "N/A",   ThemeManager.danger()));

        // ── Chart display ─────────────────────────────────────────────────────
        chartArea = new JPanel(new BorderLayout());
        chartArea.setBackground(ThemeManager.card());
        chartArea.setBorder(BorderFactory.createLineBorder(ThemeManager.border(), 1));

        JLabel placeholder = new JLabel("Select a chart type above", SwingConstants.CENTER);
        placeholder.setForeground(ThemeManager.subtext());
        placeholder.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        chartArea.add(placeholder, BorderLayout.CENTER);

        add(toolbar,    BorderLayout.NORTH);
        add(summaryRow, BorderLayout.SOUTH);
        add(chartArea,  BorderLayout.CENTER);
    }

    public void refresh() {
        // Re-render whatever was last shown
        showPieChart();
    }

    private BufferedImage lastChart = null;

    private void showPieChart() {
        Map<Expense.Category, Double> data = expenseDAO.getMonthlyCategoryTotals(user.getId());
        lastChart = ChartGenerator.generatePieChart(data, "Monthly Spending by Category");
        displayChart(lastChart);
    }

    private void showBarChart() {
        Map<java.time.LocalDate, Double> data = expenseDAO.getDailyTotals(user.getId(), 30);
        lastChart = ChartGenerator.generateBarChart(data, "Daily Spending — Last 30 Days", user.getCurrencySymbol());
        displayChart(lastChart);
    }

    private void showLineChart() {
        Map<String, Double> data = expenseDAO.getMonthlyTotals(user.getId(), 6);
        lastChart = ChartGenerator.generateLineChart(data, "Monthly Spending Trend", user.getCurrencySymbol());
        displayChart(lastChart);
    }

    private void displayChart(BufferedImage img) {
        chartArea.removeAll();
        if (img == null) return;
        JLabel imgLabel = new JLabel(new ImageIcon(img.getScaledInstance(
                Math.min(img.getWidth(), chartArea.getWidth() > 0 ? chartArea.getWidth() - 20 : img.getWidth()),
                -1, Image.SCALE_SMOOTH)));
        imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        chartArea.add(imgLabel, BorderLayout.CENTER);
        chartArea.revalidate();
        chartArea.repaint();
    }

    private void saveCurrentChart() {
        if (lastChart == null) {
            JOptionPane.showMessageDialog(this, "No chart to save. Please select a chart first.",
                    "No Chart", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String path = ChartGenerator.saveChart(lastChart, "chart_" + System.currentTimeMillis());
        if (path != null) {
            JOptionPane.showMessageDialog(this, "Chart saved to:\n" + path,
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private JPanel statCard(String label, String value, Color accent) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(ThemeManager.card());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent, 1),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lbl.setForeground(ThemeManager.subtext());
        card.add(lbl, gc);
        gc.gridy = 1; gc.insets = new Insets(4, 0, 0, 0);
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 16));
        val.setForeground(accent);
        card.add(val, gc);
        return card;
    }
}