
package cerevia.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            System.getenv("CEREVIA_DB_URL");

    private static final String USER =
            System.getenv("CEREVIA_DB_USER");

    private static final String PASSWORD =
            System.getenv("CEREVIA_DB_PASSWORD");

    public static Connection getConnection() {

        if (URL == null || USER == null || PASSWORD == null) {
            System.out.println("Database credentials are not configured!");
            return null;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection connection =
                    DriverManager.getConnection(URL, USER, PASSWORD);

            System.out.println("Database connected successfully!");

            return connection;

        } catch (ClassNotFoundException | SQLException e) {

            System.out.println("Database connection failed!");
            e.printStackTrace();

            return null;
        }
    }
}
