package model;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

public class User {

    private String id;
    private String username;
    private String passwordHash;
    private String email;
    private String fullName;
    private String currency;
    private String theme;
    private String createdDate;

    public User() {
        this.id = UUID.randomUUID().toString();
        this.currency = "INR";
        this.theme = "DARK";
        this.createdDate = java.time.LocalDate.now().toString();
    }

    public User(String username, String password, String email, String fullName) {
        this();
        this.username = username;
        this.passwordHash = hashPassword(password);
        this.email = email;
        this.fullName = fullName;
    }

    // Full constructor for loading from file
    public User(String id, String username, String passwordHash, String email,
                String fullName, String currency, String theme, String createdDate) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.fullName = fullName;
        this.currency = currency;
        this.theme = theme;
        this.createdDate = createdDate;
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return password; // fallback (not recommended in production)
        }
    }

    public boolean checkPassword(String password) {
        return this.passwordHash.equals(hashPassword(password));
    }

    public String toFileString() {
        return id + "|" + username + "|" + passwordHash + "|" + email
                + "|" + fullName.replace("|", "\\|") + "|" + currency + "|" + theme + "|" + createdDate;
    }

    public static User fromFileString(String line) {
        String[] parts = line.split("(?<!\\\\)\\|", -1);
        if (parts.length < 8) return null;
        try {
            return new User(
                    parts[0], parts[1], parts[2], parts[3],
                    parts[4].replace("\\|", "|"), parts[5], parts[6], parts[7]
            );
        } catch (Exception e) {
            return null;
        }
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setPassword(String password) { this.passwordHash = hashPassword(password); }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }

    public String getCreatedDate() { return createdDate; }
    public void setCreatedDate(String createdDate) { this.createdDate = createdDate; }

    public String getCurrencySymbol() {
        switch (currency) {
            case "INR": return "₹";
            case "USD": return "$";
            case "EUR": return "€";
            case "GBP": return "£";
            default:    return currency + " ";
        }
    }

    @Override
    public String toString() {
        return String.format("User[%s | %s | %s]", id.substring(0, 8), username, email);
    }
}