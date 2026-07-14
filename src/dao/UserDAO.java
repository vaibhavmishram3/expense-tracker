package dao;

import model.User;
import utils.FileManager;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class UserDAO {

    private final String filePath = FileManager.USERS_FILE;

    // ── Load all users ────────────────────────────────────────────────────────
    public List<User> getAll() {
        return FileManager.readLines(filePath).stream()
                .map(User::fromFileString)
                .filter(u -> u != null)
                .collect(Collectors.toList());
    }

    // ── Save a new user ───────────────────────────────────────────────────────
    public boolean save(User user) {
        if (findByUsername(user.getUsername()).isPresent()) {
            return false; // username already taken
        }
        return FileManager.appendLine(filePath, user.toFileString());
    }

    // ── Update user record ────────────────────────────────────────────────────
    public boolean update(User user) {
        return FileManager.updateLine(filePath, user.getId(), user.toFileString());
    }

    // ── Delete user ───────────────────────────────────────────────────────────
    public boolean delete(String userId) {
        return FileManager.deleteLine(filePath, userId);
    }

    // ── Find user by ID ───────────────────────────────────────────────────────
    public Optional<User> findById(String id) {
        return getAll().stream()
                .filter(u -> u.getId().equals(id))
                .findFirst();
    }

    // ── Find user by username ─────────────────────────────────────────────────
    public Optional<User> findByUsername(String username) {
        return getAll().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst();
    }

    // ── Authenticate user (returns user if credentials match) ─────────────────
    public Optional<User> authenticate(String username, String password) {
        return findByUsername(username)
                .filter(u -> u.checkPassword(password));
    }

    // ── Check if username exists ──────────────────────────────────────────────
    public boolean usernameExists(String username) {
        return findByUsername(username).isPresent();
    }

    // ── Check if email is taken ───────────────────────────────────────────────
    public boolean emailExists(String email) {
        return getAll().stream()
                .anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
    }

    // ── Update theme preference ───────────────────────────────────────────────
    public boolean updateTheme(String userId, String theme) {
        Optional<User> opt = findById(userId);
        if (opt.isEmpty()) return false;
        User u = opt.get();
        u.setTheme(theme);
        return update(u);
    }

    // ── Update currency preference ────────────────────────────────────────────
    public boolean updateCurrency(String userId, String currency) {
        Optional<User> opt = findById(userId);
        if (opt.isEmpty()) return false;
        User u = opt.get();
        u.setCurrency(currency);
        return update(u);
    }

    // ── Change password ───────────────────────────────────────────────────────
    public boolean changePassword(String userId, String oldPassword, String newPassword) {
        Optional<User> opt = findById(userId);
        if (opt.isEmpty()) return false;
        User u = opt.get();
        if (!u.checkPassword(oldPassword)) return false;
        u.setPassword(newPassword);
        return update(u);
    }

    // ── Total user count ──────────────────────────────────────────────────────
    public int getUserCount() {
        return getAll().size();
    }
}