
package cerevia.ui.main;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import cerevia.ui.components.NeuralBackground;

public class DashboardPage extends NeuralBackground {

    private static final Color WHITE = new Color(248, 242, 255);
    private static final Color LAVENDER = new Color(205, 176, 255);
    private static final Color MUTED = new Color(184, 171, 212);
    private static final Color PURPLE = new Color(166, 112, 255);

    private static final Color PANEL =
            new Color(22, 14, 43, 225);

    private static final Color BORDER =
            new Color(126, 88, 185, 150);

    public DashboardPage(
            String fullName,
            Runnable onLogout,
            Runnable onContentHub,
            Runnable onFocusTraining,
            Runnable onProgressCentre,
            Runnable onUserProfile) {

        setLayout(new BorderLayout());
        setOpaque(false);

        JPanel main = new JPanel(new BorderLayout(0, 25));
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(25, 40, 20, 40));

        JPanel topBar = createTopBar(onLogout);
        JPanel hero = createHero(fullName);

        JPanel features = createFeatureSection(
                onContentHub,
                onFocusTraining,
                onProgressCentre,
                onUserProfile
        );

        JPanel center = new JPanel(new BorderLayout(0, 23));
        center.setOpaque(false);

        center.add(hero, BorderLayout.NORTH);
        center.add(features, BorderLayout.CENTER);

        JLabel footer = new JLabel(
                "CEREVIA 2.0     |     LESS SHORT-FORM. MORE LONG-FORM."
        );

        footer.setFont(new Font("SansSerif", Font.PLAIN, 11));
        footer.setForeground(MUTED);

        main.add(topBar, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);
        main.add(footer, BorderLayout.SOUTH);

