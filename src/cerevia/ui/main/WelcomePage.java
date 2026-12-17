
package cerevia.ui.main;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.font.TextAttribute;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import cerevia.ui.components.NeuralBackground;
import cerevia.ui.components.BrainVisual;

public class WelcomePage extends NeuralBackground {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel screens = new JPanel(cardLayout);

    private final Consumer<AuthRequest> onSubmit;

    private static final Color WHITE = new Color(248, 242, 255);
    private static final Color LAVENDER = new Color(205, 176, 255);
    private static final Color MUTED = new Color(184, 171, 212);
    private static final Color HINT = new Color(146, 132, 178);
    private static final Color FIELD = new Color(28, 19, 51);
    private static final Color FIELD_LINE = new Color(105, 76, 151);

    private static final String SERIF = pickFont("Georgia", Font.SERIF);
    private static final String SANS = pickFont("Segoe UI", Font.SANS_SERIF);

    private final List<Runnable> scalers = new ArrayList<>();
    private float scale = 1f;

    public WelcomePage(Consumer<AuthRequest> onSubmit) {

        this.onSubmit = onSubmit;

        setLayout(new BorderLayout());

        screens.setOpaque(false);

        screens.add(createHomePage(), "HOME");
        screens.add(createSignInPage(), "SIGNIN");
        screens.add(createSignUpPage(), "SIGNUP");

        add(screens, BorderLayout.CENTER);

        cardLayout.show(screens, "HOME");

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {

                float next = Math.max(0.84f, Math.min(1.3f,
                    Math.min(getWidth() / 1440f, getHeight() / 800f)));

                if (Math.abs(next - scale) > 0.005f) {
                    scale = next;
                    scalers.forEach(Runnable::run);
                    revalidate();
                    repaint();
                }
            }
        });
    }

    // WELCOME PAGE

    private JPanel createHomePage() {

        JPanel main = new JPanel(new GridLayout(1, 2, 32, 0));
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(24, 40, 24, 40));

        BrainVisual brain = new BrainVisual();

        JLabel brainCaption = label(
            "THE SCIENCE OF BETTER ATTENTION",
            SANS, Font.BOLD, 14, LAVENDER, 0.22f
        );
        brainCaption.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel left = new JPanel(null) {
            @Override
            public void doLayout() {

                int captionHeight = brainCaption.getPreferredSize().height;
                int gap = px(8);

                int brainHeight = Math.min(
                    getHeight() - captionHeight - gap,
                    Math.round(getWidth() * 0.86f));

                int top = (getHeight() - brainHeight - gap - captionHeight) / 2;

                brain.setBounds(0, top, getWidth(), brainHeight);

                brainCaption.setBounds(
                    0, top + brainHeight + gap, getWidth(), captionHeight);
            }
        };

        left.setOpaque(false);
        left.add(brain);
        left.add(brainCaption);

        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel eyebrow = label(
            "DIGITAL ATTENTION & COGNITIVE WELLNESS",
            SANS, Font.BOLD, 14, LAVENDER, 0.14f);

        JLabel title = label(
            "CEREVIA", SERIF, Font.BOLD, 82, WHITE, 0.05f);

        JLabel version = label(
            "EXPERIENCE 2.0", SANS, Font.BOLD, 14, MUTED, 0.32f);

        JPanel motto = new JPanel();
        motto.setOpaque(false);
        motto.setLayout(new BoxLayout(motto, BoxLayout.X_AXIS));
        motto.setAlignmentX(Component.LEFT_ALIGNMENT);

        motto.add(label("Think. ", SERIF, Font.BOLD, 36, WHITE, 0));
        motto.add(label("Focus. ", SERIF, Font.BOLD, 36, LAVENDER, 0));
        motto.add(label("Evolve.", SERIF, Font.BOLD, 36, WHITE, 0));

        JLabel tagline = label(
            "Less Short-Form. More Long-Form.",
            SERIF, Font.ITALIC, 25, LAVENDER, 0);

        JLabel description = label(
            "<html>Explore meaningful knowledge,<br>"
            + "challenge your mind and strengthen<br>"
            + "your attention through CEREVIA.</html>",
            SANS, Font.PLAIN, 18, MUTED, 0);

        JButton signIn = createGlowButton("SIGN IN");
        JButton signUp = createGlassButton("CREATE ACCOUNT");

        signIn.setAlignmentX(Component.LEFT_ALIGNMENT);
        signUp.setAlignmentX(Component.LEFT_ALIGNMENT);

        signIn.addActionListener(e -> cardLayout.show(screens, "SIGNIN"));
        signUp.addActionListener(e -> cardLayout.show(screens, "SIGNUP"));

        content.add(eyebrow);
        content.add(gap(10));
        content.add(title);
        content.add(version);
        content.add(gap(26));
        content.add(motto);
        content.add(gap(10));
        content.add(tagline);
        content.add(gap(18));
        content.add(description);
        content.add(gap(30));
        content.add(signIn);
        content.add(gap(12));
        content.add(signUp);

        right.add(content);

        main.add(left);
        main.add(right);

        return main;
    }

    // SIGN IN

    private JPanel createSignInPage() {

        JPanel page = createAuthLayout();
        JPanel glass = createGlassPanel();

        JLabel heading = createHeading("Welcome Back");

        JLabel subtitle = createSubtitle(
            "Your journey towards better focus continues.");

        HintTextField username = new HintTextField("Enter your username");

        HintPasswordField password =
            new HintPasswordField("Enter your password");

        JButton submit = createGlowButton("SIGN IN");

        JButton back = createTextButton("← Back to Welcome");

        submit.addActionListener(e -> {

            String user = username.getText().trim();
            String pass = new String(password.getPassword());

            if (user.isEmpty() || pass.isEmpty()) {
                showMessage("Please enter your username and password.");
                return;
            }

            submitRequest(new AuthRequest(
                AuthType.SIGN_IN, null, user, null, pass));
        });

        back.addActionListener(e -> cardLayout.show(screens, "HOME"));

        addHeader(glass, heading, subtitle);

        glass.add(field("Username", username));
        glass.add(gap(16));
        glass.add(field("Password", password));
        glass.add(gap(26));
        glass.add(submit);
        glass.add(gap(12));
        glass.add(back);

        page.add(glass);

        return page;
    }

    // SIGN UP

    private JPanel createSignUpPage() {

        JPanel page = createAuthLayout();
        JPanel glass = createGlassPanel();

        JLabel heading = createHeading("Create Account");

        JLabel subtitle = createSubtitle(
            "Your journey towards better attention starts here.");

        HintTextField name = new HintTextField("Enter your full name");

        HintTextField username = new HintTextField("Choose a username");

        HintPasswordField password =
            new HintPasswordField("Create a password (8+ characters)");

        HintPasswordField confirmPassword =
            new HintPasswordField("Re-enter your password");

        JButton submit = createGlowButton("CREATE ACCOUNT");

        JButton back = createTextButton("← Back to Welcome");

        submit.addActionListener(e -> {

            String fullName = name.getText().trim();
            String user = username.getText().trim();
            String pass = new String(password.getPassword());
            String confirmPass = new String(confirmPassword.getPassword());

            if (fullName.isEmpty() || user.isEmpty()
                    || pass.isEmpty() || confirmPass.isEmpty()) {

                showMessage("Please complete all fields.");
                return;
            }

            if (pass.length() < 8) {
                showMessage(
                    "Password must contain at least 8 characters.");
                return;
            }

            if (!pass.equals(confirmPass)) {
                showMessage("Passwords do not match.");
                return;
            }

            submitRequest(new AuthRequest(
                AuthType.SIGN_UP, fullName, user, null, pass));
        });

        back.addActionListener(e -> cardLayout.show(screens, "HOME"));

        addHeader(glass, heading, subtitle);

        glass.add(field("Full name", name));
        glass.add(gap(10));
        glass.add(field("Username", username));
        glass.add(gap(10));
        glass.add(field("Password", password));
        glass.add(gap(10));
        glass.add(field("Confirm password", confirmPassword));
        glass.add(gap(20));
        glass.add(submit);
        glass.add(gap(8));
        glass.add(back);

        page.add(glass);

        return page;
    }

    // FORM LAYOUT

    private JPanel createAuthLayout() {

        JPanel page = new JPanel(new GridBagLayout());
        page.setOpaque(false);

        return page;
    }

    private JPanel createGlassPanel() {

        JPanel panel = new JPanel() {

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(
                    px(440), super.getPreferredSize().height);
            }

            @Override
            public Dimension getMinimumSize() {
                return getPreferredSize();
            }

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = smooth(g);

                int w = getWidth();
                int h = getHeight();

                g2.setColor(new Color(125, 70, 230, 25));
                g2.fillRoundRect(0, 0, w, h, 36, 36);

                g2.setPaint(new GradientPaint(
                    0, 0, new Color(48, 30, 78, 240),
                    w, h, new Color(20, 13, 43, 240)));

                g2.fillRoundRect(5, 5, w - 10, h - 10, 30, 30);

                g2.setStroke(new BasicStroke(1.2f));
                g2.setColor(new Color(190, 145, 255, 115));
                g2.drawRoundRect(5, 5, w - 11, h - 11, 30, 30);

                g2.setPaint(new GradientPaint(
                    20, 10, new Color(230, 200, 255, 55),
                    w - 20, 10, new Color(230, 200, 255, 0)));

                g2.fill(new RoundRectangle2D.Double(
                    20, 10, w - 40, 2, 2, 2));

                g2.dispose();
            }
        };

        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        onScale(() -> panel.setBorder(
            new EmptyBorder(px(28), px(40), px(22), px(40))));

        return panel;
    }

    private void addHeader(JPanel panel, JLabel heading, JLabel subtitle) {

        panel.add(heading);
        panel.add(gap(4));
        panel.add(subtitle);
        panel.add(gap(22));
    }

    private JPanel field(String caption, JTextField input) {

        JPanel group = new JPanel(new BorderLayout(0, 5)) {

            @Override
            public Dimension getMaximumSize() {
                return new Dimension(
                    Integer.MAX_VALUE, getPreferredSize().height);
            }
        };

        group.setOpaque(false);
        group.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel label = label(
            caption, SANS, Font.BOLD, 15, LAVENDER, 0.04f);

        label.setLabelFor(input);

        group.add(label, BorderLayout.NORTH);
        group.add(input, BorderLayout.CENTER);

        return group;
    }

    // INPUT COMPONENTS

    private void styleField(JTextField field) {

        field.setOpaque(true);
        field.setBackground(FIELD);
        field.setForeground(WHITE);
        field.setCaretColor(WHITE);
        field.setBorder(fieldBorder(FIELD_LINE));

        onScale(() ->
            field.setFont(new Font(SANS, Font.PLAIN, px(17))));

        field.addFocusListener(new FocusAdapter() {

            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(fieldBorder(LAVENDER));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(fieldBorder(FIELD_LINE));
            }
        });
    }

    private javax.swing.border.Border fieldBorder(Color line) {

        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(line, 1),
            new EmptyBorder(0, 14, 0, 14));
    }

    private void paintHint(Graphics g, JTextField field, String hint) {

        Graphics2D g2 = smooth(g);

        g2.setColor(HINT);
        g2.setFont(field.getFont());

        FontMetrics fm = g2.getFontMetrics();

        g2.drawString(hint, field.getInsets().left,
            (field.getHeight() - fm.getHeight()) / 2 + fm.getAscent());

        g2.dispose();
    }

    private class HintTextField extends JTextField {

        private final String hint;

        HintTextField(String hint) {
            this.hint = hint;
            styleField(this);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(px(360), px(44));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            if (getText().isEmpty()) {
                paintHint(g, this, hint);
            }
        }
    }

    private class HintPasswordField extends JPasswordField {

        private final String hint;

        HintPasswordField(String hint) {
            this.hint = hint;
            styleField(this);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(px(360), px(44));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            if (getPassword().length == 0) {
                paintHint(g, this, hint);
            }
        }
    }

    // TYPOGRAPHY

    private JLabel createHeading(String text) {

        JLabel label = label(
            text, SERIF, Font.BOLD, 38, WHITE, 0);

        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        return label;
    }

    private JLabel createSubtitle(String text) {

        JLabel label = label(
            text, SANS, Font.PLAIN, 15, MUTED, 0);

        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        return label;
    }

    private JLabel label(String text, String family, int style,
                         int size, Color color, float tracking) {

        JLabel label = new JLabel(text);

        label.setForeground(color);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        onScale(() -> label.setFont(
            new Font(family, style, px(size))
                .deriveFont(Map.of(TextAttribute.TRACKING, tracking))));

        return label;
    }

    // BUTTONS

    private JButton createGlowButton(String text) {
        return createButton(text, true);
    }

    private JButton createGlassButton(String text) {
        return createButton(text, false);
    }

    private JButton createButton(String text, boolean primary) {

        JButton button = new JButton(text) {

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(px(360), px(48));
            }

            @Override
            public Dimension getMaximumSize() {
                return getPreferredSize();
            }

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = smooth(g);

                boolean hover = getModel().isRollover();

                int w = getWidth();
                int h = getHeight();

                if (primary) {

                    g2.setPaint(new GradientPaint(
                        0, 0,
                        hover ? new Color(175, 125, 255)
                              : new Color(135, 80, 235),
                        0, h,
                        hover ? new Color(115, 65, 210)
                              : new Color(91, 45, 170)));

                } else {

                    g2.setColor(
                        hover ? new Color(66, 40, 105)
                              : new Color(30, 19, 53));
                }

                g2.fillRoundRect(0, 0, w, h, 16, 16);

                g2.setColor(isFocusOwner() ? WHITE
                    : new Color(190, 145, 255, primary ? 90 : 170));

                g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);

                g2.dispose();

                super.paintComponent(g);
            }
        };

        button.setForeground(primary ? Color.WHITE : LAVENDER);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        onScale(() -> button.setFont(
            new Font(SANS, Font.BOLD, px(16))
                .deriveFont(Map.of(TextAttribute.TRACKING, 0.08f))));

        return button;
    }

    private JButton createTextButton(String text) {

        JButton button = new JButton(text);

        button.setForeground(LAVENDER);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        onScale(() ->
            button.setFont(new Font(SANS, Font.PLAIN, px(15))));

        return button;
    }

    // SCALING AND DRAWING HELPERS

    private int px(int base) {
        return Math.round(base * scale);
    }

    private void onScale(Runnable action) {
        action.run();
        scalers.add(action);
    }

    private Component gap(int height) {

        Box.Filler filler =
            (Box.Filler) Box.createVerticalStrut(height);

        onScale(() -> {

            Dimension size = new Dimension(0, px(height));

            filler.changeShape(
                size,
                size,
                new Dimension(Short.MAX_VALUE, px(height)));
        });

        return filler;
    }

    private static Graphics2D smooth(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setRenderingHint(
            RenderingHints.KEY_TEXT_ANTIALIASING,
            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        return g2;
    }

    private static String pickFont(String preferred, String fallback) {

        String[] installed = GraphicsEnvironment
            .getLocalGraphicsEnvironment()
            .getAvailableFontFamilyNames();

        return Arrays.asList(installed).contains(preferred)
            ? preferred : fallback;
    }

    // HELPERS

    private void showMessage(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "CEREVIA 2.0",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void submitRequest(AuthRequest request) {

        if (onSubmit != null) {
            onSubmit.accept(request);
        }
    }

    public enum AuthType {
        SIGN_IN,
        SIGN_UP
    }

    public static class AuthRequest {

        public final AuthType type;
        public final String fullName;
        public final String username;
        public final String email;
        public final String password;

        public AuthRequest(
            AuthType type,
            String fullName,
            String username,
            String email,
            String password
        ) {

            this.type = type;
            this.fullName = fullName;
            this.username = username;
            this.email = email;
            this.password = password;
        }
    }
}
