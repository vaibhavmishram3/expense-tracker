package theme;

import java.awt.*;

public class AppColors {

    // ── Dark Theme ─────────────────────────────────────────────────────────────
    public static final Color DARK_BG          = new Color(17, 24, 39);
    public static final Color DARK_SURFACE      = new Color(31, 41, 55);
    public static final Color DARK_CARD         = new Color(36, 48, 66);
    public static final Color DARK_BORDER       = new Color(55, 65, 81);
    public static final Color DARK_TEXT         = new Color(243, 244, 246);
    public static final Color DARK_SUBTEXT      = new Color(156, 163, 175);
    public static final Color DARK_HIGHLIGHT    = new Color(99, 102, 241);   // indigo-500
    public static final Color DARK_SUCCESS      = new Color(16, 185, 129);   // emerald-500
    public static final Color DARK_WARNING      = new Color(245, 158, 11);   // amber-500
    public static final Color DARK_DANGER       = new Color(239, 68, 68);    // red-500
    public static final Color DARK_INPUT_BG     = new Color(55, 65, 81);
    public static final Color DARK_HOVER        = new Color(49, 59, 78);

    // ── Light Theme ────────────────────────────────────────────────────────────
    public static final Color LIGHT_BG          = new Color(249, 250, 251);
    public static final Color LIGHT_SURFACE      = Color.WHITE;
    public static final Color LIGHT_CARD         = new Color(243, 244, 246);
    public static final Color LIGHT_BORDER       = new Color(209, 213, 219);
    public static final Color LIGHT_TEXT         = new Color(17, 24, 39);
    public static final Color LIGHT_SUBTEXT      = new Color(107, 114, 128);
    public static final Color LIGHT_HIGHLIGHT    = new Color(79, 70, 229);
    public static final Color LIGHT_SUCCESS      = new Color(5, 150, 105);
    public static final Color LIGHT_WARNING      = new Color(217, 119, 6);
    public static final Color LIGHT_DANGER       = new Color(220, 38, 38);
    public static final Color LIGHT_INPUT_BG     = Color.WHITE;
    public static final Color LIGHT_HOVER        = new Color(238, 240, 255);

    // ── Category colours ───────────────────────────────────────────────────────
    public static final Color CAT_FOOD          = new Color(249, 115, 22);
    public static final Color CAT_TRANSPORT     = new Color(59,  130, 246);
    public static final Color CAT_ENTERTAINMENT = new Color(168, 85,  247);
    public static final Color CAT_HEALTH        = new Color(239, 68,  68);
    public static final Color CAT_SHOPPING      = new Color(236, 72,  153);
    public static final Color CAT_UTILITIES     = new Color(20,  184, 166);
    public static final Color CAT_EDUCATION     = new Color(16,  185, 129);
    public static final Color CAT_TRAVEL        = new Color(14,  165, 233);
    public static final Color CAT_RENT          = new Color(245, 158, 11);
    public static final Color CAT_OTHER         = new Color(107, 114, 128);

    public static Color getCategoryColor(model.Expense.Category cat) {
        switch (cat) {
            case FOOD:          return CAT_FOOD;
            case TRANSPORT:     return CAT_TRANSPORT;
            case ENTERTAINMENT: return CAT_ENTERTAINMENT;
            case HEALTH:        return CAT_HEALTH;
            case SHOPPING:      return CAT_SHOPPING;
            case UTILITIES:     return CAT_UTILITIES;
            case EDUCATION:     return CAT_EDUCATION;
            case TRAVEL:        return CAT_TRAVEL;
            case RENT:          return CAT_RENT;
            default:            return CAT_OTHER;
        }
    }
}