        add(main, BorderLayout.CENTER);
    }

    // TOP NAVIGATION
    private JPanel createTopBar(Runnable onLogout) {

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);

        JLabel brand = new JLabel("CEREVIA");
        brand.setFont(new Font("SansSerif", Font.BOLD, 25));
        brand.setForeground(WHITE);

        JLabel version = new JLabel("  2.0");
        version.setFont(new Font("SansSerif", Font.PLAIN, 12));
        version.setForeground(PURPLE);

        JPanel brandPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0)
        );

        brandPanel.setOpaque(false);
        brandPanel.add(brand);
        brandPanel.add(version);

        JButton logout = new JButton("↗  Logout");
        logout.setFont(new Font("SansSerif", Font.BOLD, 13));
        logout.setForeground(LAVENDER);
        logout.setBackground(PANEL);
        logout.setFocusPainted(false);
        logout.setCursor(new Cursor(Cursor.HAND_CURSOR));

        logout.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(10, 20, 10, 20)
        ));

        logout.addActionListener(e -> onLogout.run());

        bar.add(brandPanel, BorderLayout.WEST);
        bar.add(logout, BorderLayout.EAST);

        return bar;
    }

    // HERO SECTION
    private JPanel createHero(String fullName) {

        GlassPanel hero = new GlassPanel();

        hero.setLayout(new BorderLayout(20, 10));
        hero.setBorder(new EmptyBorder(25, 32, 25, 32));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);

        textPanel.setLayout(new BoxLayout(
                textPanel, BoxLayout.Y_AXIS
        ));

        JLabel eyebrow = new JLabel(
                "YOUR PERSONAL LEARNING SPACE"
        );

        eyebrow.setFont(new Font("SansSerif", Font.BOLD, 11));
        eyebrow.setForeground(PURPLE);

        JLabel greeting = new JLabel(
                "Welcome back, " + fullName
        );

        greeting.setFont(new Font("SansSerif", Font.BOLD, 31));
        greeting.setForeground(WHITE);

        JLabel subtitle = new JLabel(
                "Train your attention. Expand your knowledge. "
                        + "Make every session count."
        );

        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(MUTED);

        textPanel.add(eyebrow);
        textPanel.add(Box.createVerticalStrut(12));
        textPanel.add(greeting);
        textPanel.add(Box.createVerticalStrut(9));
        textPanel.add(subtitle);

        JLabel brain = new JLabel("◉");
        brain.setFont(new Font("SansSerif", Font.PLAIN, 65));
        brain.setForeground(LAVENDER);
        brain.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel visual = new JPanel(new BorderLayout());
        visual.setOpaque(false);
        visual.setPreferredSize(new Dimension(120, 100));
        visual.add(brain, BorderLayout.CENTER);

        hero.add(textPanel, BorderLayout.CENTER);
        hero.add(visual, BorderLayout.EAST);

        return hero;
    }

    // FEATURE SECTION
    private JPanel createFeatureSection(
            Runnable onContentHub,
            Runnable onFocusTraining,
            Runnable onProgressCentre,
            Runnable onUserProfile) {

        JPanel section = new JPanel(new BorderLayout(0, 15));
        section.setOpaque(false);

        JPanel heading = new JPanel(new BorderLayout(0, 5));
        heading.setOpaque(false);

        JLabel title = new JLabel("Explore CEREVIA");
        title.setFont(new Font("SansSerif", Font.BOLD, 21));
        title.setForeground(WHITE);

        JLabel caption = new JLabel(
                "Choose where you want to begin."
        );

        caption.setFont(new Font("SansSerif", Font.PLAIN, 13));
        caption.setForeground(MUTED);

        heading.add(title, BorderLayout.NORTH);
        heading.add(caption, BorderLayout.SOUTH);

        JPanel cards = new JPanel(
                new GridLayout(2, 2, 18, 18)
        );

        cards.setOpaque(false);

        // CONTENT HUB
        cards.add(createCard(
                "01",
                "CONTENT HUB",
                "Explore knowledge through carefully selected long-form articles.",
                "READ & DISCOVER",
                onContentHub
        ));

        // FOCUS TRAINING
        cards.add(createCard(
                "02",
                "FOCUS TRAINING",
                "Challenge your memory, attention and logical thinking.",
                "TRAIN YOUR BRAIN",
                onFocusTraining
        ));

        // PROGRESS CENTRE
        cards.add(createCard(
                "03",
                "PROGRESS CENTRE",
                "Review your attempts, scores and accuracy.",
                "TRACK PROGRESS",
                onProgressCentre
        ));

        // USER PROFILE
        cards.add(createCard(
                "04",
                "USER PROFILE",
                "View your username, edit your name and change your password.",
                "MANAGE PROFILE",
                onUserProfile
        ));

        section.add(heading, BorderLayout.NORTH);
        section.add(cards, BorderLayout.CENTER);

        return section;
    }

    // FEATURE CARD
    private JPanel createCard(
            String number,
            String title,
            String description,
            String action,
            Runnable onClick) {

        GlassPanel card = new GlassPanel();

        card.setLayout(new BorderLayout(0, 5));
        card.setBorder(new EmptyBorder(13, 22, 13, 22));

        if (onClick != null) {
            card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        JPanel topRow = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 12, 0)
        );

        topRow.setOpaque(false);

        JLabel numberLabel = new JLabel(number);
        numberLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        numberLabel.setForeground(PURPLE);

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.BOLD, 20));
        heading.setForeground(WHITE);

        topRow.add(numberLabel);
        topRow.add(heading);

        JLabel desc = new JLabel(
                "<html><div style='width:450px;'>"
                        + description
                        + "</div></html>"
        );

        desc.setFont(new Font("SansSerif", Font.PLAIN, 15));
        desc.setForeground(MUTED);

        JLabel button = new JLabel(action + "   →");
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(LAVENDER);

        card.add(topRow, BorderLayout.NORTH);
        card.add(desc, BorderLayout.CENTER);
        card.add(button, BorderLayout.SOUTH);

        // HOVER EFFECT
        card.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                card.setHighlight(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setHighlight(false);
            }
        });

        // MAKE THE ENTIRE CARD AND ITS CHILDREN CLICKABLE
        if (onClick != null) {
            attachClickListener(card, onClick);
        }

        return card;
    }

    // ATTACH CLICK LISTENER RECURSIVELY
    private void attachClickListener(
            Component component,
            Runnable onClick) {

        component.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    onClick.run();
                }
            }
        });

        if (component instanceof Container) {

            for (Component child :
                    ((Container) component).getComponents()) {

                attachClickListener(child, onClick);
            }
        }
    }

    // GLASS PANEL
    private static class GlassPanel extends JPanel {

        private boolean highlighted = false;

        GlassPanel() {
            setOpaque(false);
        }

        void setHighlight(boolean value) {
            highlighted = value;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(PANEL);

            g2.fillRoundRect(
                    0, 0,
                    getWidth() - 1,
                    getHeight() - 1,
                    22, 22
            );

            g2.setStroke(new BasicStroke(
                    highlighted ? 2f : 1f
            ));

            g2.setColor(
                    highlighted ? PURPLE : BORDER
            );

            g2.drawRoundRect(
                    1, 1,
                    getWidth() - 3,
                    getHeight() - 3,
                    22, 22
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }
}
