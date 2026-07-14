package utils;

import model.Expense;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.*;

public class ChartGenerator {

    private static final int W = 700, H = 420;

    private static final Color[] PALETTE = {
        new Color(99,102,241),  new Color(16,185,129),  new Color(245,158,11),
        new Color(239,68,68),   new Color(59,130,246),  new Color(168,85,247),
        new Color(236,72,153),  new Color(34,197,94),   new Color(251,146,60),
        new Color(20,184,166)
    };

    private static final Color BG       = new Color(17, 24, 39);
    private static final Color SURFACE  = new Color(31, 41, 55);
    private static final Color TEXT     = new Color(229, 231, 235);
    private static final Color SUBTEXT  = new Color(107, 114, 128);
    private static final Color GRID     = new Color(55, 65, 81);

    // ── Pie chart: spending by category ──────────────────────────────────────
    public static BufferedImage generatePieChart(Map<Expense.Category, Double> data, String title) {
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = setup(img);

        drawTitle(g, title);

        double total = data.values().stream().mapToDouble(Double::doubleValue).sum();
        if (total == 0) { drawNoData(g); g.dispose(); return img; }

        int cx = 260, cy = H / 2 + 10, r = 150;
        double startAngle = 0;
        int ci = 0;
        List<Map.Entry<Expense.Category, Double>> entries = new ArrayList<>(data.entrySet());
        entries.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        for (Map.Entry<Expense.Category, Double> e : entries) {
            if (e.getValue() <= 0) { ci++; continue; }
            double sweep = (e.getValue() / total) * 360.0;
            Color c = PALETTE[ci % PALETTE.length];
            g.setColor(c);
            g.fill(new Arc2D.Double(cx - r, cy - r, r * 2, r * 2, startAngle, sweep, Arc2D.PIE));
            startAngle += sweep;
            ci++;
        }

        // Centre hole (donut)
        g.setColor(BG);
        g.fillOval(cx - 75, cy - 75, 150, 150);
        g.setColor(TEXT);
        g.setFont(new Font("SansSerif", Font.BOLD, 12));
        drawCentered(g, "Total", cx, cy - 8);
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        drawCentered(g, String.format("%.0f", total), cx, cy + 10);

        // Legend
        int lx = 460, ly = 80;
        ci = 0;
        for (Map.Entry<Expense.Category, Double> e : entries) {
            if (e.getValue() <= 0) { ci++; continue; }
            Color c = PALETTE[ci % PALETTE.length];
            g.setColor(c);
            g.fillRoundRect(lx, ly + ci * 26, 14, 14, 4, 4);
            g.setColor(TEXT);
            g.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g.drawString(e.getKey().name() + "  " + String.format("%.1f%%", e.getValue() / total * 100),
                    lx + 20, ly + ci * 26 + 11);
            ci++;
            if (ci > 9) break;
        }
        g.dispose();
        return img;
    }

    // ── Bar chart: daily spending ─────────────────────────────────────────────
    public static BufferedImage generateBarChart(Map<LocalDate, Double> data, String title, String currSym) {
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = setup(img);
        drawTitle(g, title);

        List<Map.Entry<LocalDate, Double>> entries = new ArrayList<>(data.entrySet());
        entries.sort(Comparator.comparing(Map.Entry::getKey));

        int padL = 70, padR = 30, padT = 60, padB = 60;
        int chartW = W - padL - padR;
        int chartH = H - padT - padB;

        double maxVal = entries.stream().mapToDouble(Map.Entry::getValue).max().orElse(1);
        if (maxVal == 0) maxVal = 1;

        // Grid lines
        g.setColor(GRID);
        for (int i = 0; i <= 5; i++) {
            int y = padT + chartH - (int)(chartH * i / 5.0);
            g.drawLine(padL, y, padL + chartW, y);
            g.setColor(SUBTEXT);
            g.setFont(new Font("SansSerif", Font.PLAIN, 9));
            g.drawString(currSym + String.format("%.0f", maxVal * i / 5), 4, y + 4);
            g.setColor(GRID);
        }

        // Bars
        int n = entries.size();
        int barW = Math.max(4, (chartW - 10) / Math.max(n, 1) - 4);
        for (int i = 0; i < n; i++) {
            double val = entries.get(i).getValue();
            int barH = (int)(chartH * val / maxVal);
            int bx = padL + (chartW * i / n) + (chartW / n - barW) / 2;
            int by = padT + chartH - barH;

            // Bar gradient
            GradientPaint gp = new GradientPaint(bx, by, PALETTE[0], bx, by + barH,
                    PALETTE[0].darker());
            g.setPaint(gp);
            g.fillRoundRect(bx, by, barW, barH, 4, 4);

            // Date label
            g.setColor(SUBTEXT);
            g.setFont(new Font("SansSerif", Font.PLAIN, 8));
            String label = entries.get(i).getKey().getDayOfMonth() + "/" + entries.get(i).getKey().getMonthValue();
            g.drawString(label, bx, padT + chartH + 14);
        }

        // Axes
        g.setColor(GRID);
        g.drawLine(padL, padT, padL, padT + chartH);
        g.drawLine(padL, padT + chartH, padL + chartW, padT + chartH);

        g.dispose();
        return img;
    }

