package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Expense {

    public enum Category {
        FOOD, TRANSPORT, ENTERTAINMENT, HEALTH, SHOPPING,
        UTILITIES, EDUCATION, TRAVEL, RENT, OTHER
    }

    private String id;
    private String userId;
    private double amount;
    private Category category;
    private String description;
    private LocalDate date;
    private String paymentMethod;
    private String notes;

    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public Expense() {
        this.id = UUID.randomUUID().toString();
        this.date = LocalDate.now();
    }

    public Expense(String userId, double amount, Category category,
                   String description, LocalDate date, String paymentMethod) {
        this();
        this.userId = userId;
        this.amount = amount;
        this.category = category;
        this.description = description;
        this.date = date;
        this.paymentMethod = paymentMethod;
        this.notes = "";
    }

    // Full constructor for loading from file
    public Expense(String id, String userId, double amount, Category category,
                   String description, LocalDate date, String paymentMethod, String notes) {
        this.id = id;
        this.userId = userId;
        this.amount = amount;
        this.category = category;
        this.description = description;
        this.date = date;
        this.paymentMethod = paymentMethod;
        this.notes = notes;
    }

    // Serialize to pipe-delimited string
    public String toFileString() {
        return id + "|" + userId + "|" + amount + "|" + category.name()
                + "|" + description.replace("|", "\\|") + "|" + date.format(DATE_FORMATTER)
                + "|" + paymentMethod + "|" + (notes == null ? "" : notes.replace("|", "\\|"));
    }

    // Deserialize from pipe-delimited string
    public static Expense fromFileString(String line) {
        String[] parts = line.split("(?<!\\\\)\\|", -1);
        if (parts.length < 8) return null;
        try {
            return new Expense(
                    parts[0],
                    parts[1],
                    Double.parseDouble(parts[2]),
                    Category.valueOf(parts[3]),
                    parts[4].replace("\\|", "|"),
                    LocalDate.parse(parts[5], DATE_FORMATTER),
                    parts[6],
                    parts[7].replace("\\|", "|")
            );
        } catch (Exception e) {
            return null;
        }
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public String toString() {
        return String.format("Expense[%s | %s | ₹%.2f | %s | %s]",
                id.substring(0, 8), category, amount, description, date);
    }
}