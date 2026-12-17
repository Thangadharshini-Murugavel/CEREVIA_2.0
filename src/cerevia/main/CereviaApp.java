
package cerevia.main;

import javax.swing.*;

import java.awt.*;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicReference;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import cerevia.database.DatabaseConnection;
import cerevia.content.ContentHubPage;
import cerevia.ui.main.WelcomePage;
import cerevia.ui.main.DashboardPage;
import cerevia.ui.main.FocusTrainingPage;
import cerevia.ui.main.ProgressCentrePage;
import cerevia.ui.main.UserProfilePage;

public class CereviaApp {

    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    private static final AtomicReference<WelcomePage>
            welcomePageReference = new AtomicReference<>();

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            if (!testDatabaseConnection()) {
                return;
            }

            JFrame frame = new JFrame("CEREVIA 2.0");

            // APPLICATION ICON
            URL iconURL = CereviaApp.class.getResource(
                    "/images/CEREVIA_LOGO.png"
            );

            if (iconURL != null) {

                ImageIcon icon = new ImageIcon(iconURL);
                frame.setIconImage(icon.getImage());

                System.out.println(
                        "CEREVIA logo loaded successfully!"
                );

            } else {

                System.out.println(
                        "ERROR: CEREVIA logo not found!"
                );
            }

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setMinimumSize(new Dimension(900, 600));
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            frame.setLocationRelativeTo(null);

            // WELCOME PAGE
            WelcomePage welcomePage = new WelcomePage(request -> {

                if (request.type == WelcomePage.AuthType.SIGN_UP) {

                    registerUser(
                            frame,
                            request.fullName,
                            request.username,
                            request.password
                    );

                } else if (request.type == WelcomePage.AuthType.SIGN_IN) {

                    loginUser(
                            frame,
                            welcomePageReference.get(),
                            request.username,
                            request.password
                    );
                }
            });

            welcomePageReference.set(welcomePage);

