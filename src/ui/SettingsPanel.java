package ui;

import dao.UserDAO;
import model.User;
import theme.ThemeManager;

import javax.swing.*;
import java.awt.*;

public class SettingsPanel extends JPanel {

    private final User user;
    private final Dashboard dashboard;
    private final UserDAO userDAO = new UserDAO();

    private JTextField nameField, emailField;
    private JComboBox<String> currencyBox;
    private JComboBox<String> themeBox;
    private JPasswordField oldPassField, newPassField, confirmPassField;
    private JLabel profileMsg, passMsg;

    public SettingsPanel(User user, Dashboard dashboard) {
        this.user = user;
        this.dashboard = dashboard;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 0));
        setBackground(ThemeManager.bg());
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JPanel scrollContent = new JPanel();
        scrollContent.setLayout(new BoxLayout(scrollContent, BoxLayout.Y_AXIS));
        scrollContent.setBackground(ThemeManager.bg());

        scrollContent.add(buildProfileCard());
        scrollContent.add(Box.createVerticalStrut(16));
        scrollContent.add(buildPreferencesCard());
        scrollContent.add(Box.createVerticalStrut(16));
        scrollContent.add(buildPasswordCard());
        scrollContent.add(Box.createVerticalStrut(16));
        scrollContent.add(buildDangerCard());

        JScrollPane sp = ThemeManager.scrollPane(scrollContent);
        sp.setBorder(BorderFactory.createEmptyBorder());
        add(sp, BorderLayout.CENTER);
    }

    // ── Profile card ──────────────────────────────────────────────────────────
    private JPanel buildProfileCard() {
        JPanel card = card("👤  Profile Information");

        nameField  = ThemeManager.createTextField();
        nameField.setText(user.getFullName());
        emailField = ThemeManager.createTextField();
        emailField.setText(user.getEmail());

        profileMsg = msg();

        JButton saveBtn = ThemeManager.createPrimaryButton("Save Profile");
        saveBtn.addActionListener(e -> saveProfile());

        addRow(card, "Full Name",  nameField);
        addRow(card, "Email",      emailField);
        addLabeledRow(card, "Username", user.getUsername() + "  (cannot be changed)");
        card.add(profileMsg);
        card.add(Box.createVerticalStrut(8));
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        row.setBackground(ThemeManager.card());
        row.add(saveBtn);
        card.add(row);
        return card;
    }

    private void saveProfile() {
        String name  = nameField.getText().trim();
        String email = emailField.getText().trim();
        if (name.isEmpty() || email.isEmpty()) {
            setMsg(profileMsg, "Name and email cannot be empty.", false); return;
        }
        user.setFullName(name);
        user.setEmail(email);
        if (userDAO.update(user)) {
            setMsg(profileMsg, "Profile updated! ✓", true);
        } else {
            setMsg(profileMsg, "Failed to update profile.", false);
        }
    }

    // ── Preferences card ──────────────────────────────────────────────────────
    private JPanel buildPreferencesCard() {
        JPanel card = card("⚙️  Preferences");

        currencyBox = ThemeManager.createComboBox(new String[]{"INR", "USD", "EUR", "GBP"});
        currencyBox.setSelectedItem(user.getCurrency());

        themeBox = ThemeManager.createComboBox(new String[]{"DARK", "LIGHT"});
        themeBox.setSelectedItem(user.getTheme());

        JButton applyBtn = ThemeManager.createPrimaryButton("Apply Preferences");
        applyBtn.addActionListener(e -> applyPreferences());

        addRow(card, "Currency",    currencyBox);
        addRow(card, "App Theme",   themeBox);
        card.add(Box.createVerticalStrut(10));
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        row.setBackground(ThemeManager.card());
        row.add(applyBtn);
        card.add(row);
        return card;
    }

    private void applyPreferences() {
        user.setCurrency((String) currencyBox.getSelectedItem());
        user.setTheme((String) themeBox.getSelectedItem());
        userDAO.update(user);
        ThemeManager.setTheme(user.getTheme());
        dashboard.applyTheme();
        JOptionPane.showMessageDialog(this, "Preferences applied! Some changes take full effect on restart.",
                "Preferences Saved", JOptionPane.INFORMATION_MESSAGE);
    }

    // ── Password card ─────────────────────────────────────────────────────────
    private JPanel buildPasswordCard() {
        JPanel card = card("\uD83D\uDD12  Change Password");

        oldPassField     = ThemeManager.createPasswordField();
        newPassField     = ThemeManager.createPasswordField();
        confirmPassField = ThemeManager.createPasswordField();
        passMsg = msg();

        JButton changeBtn = ThemeManager.createPrimaryButton("Change Password");
        changeBtn.addActionListener(e -> changePassword());

        addRow(card, "Current Password",  oldPassField);
        addRow(card, "New Password",       newPassField);
        addRow(card, "Confirm New Password", confirmPassField);
        card.add(passMsg);
        card.add(Box.createVerticalStrut(8));
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        row.setBackground(ThemeManager.card());
        row.add(changeBtn);
        card.add(row);
        return card;
    }

    private void changePassword() {
        String old  = new String(oldPassField.getPassword());
        String newP = new String(newPassField.getPassword());
        String conf = new String(confirmPassField.getPassword());
        if (old.isEmpty() || newP.isEmpty()) {
            setMsg(passMsg, "All password fields are required.", false); return;
        }
        if (!newP.equals(conf)) {
            setMsg(passMsg, "New passwords do not match.", false); return;
        }
        if (newP.length() < 6) {
            setMsg(passMsg, "New password must be at least 6 characters.", false); return;
        }
        if (userDAO.changePassword(user.getId(), old, newP)) {
            setMsg(passMsg, "Password changed successfully! ✓", true);
            oldPassField.setText(""); newPassField.setText(""); confirmPassField.setText("");
        } else {
            setMsg(passMsg, "Current password is incorrect.", false);
        }
    }

    // ── Danger zone ───────────────────────────────────────────────────────────
    private JPanel buildDangerCard() {
        JPanel card = card("\uD83D\uDEA8  Danger Zone");
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.danger(), 1),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        JLabel warn = new JLabel("These actions cannot be undone. Proceed with caution.");
        warn.setForeground(ThemeManager.warning());
        warn.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JButton deleteAccountBtn = ThemeManager.createDangerButton("Delete My Account");
        deleteAccountBtn.addActionListener(e -> deleteAccount());

        card.add(warn);
        card.add(Box.createVerticalStrut(10));
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row.setBackground(ThemeManager.card());
        row.add(deleteAccountBtn);
        card.add(row);
        return card;
    }

    private void deleteAccount() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you absolutely sure?\nThis will permanently delete your account and all expense data.",
                "Delete Account", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            userDAO.delete(user.getId());
            // In a real app, also delete expenses and budgets
            JOptionPane.showMessageDialog(this, "Account deleted. Goodbye!", "Deleted", JOptionPane.INFORMATION_MESSAGE);
            dashboard.dispose();
            SwingUtilities.invokeLater(LoginFrame::new);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private JPanel card(String title) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(ThemeManager.card());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.border(), 1),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        card.setAlignmentX(LEFT_ALIGNMENT);
        JLabel h = new JLabel(title);
        h.setFont(new Font("Segoe UI", Font.BOLD, 14));
        h.setForeground(ThemeManager.text());
        h.setAlignmentX(LEFT_ALIGNMENT);
        card.add(h);
        card.add(Box.createVerticalStrut(12));
        return card;
    }

    private void addRow(JPanel card, String label, JComponent comp) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l.setForeground(ThemeManager.subtext());
        l.setAlignmentX(LEFT_ALIGNMENT);
        comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        comp.setAlignmentX(LEFT_ALIGNMENT);
        card.add(l);
        card.add(Box.createVerticalStrut(3));
        card.add(comp);
        card.add(Box.createVerticalStrut(10));
    }

    private void addLabeledRow(JPanel card, String label, String value) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l.setForeground(ThemeManager.subtext());
        l.setAlignmentX(LEFT_ALIGNMENT);
        JLabel v = new JLabel(value);
        v.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        v.setForeground(ThemeManager.text());
        v.setAlignmentX(LEFT_ALIGNMENT);
        card.add(l); card.add(Box.createVerticalStrut(2));
        card.add(v); card.add(Box.createVerticalStrut(10));
    }

    private JLabel msg() {
        JLabel l = new JLabel(" ");
        l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private void setMsg(JLabel lbl, String text, boolean ok) {
        lbl.setText(text);
        lbl.setForeground(ok ? ThemeManager.success() : ThemeManager.danger());
    }
}