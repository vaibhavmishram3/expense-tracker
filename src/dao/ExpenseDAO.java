package dao;

import model.Expense;
import model.Expense.Category;
import utils.FileManager;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class ExpenseDAO {

    private final String filePath = FileManager.EXPENSES_FILE;

    // ── Load all expenses for a user ─────────────────────────────────────────
    public List<Expense> getAllByUser(String userId) {
        return FileManager.readLines(filePath).stream()
                .map(Expense::fromFileString)
                .filter(e -> e != null && e.getUserId().equals(userId))
                .sorted(Comparator.comparing(Expense::getDate).reversed())
                .collect(Collectors.toList());
    }

    // ── Save a new expense ───────────────────────────────────────────────────
    public boolean save(Expense expense) {
        return FileManager.appendLine(filePath, expense.toFileString());
    }

    // ── Update an existing expense ───────────────────────────────────────────
    public boolean update(Expense expense) {
        return FileManager.updateLine(filePath, expense.getId(), expense.toFileString());
    }

    // ── Delete an expense by ID ──────────────────────────────────────────────
    public boolean delete(String expenseId) {
        return FileManager.deleteLine(filePath, expenseId);
    }

    // ── Find a single expense by ID ──────────────────────────────────────────
    public Optional<Expense> findById(String id) {
        return FileManager.readLines(filePath).stream()
                .map(Expense::fromFileString)
                .filter(e -> e != null && e.getId().equals(id))
                .findFirst();
    }

    // ── Filter by date range ─────────────────────────────────────────────────
    public List<Expense> getByDateRange(String userId, LocalDate from, LocalDate to) {
        return getAllByUser(userId).stream()
                .filter(e -> !e.getDate().isBefore(from) && !e.getDate().isAfter(to))
                .collect(Collectors.toList());
    }

    // ── Filter by category ───────────────────────────────────────────────────
    public List<Expense> getByCategory(String userId, Category category) {
        return getAllByUser(userId).stream()
                .filter(e -> e.getCategory() == category)
                .collect(Collectors.toList());
    }

    // ── Total spent in a date range ──────────────────────────────────────────
    public double getTotalInRange(String userId, LocalDate from, LocalDate to) {
        return getByDateRange(userId, from, to).stream()
                .mapToDouble(Expense::getAmount)
                .sum();
    }

    // ── Total spent in current month ─────────────────────────────────────────
    public double getCurrentMonthTotal(String userId) {
        LocalDate now = LocalDate.now();
        LocalDate start = now.withDayOfMonth(1);
        LocalDate end = now.withDayOfMonth(now.lengthOfMonth());
        return getTotalInRange(userId, start, end);
    }

    // ── Total spent today ────────────────────────────────────────────────────
    public double getTodayTotal(String userId) {
        LocalDate today = LocalDate.now();
        return getTotalInRange(userId, today, today);
    }

    // ── Spending per category this month ─────────────────────────────────────
    public Map<Category, Double> getMonthlyCategoryTotals(String userId) {
        LocalDate now = LocalDate.now();
        LocalDate start = now.withDayOfMonth(1);
        LocalDate end = now.withDayOfMonth(now.lengthOfMonth());
        Map<Category, Double> result = new LinkedHashMap<>();
        for (Category c : Category.values()) result.put(c, 0.0);
        getByDateRange(userId, start, end)
                .forEach(e -> result.merge(e.getCategory(), e.getAmount(), Double::sum));
        return result;
    }

    // ── Daily totals for the last N days ─────────────────────────────────────
    public Map<LocalDate, Double> getDailyTotals(String userId, int days) {
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(days - 1);
        Map<LocalDate, Double> result = new TreeMap<>();
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) result.put(d, 0.0);
        getByDateRange(userId, from, to)
                .forEach(e -> result.merge(e.getDate(), e.getAmount(), Double::sum));
        return result;
    }

    // ── Monthly totals for the last N months ─────────────────────────────────
    public Map<String, Double> getMonthlyTotals(String userId, int months) {
        LocalDate now = LocalDate.now();
        Map<String, Double> result = new LinkedHashMap<>();
        for (int i = months - 1; i >= 0; i--) {
            LocalDate month = now.minusMonths(i);
            String key = month.getYear() + "-" + String.format("%02d", month.getMonthValue());
            LocalDate start = month.withDayOfMonth(1);
            LocalDate end = month.withDayOfMonth(month.lengthOfMonth());
            result.put(key, getTotalInRange(userId, start, end));
        }
        return result;
    }

    // ── Search by keyword in description/notes ────────────────────────────────
    public List<Expense> search(String userId, String keyword) {
        String kw = keyword.toLowerCase();
        return getAllByUser(userId).stream()
                .filter(e -> e.getDescription().toLowerCase().contains(kw)
                        || (e.getNotes() != null && e.getNotes().toLowerCase().contains(kw)))
                .collect(Collectors.toList());
    }

    // ── Top N most expensive expenses ────────────────────────────────────────
    public List<Expense> getTopExpenses(String userId, int n) {
        return getAllByUser(userId).stream()
                .sorted(Comparator.comparingDouble(Expense::getAmount).reversed())
                .limit(n)
                .collect(Collectors.toList());
    }

    // ── Count of expenses per category this month ────────────────────────────
    public Map<Category, Long> getMonthlyCategoryCounts(String userId) {
        LocalDate now = LocalDate.now();
        LocalDate start = now.withDayOfMonth(1);
        LocalDate end = now.withDayOfMonth(now.lengthOfMonth());
        return getByDateRange(userId, start, end).stream()
                .collect(Collectors.groupingBy(Expense::getCategory, Collectors.counting()));
    }

    // ── Average daily spending for a given month ──────────────────────────────
    public double getAverageDailySpending(String userId) {
        LocalDate now = LocalDate.now();
        LocalDate start = now.withDayOfMonth(1);
        double total = getTotalInRange(userId, start, now);
        long days = now.getDayOfMonth();
        return days > 0 ? total / days : 0;
    }
}