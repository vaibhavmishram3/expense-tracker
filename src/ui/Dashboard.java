package ui;

import model.Expense;

import dao.BudgetDAO;
import dao.ExpenseDAO;
import model.Budget;
import model.User;
import theme.ThemeManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;

public class Dashboard extends JFrame {

    private final User user;
    private final ExpenseDAO expenseDAO = new ExpenseDAO();
    private final BudgetDAO budgetDAO = new BudgetDAO();

    private JPanel contentArea;
    private CardLayout cardLayout;
    private JLabel pageTitle;

    private StatisticsPanel statisticsPanel;
    private HistoryPanel historyPanel;
    private BudgetPanel budgetPanel;
    private SettingsPanel settingsPanel;

    private static final String PAGE_DASHBOARD = "DASHBOARD";
    private static final String PAGE_ADD = "ADD";
    private static final String PAGE_HISTORY = "HISTORY";
    private static final String PAGE_STATS = "STATISTICS";
    private static final String PAGE_BUDGET = "BUDGET";
    private static final String PAGE_SETTINGS = "SETTINGS";

    public Dashboard(User user) {
        this.user = user;
        ThemeManager.setTheme(user.getTheme());
        ThemeManager.applyGlobalDefaults();
        initUI();
        checkBudgetAlerts();
    }

