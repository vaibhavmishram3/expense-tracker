package ui;

import dao.ExpenseDAO;
import model.Expense;
import model.User;
import theme.ThemeManager;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class AddExpensePanel extends JPanel {

    private final User user;
    private final ExpenseDAO expenseDAO;
    private final Dashboard dashboard;

    private JTextField amountField, descField, dateField, methodField;
    private JComboBox<Expense.Category> categoryBox;
    private JTextArea notesArea;
    private JLabel statusMsg;

    private Expense editingExpense = null; // non-null when editing

    public AddExpensePanel(User user, ExpenseDAO expenseDAO, Dashboard dashboard) {
        this.user = user;
        this.expenseDAO = expenseDAO;
        this.dashboard = dashboard;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(ThemeManager.bg());
        setBorder(BorderFactory.createEmptyBorder(28, 60, 28, 60));

        // ── Form card ─────────────────────────────────────────────────────────
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(ThemeManager.card());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.border(), 1),
                BorderFactory.createEmptyBorder(24, 32, 24, 32)));

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 8, 6, 8);
        gc.weightx = 1;

        amountField   = ThemeManager.createTextField();
        descField     = ThemeManager.createTextField();
        dateField     = ThemeManager.createTextField();
        dateField.setText(LocalDate.now().toString());
        methodField   = ThemeManager.createTextField();
        methodField.setText("Cash");
        categoryBox   = ThemeManager.createComboBox(Expense.Category.values());
        notesArea     = ThemeManager.createTextArea(3, 0);

        statusMsg = new JLabel(" ");
        statusMsg.setFont(new Font("Segoe UI", Font.BOLD, 12));

        // Row 0-1: Amount | Category
        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 1; card.add(lbl("Amount (" + user.getCurrencySymbol() + ")"), gc);
        gc.gridx = 1; card.add(lbl("Category"), gc);
        gc.gridx = 0; gc.gridy = 1; card.add(amountField, gc);
        gc.gridx = 1; card.add(categoryBox, gc);

        // Row 2-3: Description | Payment Method
        gc.gridx = 0; gc.gridy = 2; card.add(lbl("Description"), gc);
        gc.gridx = 1; card.add(lbl("Payment Method"), gc);
        gc.gridx = 0; gc.gridy = 3; card.add(descField, gc);
        gc.gridx = 1; card.add(methodField, gc);

        // Row 4-5: Date (full width)
        gc.gridx = 0; gc.gridy = 4; gc.gridwidth = 2; card.add(lbl("Date (yyyy-MM-dd)"), gc);
        gc.gridy = 5; card.add(dateField, gc);

        // Row 6-7: Notes
        gc.gridy = 6; card.add(lbl("Notes (optional)"), gc);
        gc.gridy = 7; card.add(ThemeManager.scrollPane(notesArea), gc);

        // Row 8: Status
        gc.gridy = 8; card.add(statusMsg, gc);

        // Row 9: Buttons
        gc.gridy = 9; gc.insets = new Insets(14, 8, 6, 8);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setBackground(ThemeManager.card());
        JButton clearBtn = ThemeManager.createGhostButton("Clear");
        JButton saveBtn  = ThemeManager.createPrimaryButton("Save Expense");
        saveBtn.setPreferredSize(new Dimension(160, 40));
        clearBtn.addActionListener(e -> clearForm());
        saveBtn.addActionListener(e -> saveExpense());
        btnRow.add(clearBtn);
        btnRow.add(saveBtn);
        card.add(btnRow, gc);

        // Wrap card in scroll pane
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(ThemeManager.bg());
        GridBagConstraints wgc = new GridBagConstraints();
        wgc.fill = GridBagConstraints.BOTH;
        wgc.weightx = wgc.weighty = 1;
        wrapper.add(card, wgc);

        JScrollPane scroll = ThemeManager.scrollPane(wrapper);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);
    }

    private void saveExpense() {
        // Validate
        String amtStr = amountField.getText().trim();
        String desc   = descField.getText().trim();
        String dateStr = dateField.getText().trim();
        String method  = methodField.getText().trim();

        if (amtStr.isEmpty() || desc.isEmpty() || dateStr.isEmpty()) {
            setStatus("Amount, description and date are required.", false);
            return;
        }

        double amount;
        try { amount = Double.parseDouble(amtStr); }
        catch (NumberFormatException e) {
            setStatus("Amount must be a valid number.", false); return;
        }
        if (amount <= 0) {
            setStatus("Amount must be greater than zero.", false); return;
        }

        LocalDate date;
        try { date = LocalDate.parse(dateStr); }
        catch (DateTimeParseException e) {
            setStatus("Date must be in yyyy-MM-dd format.", false); return;
        }

        Expense.Category cat = (Expense.Category) categoryBox.getSelectedItem();
        String notes = notesArea.getText().trim();
        if (method.isEmpty()) method = "Cash";

        if (editingExpense != null) {
            editingExpense.setAmount(amount);
            editingExpense.setCategory(cat);
            editingExpense.setDescription(desc);
            editingExpense.setDate(date);
            editingExpense.setPaymentMethod(method);
            editingExpense.setNotes(notes);
            if (expenseDAO.update(editingExpense)) {
                setStatus("Expense updated successfully! ✓", true);
                editingExpense = null;
                dashboard.refreshAll();
            } else {
                setStatus("Failed to update expense.", false);
            }
        } else {
            Expense expense = new Expense(user.getId(), amount, cat, desc, date, method);
            expense.setNotes(notes);
            if (expenseDAO.save(expense)) {
                setStatus("Expense saved successfully! ✓", true);
                clearForm();
                dashboard.refreshAll();
            } else {
                setStatus("Failed to save expense.", false);
            }
        }
    }

    public void loadForEdit(Expense e) {
        this.editingExpense = e;
        amountField.setText(String.valueOf(e.getAmount()));
        descField.setText(e.getDescription());
        dateField.setText(e.getDate().toString());
        methodField.setText(e.getPaymentMethod());
        categoryBox.setSelectedItem(e.getCategory());
        notesArea.setText(e.getNotes() == null ? "" : e.getNotes());
        setStatus("Editing expense — make changes and click Save.", true);
    }

    private void clearForm() {
        editingExpense = null;
        amountField.setText("");
        descField.setText("");
        dateField.setText(LocalDate.now().toString());
        methodField.setText("Cash");
        notesArea.setText("");
        categoryBox.setSelectedIndex(0);
        statusMsg.setText(" ");
    }

    private void setStatus(String msg, boolean ok) {
        statusMsg.setText(msg);
        statusMsg.setForeground(ok ? ThemeManager.success() : ThemeManager.danger());
    }

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(ThemeManager.subtext());
        return l;
    }
}