            frame.setContentPane(welcomePage);
            frame.setVisible(true);
        });
    }

    // DATABASE CONNECTION TEST
    private static boolean testDatabaseConnection() {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            if (connection == null) {

                throw new SQLException(
                        "Connection returned null."
                );
            }

            System.out.println(
                    "CEREVIA 2.0 database connected successfully!"
            );

            return true;

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    null,
                    "Database connection error:\n" + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
            return false;
        }
    }

    // SIGN UP - REGISTER USER
    private static void registerUser(
            JFrame frame,
            String fullName,
            String username,
            String password) {

        String sql = "INSERT INTO users "
                + "(full_name, username, password_hash) "
                + "VALUES (?, ?, ?)";

        try {

            String hashedPassword = hashPassword(password);

            try (Connection connection =
                         DatabaseConnection.getConnection()) {

                if (connection == null) {

                    throw new SQLException(
                            "Database connection unavailable."
                    );
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(sql)) {

                    statement.setString(1, fullName);
                    statement.setString(2, username);
                    statement.setString(3, hashedPassword);

                    statement.executeUpdate();

                    JOptionPane.showMessageDialog(
                            frame,
                            "Your CEREVIA account has been created successfully!\n"
                                    + "You can now sign in.",
                            "Registration Successful",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                }
            }

        } catch (SQLException e) {

            if ("23000".equals(e.getSQLState())) {

                JOptionPane.showMessageDialog(
                        frame,
                        "This username is already registered.\n"
                                + "Please choose another username.",
                        "Username Already Exists",
                        JOptionPane.WARNING_MESSAGE
                );

            } else {

                showDatabaseError(frame, e);
            }

        } catch (GeneralSecurityException e) {

            JOptionPane.showMessageDialog(
                    frame,
                    "Unable to secure your password.",
                    "Security Error",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }

    // SIGN IN - AUTHENTICATE USER
    private static void loginUser(
            JFrame frame,
            WelcomePage welcomePage,
            String username,
            String password) {

        String sql = "SELECT user_id, full_name, username, password_hash "
                + "FROM users WHERE username = ?";

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            if (connection == null) {

                throw new SQLException(
                        "Database connection unavailable."
                );
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setString(1, username);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {

                        String storedHash =
                                result.getString("password_hash");

                        if (verifyPassword(password, storedHash)) {

                            int userId = result.getInt("user_id");

                            String fullName =
                                    result.getString("full_name");

                            String loggedInUsername =
                                    result.getString("username");

                            System.out.println(
                                    "Login successful! User ID: " + userId
                            );

                            final DashboardPage[] dashboardReference =
                                    new DashboardPage[1];

                            DashboardPage dashboard =
                                    new DashboardPage(

                                    fullName,

                                    // LOGOUT
                                    () -> {

                                        frame.setContentPane(welcomePage);
                                        frame.revalidate();
                                        frame.repaint();
                                    },

                                    // OPEN CONTENT HUB
                                    () -> {

                                        ContentHubPage contentHub =
                                                new ContentHubPage(

                                                () -> {

                                                    frame.setContentPane(
                                                            dashboardReference[0]
                                                    );

                                                    frame.revalidate();
                                                    frame.repaint();
                                                },

                                                userId
                                        );

                                        frame.setContentPane(contentHub);
                                        frame.revalidate();
                                        frame.repaint();
                                    },

                                    // OPEN FOCUS TRAINING
                                    () -> {

                                        FocusTrainingPage focusPage =
                                                new FocusTrainingPage(

                                                () -> {

                                                    frame.setContentPane(
                                                            dashboardReference[0]
                                                    );

                                                    frame.revalidate();
                                                    frame.repaint();
                                                },

                                                userId
                                        );

                                        frame.setContentPane(focusPage);
                                        frame.revalidate();
                                        frame.repaint();
                                    },

                                    // OPEN PROGRESS CENTRE
                                    () -> {

                                        ProgressCentrePage progressPage =
                                                new ProgressCentrePage(

                                                () -> {

                                                    frame.setContentPane(
                                                            dashboardReference[0]
                                                    );

                                                    frame.revalidate();
                                                    frame.repaint();
                                                },

                                                userId
                                        );

                                        frame.setContentPane(progressPage);
                                        frame.revalidate();
                                        frame.repaint();
                                    },

                                    // OPEN USER PROFILE
                                    () -> {

                                        UserProfilePage profilePage =
                                                new UserProfilePage(

                                                // BACK TO DASHBOARD
                                                () -> {

                                                    frame.setContentPane(
                                                            dashboardReference[0]
                                                    );

                                                    frame.revalidate();
                                                    frame.repaint();
                                                },

                                                userId,
                                                loggedInUsername,
                                                fullName
                                        );

                                        frame.setContentPane(profilePage);
                                        frame.revalidate();
                                        frame.repaint();
                                    }
                            );

                            dashboardReference[0] = dashboard;

                            frame.setContentPane(dashboard);
                            frame.revalidate();
                            frame.repaint();

                        } else {

                            showInvalidLogin(frame);
                        }

                    } else {

                        showInvalidLogin(frame);
                    }
                }
            }

        } catch (SQLException e) {

            showDatabaseError(frame, e);

        } catch (GeneralSecurityException e) {

            JOptionPane.showMessageDialog(
                    frame,
                    "Unable to verify your password.",
                    "Security Error",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }

    // PASSWORD HASHING
    private static String hashPassword(String password)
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
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            byte[] hash =
                    factory.generateSecret(spec).getEncoded();

            return "PBKDF2$" + ITERATIONS + "$"
                    + Base64.getEncoder().encodeToString(salt) + "$"
                    + Base64.getEncoder().encodeToString(hash);

        } finally {

            spec.clearPassword();
        }
    }

    // PASSWORD VERIFICATION
    private static boolean verifyPassword(
            String password,
            String storedHash)
            throws GeneralSecurityException {

        String[] parts = storedHash.split("\\$");

        if (parts.length != 4 ||
                !parts[0].equals("PBKDF2")) {

            return false;
        }

        int iterations = Integer.parseInt(parts[1]);

        byte[] salt =
                Base64.getDecoder().decode(parts[2]);

        byte[] expectedHash =
                Base64.getDecoder().decode(parts[3]);

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                expectedHash.length * 8
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            byte[] actualHash =
                    factory.generateSecret(spec).getEncoded();

            return MessageDigest.isEqual(
                    expectedHash,
                    actualHash
            );

        } finally {

            spec.clearPassword();
        }
    }

    // INVALID LOGIN MESSAGE
    private static void showInvalidLogin(JFrame frame) {

        JOptionPane.showMessageDialog(
                frame,
                "Invalid username or password.\nPlease try again.",
                "Sign In Failed",
                JOptionPane.WARNING_MESSAGE
        );
    }

    // DATABASE ERROR HANDLING
    private static void showDatabaseError(
            JFrame frame,
            SQLException e) {

        JOptionPane.showMessageDialog(
                frame,
                "Something went wrong:\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );

        e.printStackTrace();
    }
}