    private void initUI() {
        setTitle("ExpenseTrackerProMax — " + user.getFullName());
        setSize(1100, 680);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 580));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemeManager.bg());

        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildMain(), BorderLayout.CENTER);

        setContentPane(root);
        setVisible(true);
        navigate(PAGE_DASHBOARD);
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(ThemeManager.surface());
        side.setPreferredSize(new Dimension(210, 0));
        side.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, ThemeManager.border()));

        // Logo
        JLabel logo = new JLabel(" \uD83D\uDCB0 ExpenseTracker");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        logo.setForeground(ThemeManager.highlight());
        logo.setBorder(BorderFactory.createEmptyBorder(20, 16, 4, 0));
        logo.setAlignmentX(LEFT_ALIGNMENT);

        JLabel logoSub = new JLabel("  ProMax Edition");
        logoSub.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        logoSub.setForeground(ThemeManager.subtext());
        logoSub.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 0));
        logoSub.setAlignmentX(LEFT_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setForeground(ThemeManager.border());
        sep.setBackground(ThemeManager.border());
        sep.setMaximumSize(new Dimension(210, 1));
        sep.setAlignmentX(LEFT_ALIGNMENT);

        side.add(logo);
        side.add(logoSub);
        side.add(sep);
        side.add(Box.createVerticalStrut(8));

        // Nav items
        side.add(navButton("[~] Dashboard", PAGE_DASHBOARD));
        side.add(navButton("[+] Add Expense", PAGE_ADD));
        side.add(navButton("[=] History", PAGE_HISTORY));
        side.add(navButton("[^] Statistics", PAGE_STATS));
        side.add(navButton("[$] Budget", PAGE_BUDGET));
        side.add(navButton("[*] Settings", PAGE_SETTINGS));

        JSeparator sep2 = new JSeparator();
        sep2.setForeground(ThemeManager.border());
        sep2.setBackground(ThemeManager.border());
        sep2.setMaximumSize(new Dimension(210, 1));
        sep2.setAlignmentX(LEFT_ALIGNMENT);
        side.add(sep2);
        side.add(navButton("\u2699\uFE0F  Settings", PAGE_SETTINGS));

        // User badge
        JPanel badge = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        badge.setBackground(ThemeManager.surface());
        badge.setMaximumSize(new Dimension(210, 56));
        badge.setAlignmentX(LEFT_ALIGNMENT);
        JLabel avatar = new JLabel(user.getUsername().substring(0, 1).toUpperCase());
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        avatar.setForeground(Color.WHITE);
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        avatar.setPreferredSize(new Dimension(32, 32));
        avatar.setOpaque(true);
        avatar.setBackground(ThemeManager.highlight());
        JLabel uname = new JLabel(user.getUsername());
        uname.setFont(new Font("Segoe UI", Font.BOLD, 12));
        uname.setForeground(ThemeManager.text());
        badge.add(avatar);
        badge.add(uname);
        side.add(badge);

        return side;
    }

    private JButton navButton(String label, String page) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(ThemeManager.text());
        btn.setBackground(ThemeManager.surface());
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(210, 42));
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(ThemeManager.hover());
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(ThemeManager.surface());
            }
        });
        btn.addActionListener(e -> navigate(page));
        return btn;
    }

    // ── Main area ─────────────────────────────────────────────────────────────
    private JPanel buildMain() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(ThemeManager.bg());

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(ThemeManager.surface());
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeManager.border()),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)));
        pageTitle = new JLabel("Dashboard");
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        pageTitle.setForeground(ThemeManager.text());
        topBar.add(pageTitle, BorderLayout.WEST);

        JButton logoutBtn = ThemeManager.createGhostButton("Sign Out");
        logoutBtn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(LoginFrame::new);
        });
        topBar.add(logoutBtn, BorderLayout.EAST);

        // Card layout content
        cardLayout = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(ThemeManager.bg());

        statisticsPanel = new StatisticsPanel(user, expenseDAO);
        historyPanel = new HistoryPanel(user, expenseDAO, this);
        budgetPanel = new BudgetPanel(user, expenseDAO, budgetDAO);
        settingsPanel = new SettingsPanel(user, this);

        contentArea.add(buildDashboardPage(), PAGE_DASHBOARD);
        contentArea.add(new AddExpensePanel(user, expenseDAO, this), PAGE_ADD);
        contentArea.add(historyPanel, PAGE_HISTORY);
        contentArea.add(statisticsPanel, PAGE_STATS);
        contentArea.add(budgetPanel, PAGE_BUDGET);
        contentArea.add(settingsPanel, PAGE_SETTINGS);

        main.add(topBar, BorderLayout.NORTH);
        main.add(contentArea, BorderLayout.CENTER);
        return main;
    }

    // ── Dashboard home page ───────────────────────────────────────────────────
    private JPanel buildDashboardPage() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setBackground(ThemeManager.bg());
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        String sym = user.getCurrencySymbol();
        double todayTotal = expenseDAO.getTodayTotal(user.getId());
        double monthTotal = expenseDAO.getCurrentMonthTotal(user.getId());
        double avgDaily = expenseDAO.getAverageDailySpending(user.getId());
        int totalTx = expenseDAO.getAllByUser(user.getId()).size();

        // ── Summary cards ─────────────────────────────────────────────────────
        JPanel cards = new JPanel(new GridLayout(1, 4, 14, 0));
        cards.setBackground(ThemeManager.bg());
        cards.add(summaryCard("\uD83D\uDCCA Today", sym + String.format("%.2f", todayTotal), ThemeManager.highlight()));
        cards.add(summaryCard("\uD83D\uDCC5 This Month", sym + String.format("%.2f", monthTotal),
                ThemeManager.success()));
        cards.add(summaryCard("\uD83D\uDCC6 Daily Avg", sym + String.format("%.2f", avgDaily), ThemeManager.warning()));
        cards.add(summaryCard("\uD83D\uDCDD Total Tx", String.valueOf(totalTx), ThemeManager.subtext()));
        cards.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateSummaryCardColumns(cards);
            }
        });
        SwingUtilities.invokeLater(() -> updateSummaryCardColumns(cards));

        // ── Recent expenses ───────────────────────────────────────────────────
        JPanel recent = new JPanel(new BorderLayout(0, 10));
        recent.setBackground(ThemeManager.bg());
        JLabel rl = ThemeManager.createLabel("Recent Expenses", Font.BOLD, 15);
        recent.add(rl, BorderLayout.NORTH);

        String[] cols = { "Date", "Category", "Description", "Amount", "Payment" };
        java.util.List<model.Expense> top = expenseDAO.getAllByUser(user.getId());
        int rows = Math.min(8, top.size());
        Object[][] data = new Object[rows][5];
        for (int i = 0; i < rows; i++) {
            model.Expense e = top.get(i);
            data[i] = new Object[] { e.getDate(), e.getCategory(), e.getDescription(),
                    sym + String.format("%.2f", e.getAmount()), e.getPaymentMethod() };
        }
        JTable table = buildTable(data, cols);
        recent.add(ThemeManager.scrollPane(table), BorderLayout.CENTER);

        p.add(cards, BorderLayout.NORTH);
        p.add(recent, BorderLayout.CENTER);
        return p;
    }

    private void updateSummaryCardColumns(JPanel cards) {
        if (!(cards.getLayout() instanceof GridLayout layout)) {
            return;
        }
        int width = cards.getWidth();
        int columns = width < 650 ? 1 : width < 950 ? 2 : 4;
        if (layout.getColumns() != columns) {
            layout.setColumns(columns);
            cards.revalidate();
            cards.repaint();
        }
    }

    private JPanel summaryCard(String label, String value, Color accent) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(ThemeManager.card());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent, 1),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(ThemeManager.subtext());
        card.add(lbl, gc);
        gc.gridy = 1;
        gc.insets = new Insets(6, 0, 0, 0);
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 20));
        val.setForeground(accent);
        card.add(val, gc);
        return card;
    }

    private JTable buildTable(Object[][] data, String[] cols) {
        JTable t = new JTable(data, cols) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        t.setBackground(ThemeManager.surface());
        t.setForeground(ThemeManager.text());
        t.setGridColor(ThemeManager.border());
        t.setRowHeight(28);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.getTableHeader().setBackground(ThemeManager.card());
        t.getTableHeader().setForeground(ThemeManager.text());
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.setSelectionBackground(ThemeManager.hover());
        t.setSelectionForeground(ThemeManager.text());
        return t;
    }

    // ── Navigation ────────────────────────────────────────────────────────────
    public void navigate(String page) {
        cardLayout.show(contentArea, page);
        switch (page) {
            case PAGE_DASHBOARD -> {
                pageTitle.setText("Dashboard");
                refreshDashboard();
            }
            case PAGE_ADD -> pageTitle.setText("Add Expense");
            case PAGE_HISTORY -> {
                pageTitle.setText("Expense History");
                historyPanel.refresh();
            }
            case PAGE_STATS -> {
                pageTitle.setText("Statistics");
                statisticsPanel.refresh();
            }
            case PAGE_BUDGET -> {
                pageTitle.setText("Budget Manager");
                budgetPanel.refresh();
            }
            case PAGE_SETTINGS -> pageTitle.setText("Settings");
        }
    }

    private void refreshDashboard() {
        // Replace dashboard page with fresh data
        Component old = null;
        for (Component c : contentArea.getComponents()) {
            if (c.getName() != null && c.getName().equals(PAGE_DASHBOARD)) {
                old = c;
                break;
            }
        }
        if (old != null)
            contentArea.remove(old);
        JPanel fresh = buildDashboardPage();
        fresh.setName(PAGE_DASHBOARD);
        contentArea.add(fresh, PAGE_DASHBOARD);
        cardLayout.show(contentArea, PAGE_DASHBOARD);
    }

    public void refreshAll() {
        historyPanel.refresh();
        statisticsPanel.refresh();
        budgetPanel.refresh();
    }

    // ── Budget alerts ─────────────────────────────────────────────────────────
    private void checkBudgetAlerts() {
        // Populate spent amounts
        var catTotals = expenseDAO.getMonthlyCategoryTotals(user.getId());
        double monthTotal = expenseDAO.getCurrentMonthTotal(user.getId());
        List<Budget> budgets = budgetDAO.getAllByUser(user.getId());
        for (Budget b : budgets) {
            if (b.getCategory() == null) {
                b.setSpentAmount(monthTotal);
            } else {
                b.setSpentAmount(catTotals.getOrDefault(b.getCategory(), 0.0));
            }
        }
        List<Budget> alerts = budgets.stream().filter(Budget::isAlertTriggered).toList();
        if (!alerts.isEmpty()) {
            StringBuilder msg = new StringBuilder("⚠️ Budget Alert!\n\n");
            for (Budget b : alerts) {
                msg.append(String.format("• %s: %.1f%% used (₹%.2f / ₹%.2f)\n",
                        b.getCategoryLabel(), b.getUsagePercent(),
                        b.getSpentAmount(), b.getLimitAmount()));
            }
            JOptionPane.showMessageDialog(this, msg.toString(), "Budget Warning",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    public User getUser() {
        return user;
    }

    // Allow re-applying theme from settings
    public void applyTheme() {
        ThemeManager.setTheme(user.getTheme());
        ThemeManager.applyGlobalDefaults();
        SwingUtilities.updateComponentTreeUI(this);
    }
}