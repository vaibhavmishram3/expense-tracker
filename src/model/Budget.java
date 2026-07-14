package model;

import java.util.UUID;

public class Budget {

    public enum Period {
        DAILY, WEEKLY, MONTHLY, YEARLY
    }

    private String id;
    private String userId;
    private Expense.Category category; // null = overall budget
    private double limitAmount;
    private Period period;
    private double spentAmount; // transient, computed at runtime
    private boolean alertEnabled;
    private int alertThresholdPercent; // e.g. 80 means alert at 80% usage

    public Budget() {
        this.id = UUID.randomUUID().toString();
        this.period = Period.MONTHLY;
        this.alertEnabled = true;
        this.alertThresholdPercent = 80;
        this.spentAmount = 0;
    }

    public Budget(String userId, Expense.Category category, double limitAmount, Period period) {
        this();
        this.userId = userId;
        this.category = category;
        this.limitAmount = limitAmount;
        this.period = period;
    }

    // Full constructor for loading from file
    public Budget(String id, String userId, String categoryStr, double limitAmount,
                  String periodStr, boolean alertEnabled, int alertThresholdPercent) {
        this.id = id;
        this.userId = userId;
        this.category = categoryStr.equals("ALL") ? null : Expense.Category.valueOf(categoryStr);
        this.limitAmount = limitAmount;
        this.period = Period.valueOf(periodStr);
        this.alertEnabled = alertEnabled;
        this.alertThresholdPercent = alertThresholdPercent;
        this.spentAmount = 0;
    }

    public String toFileString() {
        return id + "|" + userId + "|"
                + (category == null ? "ALL" : category.name()) + "|"
                + limitAmount + "|" + period.name() + "|"
                + alertEnabled + "|" + alertThresholdPercent;
    }

    public static Budget fromFileString(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 7) return null;
        try {
            return new Budget(
                    parts[0], parts[1], parts[2],
                    Double.parseDouble(parts[3]), parts[4],
                    Boolean.parseBoolean(parts[5]),
                    Integer.parseInt(parts[6])
            );
        } catch (Exception e) {
            return null;
        }
    }

    // Computed helpers
    public double getRemainingAmount() {
        return Math.max(0, limitAmount - spentAmount);
    }

    public double getUsagePercent() {
        if (limitAmount <= 0) return 0;
        return Math.min(100.0, (spentAmount / limitAmount) * 100.0);
    }

    public boolean isExceeded() {
        return spentAmount > limitAmount;
    }

    public boolean isAlertTriggered() {
        return alertEnabled && getUsagePercent() >= alertThresholdPercent;
    }

    public String getCategoryLabel() {
        return category == null ? "Overall" : category.name();
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public Expense.Category getCategory() { return category; }
    public void setCategory(Expense.Category category) { this.category = category; }

    public double getLimitAmount() { return limitAmount; }
    public void setLimitAmount(double limitAmount) { this.limitAmount = limitAmount; }

    public Period getPeriod() { return period; }
    public void setPeriod(Period period) { this.period = period; }

    public double getSpentAmount() { return spentAmount; }
    public void setSpentAmount(double spentAmount) { this.spentAmount = spentAmount; }

    public boolean isAlertEnabled() { return alertEnabled; }
    public void setAlertEnabled(boolean alertEnabled) { this.alertEnabled = alertEnabled; }

    public int getAlertThresholdPercent() { return alertThresholdPercent; }
    public void setAlertThresholdPercent(int alertThresholdPercent) {
        this.alertThresholdPercent = alertThresholdPercent;
    }

    @Override
    public String toString() {
        return String.format("Budget[%s | %s | ₹%.2f %s | %.1f%% used]",
                getCategoryLabel(), period, limitAmount, period, getUsagePercent());
    }
}