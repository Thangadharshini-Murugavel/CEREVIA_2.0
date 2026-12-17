
package cerevia.ui.main;

import cerevia.service.UserProfileService;
import cerevia.ui.components.NeuralBackground;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.security.GeneralSecurityException;
import java.sql.SQLException;

public class UserProfilePage extends JPanel {

    private final Runnable onBack;
    private final int userId;
    private final UserProfileService service;

    private JTextField fullNameField;
    private JTextField usernameField;

    private JPasswordField currentPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;

    private JLabel avatarLabel;
    private JLabel displayName;
    private JLabel displayUsername;

    private static final Color TEXT = new Color(244, 240, 255);
    private static final Color MUTED = new Color(177, 171, 205);
    private static final Color VIOLET = new Color(177, 139, 255);
    private static final Color FIELD = new Color(15, 16, 38, 205);
    private static final Color BORDER = new Color(174, 137, 255, 100);

    public UserProfilePage(
            Runnable onBack,
            int userId,
            String username,
            String fullName) {

        this.onBack = onBack;
        this.userId = userId;
        this.service = new UserProfileService();

        setLayout(new BorderLayout());
        setOpaque(false);

        NeuralBackground background = new NeuralBackground();
        background.setLayout(new BorderLayout());

        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.setOpaque(false);

        mainContent.add(createHeader(), BorderLayout.NORTH);
        mainContent.add(createScrollableContent(fullName, username),
                BorderLayout.CENTER);

        background.add(mainContent, BorderLayout.CENTER);
        add(background, BorderLayout.CENTER);
    }

