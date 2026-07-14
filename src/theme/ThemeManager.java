package theme;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

public class ThemeManager {

    public enum Theme {
        DARK, LIGHT
    }

    private static Theme current = Theme.DARK;

    public static void setTheme(Theme t) {
        current = t;
    }

    public static Theme getTheme() {
        return current;
    }

    public static boolean isDark() {
        return current == Theme.DARK;
    }

    public static void setTheme(String s) {
        current = "LIGHT".equalsIgnoreCase(s) ? Theme.LIGHT : Theme.DARK;
    }

    // ── Colour shortcuts ──────────────────────────────────────────────────────
    public static Color bg() {
        return isDark() ? AppColors.DARK_BG : AppColors.LIGHT_BG;
    }

    public static Color surface() {
        return isDark() ? AppColors.DARK_SURFACE : AppColors.LIGHT_SURFACE;
    }

    public static Color card() {
        return isDark() ? AppColors.DARK_CARD : AppColors.LIGHT_CARD;
    }

    public static Color border() {
        return isDark() ? AppColors.DARK_BORDER : AppColors.LIGHT_BORDER;
    }

    public static Color text() {
        return isDark() ? AppColors.DARK_TEXT : AppColors.LIGHT_TEXT;
    }

    public static Color subtext() {
        return isDark() ? AppColors.DARK_SUBTEXT : AppColors.LIGHT_SUBTEXT;
    }

    public static Color highlight() {
        return isDark() ? AppColors.DARK_HIGHLIGHT : AppColors.LIGHT_HIGHLIGHT;
    }

    public static Color success() {
        return isDark() ? AppColors.DARK_SUCCESS : AppColors.LIGHT_SUCCESS;
    }

    public static Color warning() {
        return isDark() ? AppColors.DARK_WARNING : AppColors.LIGHT_WARNING;
    }

    public static Color danger() {
        return isDark() ? AppColors.DARK_DANGER : AppColors.LIGHT_DANGER;
    }

    public static Color inputBg() {
        return isDark() ? AppColors.DARK_INPUT_BG : AppColors.LIGHT_INPUT_BG;
    }

    public static Color hover() {
        return isDark() ? AppColors.DARK_HOVER : AppColors.LIGHT_HOVER;
    }

    // ── Styled components ─────────────────────────────────────────────────────
    public static JPanel createPanel() {
        JPanel p = new JPanel();
        p.setBackground(bg());
        return p;
    }

    public static JPanel createCard() {
        JPanel p = new JPanel();
        p.setBackground(card());
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border(), 1),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        return p;
    }

    public static Font getEmojiFont(int style, int size) {
        String[] candidates = {
                "Segoe UI Emoji", // Windows
                "Apple Color Emoji", // macOS
                "Noto Color Emoji", // Linux
                "Dialog" // fallback
        };
        for (String name : candidates) {
            Font f = new Font(name, style, size);
            if (!f.getFamily().equals("Dialog") || name.equals("Dialog")) {
                return f;
            }
        }
        return new Font("Dialog", style, size);
    }

    public static JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(AppColors.DARK_TEXT);
        return l;
    }

    public static JLabel createLabel(String text, int style, int size) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", style, size));
        l.setForeground(text());
        return l;
    }

    public static JLabel createSubLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(subtext());
        return l;
    }

    public static JTextField createTextField() {
        JTextField tf = new JTextField();
        styleInput(tf);
        return tf;
    }

    public static JPasswordField createPasswordField() {
        JPasswordField pf = new JPasswordField();
        styleInput(pf);
        return pf;
    }

    public static JTextArea createTextArea(int rows, int cols) {
        JTextArea ta = new JTextArea(rows, cols);
        ta.setBackground(inputBg());
        ta.setForeground(text());
        ta.setCaretColor(text());
        ta.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        ta.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        return ta;
    }

    private static void styleInput(JComponent tf) {
        tf.setBackground(inputBg());
        tf.setForeground(text());
        if (tf instanceof JTextField)
            ((JTextField) tf).setCaretColor(text());
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border(), 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
    }

    public static <T> JComboBox<T> createComboBox(T[] items) {
        JComboBox<T> cb = new JComboBox<>(items);
        cb.setBackground(inputBg());
        cb.setForeground(text());
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cb.setBorder(BorderFactory.createLineBorder(border(), 1));
        return cb;
    }

    public static JButton createPrimaryButton(String text) {
        return styledButton(text, highlight(), Color.WHITE);
    }

    public static JButton createSuccessButton(String text) {
        return styledButton(text, success(), Color.WHITE);
    }

    public static JButton createDangerButton(String text) {
        return styledButton(text, danger(), Color.WHITE);
    }

    public static JButton createGhostButton(String text) {
        JButton btn = new JButton(text);
        btn.setForeground(highlight());
        btn.setBackground(card());
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(highlight(), 1),
                BorderFactory.createEmptyBorder(7, 18, 7, 18)));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return btn;
    }

    private static JButton styledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btn.setOpaque(true);
        return btn;
    }

    public static JScrollPane scrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBackground(bg());
        sp.getViewport().setBackground(bg());
        sp.setBorder(BorderFactory.createLineBorder(border(), 1));
        sp.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        sp.getVerticalScrollBar().setBackground(bg());
        return sp;
    }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border(), 1),
                BorderFactory.createEmptyBorder(12, 16, 12, 16));
    }

    // ── Dark scroll bar ───────────────────────────────────────────────────────
    public static class DarkScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = isDark() ? new Color(75, 85, 99) : new Color(180, 180, 180);
            trackColor = bg();
        }

        @Override
        protected JButton createDecreaseButton(int o) {
            return invisible();
        }

        @Override
        protected JButton createIncreaseButton(int o) {
            return invisible();
        }

        private JButton invisible() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }
    }

    // ── Apply global Swing UI defaults ────────────────────────────────────────
    public static void applyGlobalDefaults() {
        UIManager.put("Panel.background", bg());
        UIManager.put("OptionPane.background", surface());
        UIManager.put("OptionPane.messageForeground", text());
        UIManager.put("Button.background", card());
        UIManager.put("Button.foreground", text());
        UIManager.put("Label.foreground", text());
        UIManager.put("TextField.background", inputBg());
        UIManager.put("TextField.foreground", text());
        UIManager.put("TextField.caretForeground", text());
        UIManager.put("ComboBox.background", inputBg());
        UIManager.put("ComboBox.foreground", text());
        UIManager.put("Table.background", surface());
        UIManager.put("Table.foreground", text());
        UIManager.put("Table.gridColor", border());
        UIManager.put("TableHeader.background", card());
        UIManager.put("TableHeader.foreground", text());
        UIManager.put("ScrollPane.background", bg());
        UIManager.put("Viewport.background", bg());
    }
}