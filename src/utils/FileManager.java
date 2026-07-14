package utils;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {

    public static final String DATA_DIR    = "data/";
    public static final String EXPORTS_DIR = "exports/";

    public static final String EXPENSES_FILE = DATA_DIR + "expenses.txt";
    public static final String USERS_FILE    = DATA_DIR + "users.txt";
    public static final String BUDGETS_FILE  = DATA_DIR + "budgets.txt";

    static {
        ensureDirectories();
    }

    public static void ensureDirectories() {
        new File(DATA_DIR).mkdirs();
        new File(EXPORTS_DIR).mkdirs();
    }

    // ── Read all lines (skips blank lines and comments) ──────────────────────
    public static List<String> readLines(String filePath) {
        List<String> lines = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) return lines;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#")) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + filePath + " — " + e.getMessage());
        }
        return lines;
    }

    // ── Write all lines (overwrites) ─────────────────────────────────────────
    public static boolean writeLines(String filePath, List<String> lines) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath, false))) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
            return true;
        } catch (IOException e) {
            System.err.println("Error writing file: " + filePath + " — " + e.getMessage());
            return false;
        }
    }

    // ── Append a single line ──────────────────────────────────────────────────
    public static boolean appendLine(String filePath, String line) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath, true))) {
            bw.write(line);
            bw.newLine();
            return true;
        } catch (IOException e) {
            System.err.println("Error appending to file: " + filePath + " — " + e.getMessage());
            return false;
        }
    }

    // ── Delete a line matching a given ID prefix ──────────────────────────────
    public static boolean deleteLine(String filePath, String id) {
        List<String> lines = readLines(filePath);
        List<String> updated = new ArrayList<>();
        boolean found = false;
        for (String line : lines) {
            if (!line.startsWith(id)) {
                updated.add(line);
            } else {
                found = true;
            }
        }
        if (found) writeLines(filePath, updated);
        return found;
    }

    // ── Update a line matching a given ID ────────────────────────────────────
    public static boolean updateLine(String filePath, String id, String newLine) {
        List<String> lines = readLines(filePath);
        boolean found = false;
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).startsWith(id)) {
                lines.set(i, newLine);
                found = true;
                break;
            }
        }
        if (found) writeLines(filePath, lines);
        return found;
    }

    // ── Check if a file exists and is non-empty ───────────────────────────────
    public static boolean fileExists(String filePath) {
        File f = new File(filePath);
        return f.exists() && f.length() > 0;
    }

    // ── Copy a file ───────────────────────────────────────────────────────────
    public static boolean copyFile(String src, String dest) {
        try {
            Files.copy(Paths.get(src), Paths.get(dest), StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            System.err.println("Error copying file: " + e.getMessage());
            return false;
        }
    }

    // ── Write raw string to file ──────────────────────────────────────────────
    public static boolean writeString(String filePath, String content) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath, false))) {
            bw.write(content);
            return true;
        } catch (IOException e) {
            System.err.println("Error writing string to file: " + filePath + " — " + e.getMessage());
            return false;
        }
    }

    // ── Read entire file as a single string ───────────────────────────────────
    public static String readString(String filePath) {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (IOException e) {
            System.err.println("Error reading string from file: " + filePath + " — " + e.getMessage());
        }
        return sb.toString();
    }
}