    // HEADER
    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(22, 35, 15, 35));

        JButton backButton = createButton("←  DASHBOARD", false);
        backButton.addActionListener(e -> onBack.run());

        JLabel heading = new JLabel("PROFILE SPACE");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(TEXT);

        JLabel brand = new JLabel("CEREVIA 2.0");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 11));
        brand.setForeground(VIOLET);

        header.add(backButton, BorderLayout.WEST);
        header.add(heading, BorderLayout.CENTER);
        header.add(brand, BorderLayout.EAST);

        return header;
    }

    // SCROLLABLE CONTENT
    private JScrollPane createScrollableContent(
            String fullName,
            String username) {

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(15, 35, 35, 35));

        content.add(createIdentityCard(fullName, username));
        content.add(Box.createVerticalStrut(20));

        content.add(createPersonalCard());
        content.add(Box.createVerticalStrut(20));

        content.add(createSecurityCard());

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getViewport().setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(18);

        return scroll;
    }

    // PROFILE IDENTITY CARD
    private JPanel createIdentityCard(
            String fullName,
            String username) {

        GlassPanel card = new GlassPanel();
        card.setLayout(new BorderLayout(22, 5));
        card.setBorder(new EmptyBorder(24, 28, 24, 28));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 145));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        avatarLabel = new JLabel(
                getInitials(fullName),
                SwingConstants.CENTER
        );

        avatarLabel.setFont(new Font("Segoe UI", Font.BOLD, 25));
        avatarLabel.setForeground(Color.WHITE);
        avatarLabel.setOpaque(true);
        avatarLabel.setBackground(new Color(111, 75, 177));
        avatarLabel.setPreferredSize(new Dimension(76, 76));

        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));

        displayName = new JLabel(fullName);
        displayName.setForeground(TEXT);
        displayName.setFont(new Font("Segoe UI", Font.BOLD, 23));

        displayUsername = new JLabel("@" + username);
        displayUsername.setForeground(MUTED);
        displayUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel member = new JLabel("✦  CEREVIA MEMBER");
        member.setForeground(VIOLET);
        member.setFont(new Font("Segoe UI", Font.BOLD, 10));

        details.add(displayName);
        details.add(Box.createVerticalStrut(5));
        details.add(displayUsername);
        details.add(Box.createVerticalStrut(10));
        details.add(member);

        card.add(avatarLabel, BorderLayout.WEST);
        card.add(details, BorderLayout.CENTER);

        return card;
    }

    // PERSONAL INFORMATION CARD
    private JPanel createPersonalCard() {

        GlassPanel card = createCard();

        card.add(createSectionHeading(
                "01  PERSONAL IDENTITY",
                "Edit your registered name and username."
        ), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(1, 2, 20, 0));
        fields.setOpaque(false);

        fullNameField = createTextField();
        usernameField = createTextField();

        fields.add(createFieldGroup("FULL NAME", fullNameField));
        fields.add(createFieldGroup("USERNAME", usernameField));

        card.add(fields, BorderLayout.CENTER);

        JButton saveButton = createButton("SAVE CHANGES", true);
        saveButton.addActionListener(e -> saveProfile());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.setOpaque(false);
        bottom.add(saveButton);

        card.add(bottom, BorderLayout.SOUTH);

        return card;
    }

    // SECURITY CARD
    private JPanel createSecurityCard() {

        GlassPanel card = createCard();

        card.add(createSectionHeading(
                "02  SECURITY CENTRE",
                "Update your password whenever you need to."
        ), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(1, 3, 15, 0));
        fields.setOpaque(false);

        currentPasswordField = createPasswordField();
        newPasswordField = createPasswordField();
        confirmPasswordField = createPasswordField();

        fields.add(createFieldGroup(
                "CURRENT PASSWORD", currentPasswordField));

        fields.add(createFieldGroup(
                "NEW PASSWORD", newPasswordField));

        fields.add(createFieldGroup(
                "CONFIRM PASSWORD", confirmPasswordField));

        card.add(fields, BorderLayout.CENTER);

        JButton changeButton = createButton("UPDATE PASSWORD", true);
        changeButton.addActionListener(e -> changePassword());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.setOpaque(false);
        bottom.add(changeButton);

        card.add(bottom, BorderLayout.SOUTH);

        return card;
    }

    // COMMON GLASS CARD
    private GlassPanel createCard() {

        GlassPanel card = new GlassPanel();
        card.setLayout(new BorderLayout(12, 20));
        card.setBorder(new EmptyBorder(24, 26, 22, 26));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        return card;
    }

    // SECTION HEADING
    private JPanel createSectionHeading(
            String heading,
            String description) {

        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel(heading);
        title.setForeground(VIOLET);
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel subtitle = new JLabel(description);
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        panel.add(title);
        panel.add(Box.createVerticalStrut(6));
        panel.add(subtitle);

        return panel;
    }

    // FIELD GROUP
    private JPanel createFieldGroup(
            String labelText,
            JComponent field) {

        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel label = new JLabel(labelText);
        label.setForeground(MUTED);
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));

        field.setPreferredSize(new Dimension(200, 42));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        panel.add(label);
        panel.add(Box.createVerticalStrut(9));
        panel.add(field);

        return panel;
    }

    // INPUT FIELDS
    private JTextField createTextField() {

        JTextField field = new JTextField();
        styleField(field);
        return field;
    }

    private JPasswordField createPasswordField() {

        JPasswordField field = new JPasswordField();
        styleField(field);
        return field;
    }

    private void styleField(JTextField field) {

        field.setBackground(FIELD);
        field.setForeground(TEXT);
        field.setCaretColor(Color.WHITE);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(10, 12, 10, 12)
        ));
    }

    // BUTTONS WITH HOVER EFFECT
    private JButton createButton(String text, boolean primary) {

        JButton button = new JButton(text);

        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 19, 12, 19));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        Color normal = primary
                ? new Color(125, 87, 207)
                : new Color(45, 37, 76);

        Color hover = primary
                ? new Color(157, 119, 240)
                : new Color(73, 57, 112);

        button.setBackground(normal);
        button.setForeground(Color.WHITE);

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(hover);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(normal);
            }
        });

        return button;
    }

    // SAVE PROFILE
    private void saveProfile() {

        String name = fullNameField.getText().trim();
        String username = usernameField.getText().trim();

        if (name.isEmpty() || username.isEmpty()) {
            showMessage("Name and username cannot be empty.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (name.length() > 100 || username.length() > 50) {
            showMessage("Please check the maximum field lengths.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!username.matches("[A-Za-z0-9_]+")) {
            showMessage(
                    "Username can contain letters, numbers and underscores only.",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            boolean updated =
                    service.updateProfile(userId, name, username);

            if (updated) {
                displayName.setText(name);
                displayUsername.setText("@" + username);
                avatarLabel.setText(getInitials(name));

                showMessage("Profile updated successfully.",
                        JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (SQLException ex) {

            String error = ex.getMessage() == null
                    ? "" : ex.getMessage().toLowerCase();

            if ("23000".equals(ex.getSQLState())
                    || error.contains("duplicate")) {

                showMessage("That username is already taken.",
                        JOptionPane.WARNING_MESSAGE);

            } else {
                showMessage("Unable to update profile: " + ex.getMessage(),
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // CHANGE PASSWORD
    private void changePassword() {

        String current = new String(currentPasswordField.getPassword());
        String newPassword = new String(newPasswordField.getPassword());
        String confirm = new String(confirmPasswordField.getPassword());

        // All password fields are optional until the user starts
        // the password-change process.
        if (current.isEmpty()
                && newPassword.isEmpty()
                && confirm.isEmpty()) {
            return;
        }

        if (current.isEmpty() || newPassword.isEmpty()
                || confirm.isEmpty()) {

            showMessage(
                    "To change your password, fill in all three password fields.",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (newPassword.length() < 8) {
            showMessage("New password must have at least 8 characters.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!newPassword.equals(confirm)) {
            showMessage("New passwords do not match.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (current.equals(newPassword)) {
            showMessage("Choose a different new password.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            boolean changed = service.changePassword(
                    userId, current, newPassword
            );

            if (changed) {
                showMessage("Password changed successfully.",
                        JOptionPane.INFORMATION_MESSAGE);

                currentPasswordField.setText("");
                newPasswordField.setText("");
                confirmPasswordField.setText("");

            } else {
                showMessage("Your current password is incorrect.",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException | GeneralSecurityException ex) {
            showMessage("Password update failed: " + ex.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // INITIALS FOR PROFILE AVATAR
    private String getInitials(String name) {

        if (name == null || name.trim().isEmpty()) {
            return "C";
        }

        String[] words = name.trim().split("\\s+");

        if (words.length == 1) {
            return words[0].substring(0, 1).toUpperCase();
        }

        return (words[0].substring(0, 1)
                + words[words.length - 1].substring(0, 1))
                .toUpperCase();
    }

    private void showMessage(String message, int type) {

        JOptionPane.showMessageDialog(
                this, message, "CEREVIA", type
        );
    }

    // TRANSLUCENT GLASS PANEL
    private static class GlassPanel extends JPanel {

        GlassPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();

            g2.setColor(new Color(22, 21, 49, 205));
            g2.fillRoundRect(0, 0, width - 1, height - 1, 24, 24);

            g2.setStroke(new BasicStroke(1.2f));
            g2.setColor(new Color(179, 145, 255, 100));
            g2.drawRoundRect(0, 0, width - 1, height - 1, 24, 24);

            g2.dispose();

            super.paintComponent(g);
        }
    }
}
