
package cerevia.service;

import cerevia.database.DatabaseConnection;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class UserProfileService {

    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    public String[] getProfile(int userId) throws SQLException {

        String sql = "SELECT full_name, username FROM users WHERE user_id = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new String[]{
                            rs.getString("full_name"),
                            rs.getString("username")
                    };
                }
            }
        }

        return null;
    }

    // Update name and username together.
    public boolean updateProfile(
            int userId,
            String fullName,
            String username) throws SQLException {

        String sql = "UPDATE users SET full_name = ?, username = ? "
                   + "WHERE user_id = ?";

        try (Connection con = getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, fullName.trim());
                ps.setString(2, username.trim());
                ps.setInt(3, userId);

                int rows = ps.executeUpdate();

                con.commit();

                return rows > 0;

            } catch (SQLException ex) {
                con.rollback();
                throw ex;

            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public boolean changePassword(
            int userId,
            String currentPassword,
            String newPassword)
            throws SQLException, GeneralSecurityException {

        String storedHash = null;

        String selectSql =
                "SELECT password_hash FROM users WHERE user_id = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(selectSql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    storedHash = rs.getString("password_hash");
                }
            }
        }

        if (storedHash == null ||
                !verifyPassword(currentPassword, storedHash)) {
            return false;
        }

        String newHash = hashPassword(newPassword);

        String updateSql =
                "UPDATE users SET password_hash = ? WHERE user_id = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(updateSql)) {

            ps.setString(1, newHash);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;
        }
    }

    private Connection getConnection() throws SQLException {

        Connection con = DatabaseConnection.getConnection();

        if (con == null) {
            throw new SQLException("Database connection failed.");
        }

        return con;
    }

    private String hashPassword(String password)
            throws GeneralSecurityException {

        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                ITERATIONS,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return "PBKDF2$" + ITERATIONS + "$"
                    + Base64.getEncoder().encodeToString(salt) + "$"
                    + Base64.getEncoder().encodeToString(hash);

        } finally {
            spec.clearPassword();
        }
    }

    private boolean verifyPassword(String password, String storedHash)
            throws GeneralSecurityException {

        String[] parts = storedHash.split("\\$");

        if (parts.length != 4 || !"PBKDF2".equals(parts[0])) {
            return false;
        }

        int iterations = Integer.parseInt(parts[1]);
        byte[] salt = Base64.getDecoder().decode(parts[2]);
        byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                expectedHash.length * 8
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] actualHash = factory.generateSecret(spec).getEncoded();

            return MessageDigest.isEqual(expectedHash, actualHash);

        } finally {
            spec.clearPassword();
        }
    }
}
