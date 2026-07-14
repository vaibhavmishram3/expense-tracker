package dao;

import model.Budget;
import model.Expense;
import utils.FileManager;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class BudgetDAO {

    private final String filePath = FileManager.BUDGETS_FILE;

    // ── Load all budgets for a user ───────────────────────────────────────────
    public List<Budget> getAllByUser(String userId) {
        return FileManager.readLines(filePath).stream()
                .map(Budget::fromFileString)
                .filter(b -> b != null && b.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    // ── Save a new budget ─────────────────────────────────────────────────────
    public boolean save(Budget budget) {
        return FileManager.appendLine(filePath, budget.toFileString());
    }

    // ── Update an existing budget ─────────────────────────────────────────────
    public boolean update(Budget budget) {
        return FileManager.updateLine(filePath, budget.getId(), budget.toFileString());
    }

    // ── Delete a budget by ID ─────────────────────────────────────────────────
    public boolean delete(String budgetId) {
        return FileManager.deleteLine(filePath, budgetId);
    }

    // ── Find budget by ID ─────────────────────────────────────────────────────
    public Optional<Budget> findById(String id) {
        return FileManager.readLines(filePath).stream()
                .map(Budget::fromFileString)
                .filter(b -> b != null && b.getId().equals(id))
                .findFirst();
    }

    // ── Find budget for a specific category (or overall) ─────────────────────
    public Optional<Budget> findByCategory(String userId, Expense.Category category) {
        return getAllByUser(userId).stream()
                .filter(b -> b.getCategory() == category)
                .findFirst();
    }

    // ── Find overall (all-category) budget ───────────────────────────────────
    public Optional<Budget> findOverallBudget(String userId) {
        return findByCategory(userId, null);
    }

    // ── Delete budget by user + category ─────────────────────────────────────
    public boolean deleteByCategory(String userId, Expense.Category category) {
        Optional<Budget> b = findByCategory(userId, category);
        return b.map(budget -> delete(budget.getId())).orElse(false);
    }

    // ── Check if any budget is triggered (alert) ──────────────────────────────
    public List<Budget> getTriggeredAlerts(String userId) {
        return getAllByUser(userId).stream()
                .filter(Budget::isAlertTriggered)
                .collect(Collectors.toList());
    }

    // ── Check if any budget is exceeded ──────────────────────────────────────
    public List<Budget> getExceededBudgets(String userId) {
        return getAllByUser(userId).stream()
                .filter(Budget::isExceeded)
                .collect(Collectors.toList());
    }

    // ── Save or update (upsert) ───────────────────────────────────────────────
    public boolean saveOrUpdate(Budget budget) {
        Optional<Budget> existing = findById(budget.getId());
        if (existing.isPresent()) {
            return update(budget);
        } else {
            return save(budget);
        }
    }
}