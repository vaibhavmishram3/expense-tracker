package ui;

import dao.BudgetDAO;
import dao.ExpenseDAO;
import model.Budget;
import model.Expense;
import model.User;
import theme.ThemeManager;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class BudgetPanel extends JPanel {

    private final User user;
    private final ExpenseDAO expenseDAO;
    private final BudgetDAO  budgetDAO;

    private JPanel listPanel;
    private JComboBox<String> catBox;
    private JTextField limitField;
    private JComboBox<Budget.Period> periodBox;
    private JCheckBox alertCheck;
    private JTextField alertField;
    private JLabel formMsg;

    public BudgetPanel(User user, ExpenseDAO expenseDAO, BudgetDAO budgetDAO) {
        this.user = user;
        this.expenseDAO = expenseDAO;
        this.budgetDAO  = budgetDAO;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(16, 0));
        setBackground(ThemeManager.bg());
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // ── Left: existing budgets ────────────────────────────────────────────
        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(ThemeManager.bg());
        JScrollPane listScroll = ThemeManager.scrollPane(listPanel);
        listScroll.setPreferredSize(new Dimension(480, 0));

        JLabel listTitle = ThemeManager.createLabel("Active Budgets", Font.BOLD, 15);
        JPanel leftPanel = new JPanel(new BorderLayout(0, 10));
        leftPanel.setBackground(ThemeManager.bg());
        leftPanel.add(listTitle, BorderLayout.NORTH);
        leftPanel.add(listScroll, BorderLayout.CENTER);
        leftPanel.setMinimumSize(new Dimension(320, 0));

        // ── Right: add/edit form ──────────────────────────────────────────────
        JPanel form = buildForm();
        form.setMinimumSize(new Dimension(280, 0));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, form);
        splitPane.setResizeWeight(0.72);
        splitPane.setContinuousLayout(true);
        splitPane.setOneTouchExpandable(true);
        splitPane.setBorder(null);
        splitPane.setBackground(ThemeManager.bg());

        add(splitPane, BorderLayout.CENTER);

        refresh();
    }

    private JPanel buildForm() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(ThemeManager.card());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.border(), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 4, 6, 4);
        gc.gridx = 0; gc.weightx = 1;

        // Category
        String[] cats = new String[Expense.Category.values().length + 1];
        cats[0] = "ALL (Overall)";
        for (int i = 0; i < Expense.Category.values().length; i++) cats[i+1] = Expense.Category.values()[i].name();
        catBox = ThemeManager.createComboBox(cats);

        limitField = ThemeManager.createTextField();
        periodBox  = ThemeManager.createComboBox(Budget.Period.values());
        alertCheck = new JCheckBox("Alert me when budget reaches:");
        alertCheck.setBackground(ThemeManager.card());
        alertCheck.setForeground(ThemeManager.text());
        alertCheck.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        alertCheck.setSelected(true);
        alertField = ThemeManager.createTextField();
        alertField.setText("80");

        formMsg = new JLabel(" ");
        formMsg.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        JButton saveBtn = ThemeManager.createPrimaryButton("Set Budget");
        saveBtn.setPreferredSize(new Dimension(0, 38));
        saveBtn.addActionListener(e -> saveBudget());

        JLabel heading = ThemeManager.createLabel("Set Budget", Font.BOLD, 15);

        gc.gridy = 0; card.add(heading, gc);
        gc.gridy = 1; gc.insets = new Insets(12, 4, 4, 4); card.add(lbl("Category"), gc);
        gc.gridy = 2; gc.insets = new Insets(4, 4, 4, 4); card.add(catBox, gc);
        gc.gridy = 3; card.add(lbl("Limit Amount (" + user.getCurrencySymbol() + ")"), gc);
        gc.gridy = 4; card.add(limitField, gc);
        gc.gridy = 5; card.add(lbl("Period"), gc);
        gc.gridy = 6; card.add(periodBox, gc);
        gc.gridy = 7; gc.insets = new Insets(10, 4, 2, 4); card.add(alertCheck, gc);
        gc.gridy = 8; gc.insets = new Insets(2, 4, 4, 4);
        JPanel alertRow = new JPanel(new BorderLayout(6, 0));
        alertRow.setBackground(ThemeManager.card());
        alertRow.add(alertField, BorderLayout.CENTER);
        alertRow.add(new JLabel("%"), BorderLayout.EAST);
        ((JLabel)alertRow.getComponent(1)).setForeground(ThemeManager.text());
        card.add(alertRow, gc);
        gc.gridy = 9; card.add(formMsg, gc);
        gc.gridy = 10; gc.insets = new Insets(10, 4, 4, 4); card.add(saveBtn, gc);

        return card;
    }

    private void saveBudget() {
        String catSel = (String) catBox.getSelectedItem();
        String limitStr = limitField.getText().trim();
        if (limitStr.isEmpty()) {
            setMsg("Limit amount is required.", false); return;
        }
        double limit;
        try { limit = Double.parseDouble(limitStr); }
        catch (NumberFormatException e) { setMsg("Limit must be a number.", false); return; }
        if (limit <= 0) { setMsg("Limit must be greater than zero.", false); return; }

        int alertPct = 80;
        if (alertCheck.isSelected()) {
            try { alertPct = Integer.parseInt(alertField.getText().trim()); }
            catch (NumberFormatException e) { setMsg("Alert threshold must be 0-100.", false); return; }
        }

        Expense.Category cat = catSel.startsWith("ALL") ? null : Expense.Category.valueOf(catSel);
        Budget.Period period = (Budget.Period) periodBox.getSelectedItem();

        // Check for existing budget for this category
        var existing = cat == null
                ? budgetDAO.findOverallBudget(user.getId())
                : budgetDAO.findByCategory(user.getId(), cat);

        Budget budget;
        if (existing.isPresent()) {
            budget = existing.get();
            budget.setLimitAmount(limit);
            budget.setPeriod(period);
            budget.setAlertEnabled(alertCheck.isSelected());
            budget.setAlertThresholdPercent(alertPct);
            budgetDAO.update(budget);
        } else {
            budget = new Budget(user.getId(), cat, limit, period);
            budget.setAlertEnabled(alertCheck.isSelected());
            budget.setAlertThresholdPercent(alertPct);
            budgetDAO.save(budget);
        }

        setMsg("Budget saved! ✓", true);
        refresh();
    }

    public void refresh() {
        listPanel.removeAll();

        Map<Expense.Category, Double> catTotals = expenseDAO.getMonthlyCategoryTotals(user.getId());
        double monthTotal = expenseDAO.getCurrentMonthTotal(user.getId());

        List<Budget> budgets = budgetDAO.getAllByUser(user.getId());
        if (budgets.isEmpty()) {
            JLabel empty = ThemeManager.createLabel("No budgets set. Add one →", Font.ITALIC, 13);
            empty.setForeground(ThemeManager.subtext());
            empty.setBorder(BorderFactory.createEmptyBorder(16, 8, 0, 0));
            listPanel.add(empty);
        } else {
            for (Budget b : budgets) {
                double spent = b.getCategory() == null
                        ? monthTotal
                        : catTotals.getOrDefault(b.getCategory(), 0.0);
                b.setSpentAmount(spent);
                listPanel.add(buildBudgetCard(b));
                listPanel.add(Box.createVerticalStrut(10));
            }
        }

        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel buildBudgetCard(Budget b) {
        String sym = user.getCurrencySymbol();
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(ThemeManager.card());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(b.isExceeded() ? ThemeManager.danger()
                        : b.isAlertTriggered() ? ThemeManager.warning() : ThemeManager.border(), 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        // Header row
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ThemeManager.card());
        JLabel name = ThemeManager.createLabel(b.getCategoryLabel() + " (" + b.getPeriod() + ")", Font.BOLD, 13);
        JLabel amts = ThemeManager.createLabel(
                sym + String.format("%.2f", b.getSpentAmount()) + " / " + sym + String.format("%.2f", b.getLimitAmount()),
                Font.PLAIN, 12);
        amts.setForeground(b.isExceeded() ? ThemeManager.danger() : ThemeManager.text());
        header.add(name, BorderLayout.WEST);
        header.add(amts, BorderLayout.EAST);

        // Progress bar
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue((int) Math.min(100, b.getUsagePercent()));
        bar.setStringPainted(true);
        bar.setString(String.format("%.1f%%", b.getUsagePercent()));
        bar.setForeground(b.isExceeded() ? ThemeManager.danger()
                : b.isAlertTriggered() ? ThemeManager.warning() : ThemeManager.success());
        bar.setBackground(ThemeManager.border());
        bar.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        // Actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setBackground(ThemeManager.card());
        JButton del = ThemeManager.createDangerButton("Remove");
        del.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        del.addActionListener(e -> {
            if (budgetDAO.delete(b.getId())) refresh();
        });
        actions.add(del);

        card.add(header,  BorderLayout.NORTH);
        card.add(bar,     BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);

        return card;
    }

    private void setMsg(String msg, boolean ok) {
        formMsg.setText(msg);
        formMsg.setForeground(ok ? ThemeManager.success() : ThemeManager.danger());
    }

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l.setForeground(ThemeManager.subtext());
        return l;
    }
}