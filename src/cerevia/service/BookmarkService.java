
package cerevia.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import cerevia.database.DatabaseConnection;

public class BookmarkService {

    public boolean isBookmarked(
            int userId, String articleTitle, String category) {

        String sql = "SELECT bookmark_id FROM bookmarks "
                + "WHERE user_id = ? AND article_title = ? "
                + "AND (category = ? OR (category IS NULL AND ? IS NULL))";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, userId);
                ps.setString(2, articleTitle);
                ps.setString(3, category);
                ps.setString(4, category);

                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean addBookmark(
            int userId, String articleTitle, String category) {

        if (isBookmarked(userId, articleTitle, category)) {
            return true;
        }

        String sql = "INSERT INTO bookmarks "
                + "(user_id, article_title, category) VALUES (?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, userId);
                ps.setString(2, articleTitle);
                ps.setString(3, category);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean removeBookmark(
            int userId, String articleTitle, String category) {

        String sql = "DELETE FROM bookmarks "
                + "WHERE user_id = ? AND article_title = ? "
                + "AND (category = ? OR (category IS NULL AND ? IS NULL))";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, userId);
                ps.setString(2, articleTitle);
                ps.setString(3, category);
                ps.setString(4, category);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
