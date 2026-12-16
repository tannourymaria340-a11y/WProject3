package application.models;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import application.db.DatabaseConnection;

/** Login accounts. Passwords are never stored: only their SHA-256 hash is. */
public class AccountsStore {

    /** Returns true if the username exists and the password matches the stored hash. */
    public static boolean authenticate(String username, String password) throws SQLException {
        String sql = "SELECT password_hash FROM accounts WHERE username = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false;               // no such user
                }
                String storedHash = rs.getString("password_hash");
                return storedHash.equalsIgnoreCase(hash(password));
            }
        }
    }

    /** Adds a new account (stores only the hash). */
    public static void createAccount(String username, String password) throws SQLException {
        String sql = "INSERT INTO accounts (username, password_hash) VALUES (?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, hash(password));
            ps.executeUpdate();
        }
    }

    /** SHA-256 of the text, as 64 hexadecimal characters. */
    public static String hash(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}