    // ── Line chart: monthly spending trend ───────────────────────────────────
    public static BufferedImage generateLineChart(Map<String, Double> data, String title, String currSym) {
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = setup(img);
        drawTitle(g, title);

        List<Map.Entry<String, Double>> entries = new ArrayList<>(data.entrySet());

        int padL = 80, padR = 30, padT = 60, padB = 60;
        int chartW = W - padL - padR;
        int chartH = H - padT - padB;
        double maxVal = entries.stream().mapToDouble(Map.Entry::getValue).max().orElse(1);
        if (maxVal == 0) maxVal = 1;

        // Grid
        g.setColor(GRID);
        for (int i = 0; i <= 5; i++) {
            int y = padT + chartH - (int)(chartH * i / 5.0);
            g.drawLine(padL, y, padL + chartW, y);
            g.setColor(SUBTEXT);
            g.setFont(new Font("SansSerif", Font.PLAIN, 9));
            g.drawString(currSym + String.format("%.0f", maxVal * i / 5), 4, y + 4);
            g.setColor(GRID);
        }

        int n = entries.size();
        int[] xs = new int[n], ys = new int[n];
        for (int i = 0; i < n; i++) {
            xs[i] = padL + (n <= 1 ? chartW / 2 : chartW * i / (n - 1));
            ys[i] = padT + chartH - (int)(chartH * entries.get(i).getValue() / maxVal);
        }

        // Filled area under line
        if (n > 1) {
            int[] polyX = new int[n + 2], polyY = new int[n + 2];
            System.arraycopy(xs, 0, polyX, 0, n);
            System.arraycopy(ys, 0, polyY, 0, n);
            polyX[n] = xs[n - 1]; polyY[n] = padT + chartH;
            polyX[n + 1] = xs[0];  polyY[n + 1] = padT + chartH;
            g.setColor(new Color(99, 102, 241, 50));
            g.fillPolygon(polyX, polyY, n + 2);
        }

        // Line
        g.setColor(PALETTE[0]);
        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 1; i < n; i++) g.drawLine(xs[i - 1], ys[i - 1], xs[i], ys[i]);

        // Points + labels
        for (int i = 0; i < n; i++) {
            g.setColor(PALETTE[0]);
            g.fillOval(xs[i] - 5, ys[i] - 5, 10, 10);
            g.setColor(TEXT);
            g.setFont(new Font("SansSerif", Font.PLAIN, 9));
            g.drawString(entries.get(i).getKey(), xs[i] - 14, padT + chartH + 16);
        }

        g.setColor(GRID);
        g.setStroke(new BasicStroke(1));
        g.drawLine(padL, padT, padL, padT + chartH);
        g.drawLine(padL, padT + chartH, padL + chartW, padT + chartH);

        g.dispose();
        return img;
    }

    // ── Save chart image to file ──────────────────────────────────────────────
    public static String saveChart(BufferedImage img, String name) {
        String path = FileManager.EXPORTS_DIR + name + ".png";
        try {
            ImageIO.write(img, "PNG", new File(path));
            return path;
        } catch (IOException e) {
            System.err.println("Failed to save chart: " + e.getMessage());
            return null;
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private static Graphics2D setup(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(BG);
        g.fillRoundRect(0, 0, W, H, 16, 16);
        return g;
    }

    private static void drawTitle(Graphics2D g, String title) {
        g.setColor(TEXT);
        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        drawCentered(g, title, W / 2, 36);
    }

    private static void drawCentered(Graphics2D g, String text, int cx, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, cx - fm.stringWidth(text) / 2, y);
    }

    private static void drawNoData(Graphics2D g) {
        g.setColor(SUBTEXT);
        g.setFont(new Font("SansSerif", Font.ITALIC, 16));
        drawCentered(g, "No data available", W / 2, H / 2);
    }
}