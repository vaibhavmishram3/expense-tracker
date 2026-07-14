package ui;

import dao.UserDAO;
import model.User;
import theme.ThemeManager;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;

public class LoginFrame extends JFrame {

    private final UserDAO userDAO = new UserDAO();
    private JTabbedPane tabs;

    // Login tab
    private JTextField loginUserField;
    private JPasswordField loginPassField;
    private JLabel loginMsg;

    // Register tab
    private JTextField regUserField, regEmailField, regNameField;
    private JPasswordField regPassField, regPass2Field;
    private JLabel regMsg;

    public LoginFrame() {
        ThemeManager.setTheme(ThemeManager.Theme.DARK);
        ThemeManager.applyGlobalDefaults();
        initUI();
    }

    private void initUI() {
        setTitle("ExpenseTrackerProMax — Sign In");
        setSize(480, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);
        setMinimumSize(new Dimension(420, 480));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemeManager.bg());

        // ── Header ────────────────────────────────────────────────────────────
        JPanel header = new JPanel(new GridBagLayout());
        header.setBackground(ThemeManager.bg());
        header.setBorder(BorderFactory.createEmptyBorder(28, 0, 12, 0));
        JLabel title = new JLabel("\uD83D\uDCB0 ExpenseTrackerProMax");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ThemeManager.highlight());
        JLabel sub = new JLabel("Track smarter, spend wiser");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(ThemeManager.subtext());
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 0; gc.insets = new Insets(0,0,4,0);
        header.add(title, gc); gc.gridy = 1; header.add(sub, gc);

        // ── Tabs ──────────────────────────────────────────────────────────────
        tabs = new JTabbedPane();
        tabs.setBackground(ThemeManager.surface());
        tabs.setForeground(ThemeManager.text());
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.addTab("  Sign In  ", buildLoginPanel());
        tabs.addTab("  Register  ", buildRegisterPanel());

        root.add(header, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
        setVisible(true);
    }

    // ── Login panel ───────────────────────────────────────────────────────────
    private JPanel buildLoginPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(ThemeManager.surface());
        p.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 0, 6, 0);
        gc.gridx = 0; gc.weightx = 1;

        loginUserField = ThemeManager.createTextField();
        loginPassField = ThemeManager.createPasswordField();
        loginMsg = new JLabel(" ");
        loginMsg.setForeground(ThemeManager.danger());
        loginMsg.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        JButton loginBtn = ThemeManager.createPrimaryButton("Sign In");
        loginBtn.setPreferredSize(new Dimension(0, 42));

        gc.gridy = 0; p.add(label("Username"), gc);
        gc.gridy = 1; p.add(loginUserField, gc);
        gc.gridy = 2; p.add(label("Password"), gc);
        gc.gridy = 3; p.add(loginPassField, gc);
        gc.gridy = 4; p.add(loginMsg, gc);
        gc.gridy = 5; gc.insets = new Insets(12, 0, 6, 0);
        p.add(loginBtn, gc);

        loginBtn.addActionListener(e -> doLogin());
        loginPassField.addActionListener(e -> doLogin());
        return p;
    }

    private void doLogin() {
        String user = loginUserField.getText().trim();
        String pass = new String(loginPassField.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            loginMsg.setText("Please fill in all fields."); return;
        }
        Optional<User> result = userDAO.authenticate(user, pass);
        if (result.isEmpty()) {
            loginMsg.setText("Invalid username or password.");
            loginPassField.setText("");
        } else {
            openDashboard(result.get());
        }
    }

    // ── Register panel ────────────────────────────────────────────────────────
    private JPanel buildRegisterPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(ThemeManager.surface());
        p.setBorder(BorderFactory.createEmptyBorder(16, 40, 16, 40));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(5, 0, 5, 0);
        gc.gridx = 0; gc.weightx = 1;

        regNameField  = ThemeManager.createTextField();
        regUserField  = ThemeManager.createTextField();
        regEmailField = ThemeManager.createTextField();
        regPassField  = ThemeManager.createPasswordField();
        regPass2Field = ThemeManager.createPasswordField();
        regMsg = new JLabel(" ");
        regMsg.setForeground(ThemeManager.danger());
        regMsg.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        JButton regBtn = ThemeManager.createSuccessButton("Create Account");
        regBtn.setPreferredSize(new Dimension(0, 42));

        gc.gridy = 0; p.add(label("Full Name"), gc);
        gc.gridy = 1; p.add(regNameField, gc);
        gc.gridy = 2; p.add(label("Username"), gc);
        gc.gridy = 3; p.add(regUserField, gc);
        gc.gridy = 4; p.add(label("Email"), gc);
        gc.gridy = 5; p.add(regEmailField, gc);
        gc.gridy = 6; p.add(label("Password"), gc);
        gc.gridy = 7; p.add(regPassField, gc);
        gc.gridy = 8; p.add(label("Confirm Password"), gc);
        gc.gridy = 9; p.add(regPass2Field, gc);
        gc.gridy = 10; p.add(regMsg, gc);
        gc.gridy = 11; gc.insets = new Insets(10, 0, 6, 0);
        p.add(regBtn, gc);

        regBtn.addActionListener(e -> doRegister());
        return p;
    }

    private void doRegister() {
        String name  = regNameField.getText().trim();
        String user  = regUserField.getText().trim();
        String email = regEmailField.getText().trim();
        String pass  = new String(regPassField.getPassword());
        String pass2 = new String(regPass2Field.getPassword());

        if (name.isEmpty() || user.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            regMsg.setText("All fields are required."); return;
        }
        if (!pass.equals(pass2)) {
            regMsg.setText("Passwords do not match."); return;
        }
        if (pass.length() < 6) {
            regMsg.setText("Password must be at least 6 characters."); return;
        }
        if (userDAO.usernameExists(user)) {
            regMsg.setText("Username already taken."); return;
        }
        if (userDAO.emailExists(email)) {
            regMsg.setText("Email already registered."); return;
        }
        User newUser = new User(user, pass, email, name);
        if (userDAO.save(newUser)) {
            regMsg.setForeground(ThemeManager.success());
            regMsg.setText("Account created! You can now sign in.");
            tabs.setSelectedIndex(0);
            loginUserField.setText(user);
        } else {
            regMsg.setText("Registration failed. Please try again.");
        }
    }

    private void openDashboard(User user) {
        dispose();
        SwingUtilities.invokeLater(() -> new Dashboard(user));
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(ThemeManager.subtext());
        return l;
    }

    // Inner alias so we can reference Theme.DARK before ThemeManager is imported
    private enum Theme { DARK }
}