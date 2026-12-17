
package cerevia.ui.main;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.*;
import java.awt.*;
import java.awt.geom.*;
import cerevia.service.FocusTrainingService;

public class FocusTrainingPage extends JPanel {

    static final Color NIGHT = new Color(7, 9, 26);
    static final Color DEEP = new Color(17, 14, 48);
    static final Color CARD = new Color(27, 28, 62);
    static final Color VIOLET = new Color(124, 77, 255);
    static final Color ELECTRIC = new Color(178, 92, 255);
    static final Color LAVENDER = new Color(201, 184, 255);
    static final Color TEXT = new Color(238, 236, 250);
    static final Color MUTED = new Color(160, 163, 198);

    private final int userId;

    private static final String[][] GAMES = {
        {"Memory Challenge", "Memorise a list of words, then recall them in order."},
        {"Pattern Recognition", "Discover patterns and relationships."},
        {"Attention Test", "Strengthen concentration and observation."},
        {"Logical Thinking", "Develop reasoning and problem solving."},
        {"Quick Mathematics", "Improve calculation speed and accuracy."},
        {"Sequence Challenge", "Identify the rule in a number sequence."}
    };

    public FocusTrainingPage(Runnable onBack, int userId) {
        super(new BorderLayout());

        this.userId = userId;

        JComboBox<String> gameBox = combo();

        for (String[] game : GAMES) {
            gameBox.addItem(game[0]);
        }

        JComboBox<String> levelBox = combo();
        levelBox.addItem("Basic (3)");
        levelBox.addItem("Intermediate (5)");
        levelBox.addItem("High (7)");

        JTextArea title = text(
                "", new Font("Georgia", Font.BOLD, 32), TEXT);

        JTextArea about = text(
                "", new Font("Georgia", Font.PLAIN, 18), TEXT);

        Runnable refresh = () -> {

            String[] game = GAMES[gameBox.getSelectedIndex()];

            int count = levelBox.getSelectedIndex() * 2 + 3;

            title.setText(game[0]);

            about.setText(
                    game[1] + "\n\n" + count
                    + " questions or items. "
                    + "Each correct answer scores one point."
            );
        };

        gameBox.addActionListener(e -> refresh.run());
        levelBox.addActionListener(e -> refresh.run());

        refresh.run();

        JButton start = button("START TRAINING");

        start.addActionListener(e -> go(
                start,
                new GamePlayPage(
                        onBack,
                        userId,
                        new FocusTrainingService().createGame(
                                (String) gameBox.getSelectedItem(),
                                levelBox.getSelectedIndex() + 1
                        ),
                        levelBox.getSelectedIndex() + 1
                )
        ));

        add(new Backdrop(
                "Focus Training",
                onBack,
                column(
                        label("Exercise"),
                        gameBox,
                        label("Difficulty"),
                        levelBox,
                        start
                ),
                column(
                        label("Train your attention"),
                        title,
                        about
                )
        ));
    }

    // ---------- Shared Content Hub styling ----------

    static void go(JComponent from, Container next) {
        JRootPane root = SwingUtilities.getRootPane(from);
        root.setContentPane(next);
        root.revalidate();
        root.repaint();
    }

    static JPanel column(JComponent... parts) {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        GridBagConstraints c = new GridBagConstraints();

        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 18, 0);

        for (JComponent part : parts) {
            panel.add(part, c);
        }

        c.weighty = 1;
        panel.add(Box.createGlue(), c);

        return panel;
    }

    static JLabel label(String value) {

        JLabel label = new JLabel(value);

        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(LAVENDER);

        return label;
    }

    static JTextArea text(String value, Font font, Color color) {

        JTextArea area = new JTextArea(value);

        area.setUI(new BasicTextAreaUI());
        area.setFont(font);
        area.setForeground(color);
        area.setOpaque(false);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);

        return area;
    }

    static JButton button(String value) {

        JButton button = new JButton(value) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = smooth(g);

                Shape shape = round(getWidth(), getHeight(), 18);

                boolean hover = getModel().isRollover()
                        || isFocusOwner();

                int a = !isEnabled()
                        ? 70
                        : hover ? 255 : 200;

                g2.setPaint(new GradientPaint(
                        0, 0, alpha(VIOLET, a),
                        getWidth(), getHeight(), alpha(ELECTRIC, a)
                ));

                g2.fill(shape);
                border(g2, shape, hover);

                g2.dispose();

                super.paintComponent(g);
            }
        };

        button.setUI(new BasicButtonUI());
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(14, 20, 14, 20));
        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return button;
    }

    private static JComboBox<String> combo() {

        JComboBox<String> box = new JComboBox<>();

        box.setUI(new BasicComboBoxUI() {

            @Override
            protected JButton createArrowButton() {

                JButton arrow = new JButton("\u25BE");

                arrow.setUI(new BasicButtonUI());
                arrow.setContentAreaFilled(false);
                arrow.setBorder(null);
                arrow.setForeground(LAVENDER);

                return arrow;
            }

            @Override
            public void paintCurrentValueBackground(
                    Graphics g, Rectangle r, boolean focus) {

                g.setColor(CARD);
                g.fillRect(r.x, r.y, r.width, r.height);
            }
        });

        box.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        box.setBackground(CARD);
        box.setForeground(TEXT);
        box.setBorder(BorderFactory.createLineBorder(VIOLET));
        box.setPreferredSize(new Dimension(180, 44));

        box.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value,
                    int index, boolean selected, boolean focus) {

                super.getListCellRendererComponent(
                        list, value, index, selected, focus);

                setBorder(new EmptyBorder(8, 10, 8, 10));
                setBackground(selected ? VIOLET : CARD);
                setForeground(TEXT);

                return this;
            }
        });

        return box;
    }

    static class Backdrop extends JPanel {

        private float phase;

        private final Timer timer = new Timer(40, e -> {
            phase += 0.012f;
            repaint();
        });

        Backdrop(
                String heading,
                Runnable onBack,
                JComponent side,
                JComponent main) {

            super(new BorderLayout(0, 18));

            setBorder(new EmptyBorder(18, 22, 22, 22));

            Glass header = new Glass(
                    new BorderLayout(20, 0), 12);

            JButton back = button("\u2190  Dashboard");

            back.addActionListener(e -> onBack.run());

            JLabel brand = label("CEREVIA");

            brand.setFont(
                    new Font("Segoe UI", Font.BOLD, 26));

            brand.setForeground(TEXT);

            header.add(back, BorderLayout.WEST);
            header.add(brand, BorderLayout.CENTER);
            header.add(label(heading), BorderLayout.EAST);

            Glass left = new Glass(
                    new BorderLayout(), 22);

            left.add(side);

            Glass right = new Glass(
                    new BorderLayout(), 36);

            right.add(main);

            JPanel body = new JPanel(null) {

                @Override
                public void doLayout() {

                    int w = Math.max(240, getWidth() / 5);

                    left.setBounds(
                            0, 0, w, getHeight());

                    right.setBounds(
                            w + 18, 0,
                            getWidth() - w - 18,
                            getHeight());
                }
            };

            body.setOpaque(false);

            body.add(left);
            body.add(right);

            add(header, BorderLayout.NORTH);
            add(body, BorderLayout.CENTER);
        }

        @Override
        public void addNotify() {
            super.addNotify();
            timer.start();
        }

        @Override
        public void removeNotify() {
            timer.stop();
            super.removeNotify();
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = smooth(g);

            int w = getWidth();
            int h = getHeight();

            g2.setPaint(new GradientPaint(
                    0, 0, NIGHT, w, h, DEEP));

            g2.fillRect(0, 0, w, h);

            glow(
                    g2,
                    w * (0.18f + 0.06f
                    * (float) Math.sin(phase * 0.7)),
                    h * 0.25f,
                    w * 0.34f,
                    VIOLET
            );

            glow(
                    g2,
                    w * 0.85f,
                    h * (0.75f + 0.08f
                    * (float) Math.cos(phase * 0.5)),
                    w * 0.32f,
                    ELECTRIC
            );

            g2.setColor(alpha(LAVENDER, 70));

            for (int i = 0; i < 36; i++) {

                float x = (i * 0.6180339f % 1) * w;

                float y = ((i * 0.381f + 10
                        - phase * (0.02f + i % 4 * 0.008f))
                        % 1) * h;

                g2.fill(new Ellipse2D.Float(
                        x, y, 2 + i % 3, 2 + i % 3));
            }

            g2.dispose();
        }

        private void glow(
                Graphics2D g2,
                float x, float y, float r,
                Color color) {

            if (r > 0) {

                g2.setPaint(new RadialGradientPaint(
                        x, y, r,
                        new float[]{0f, 1f},
                        new Color[]{
                            alpha(color, 65),
                            alpha(color, 0)
                        }
                ));

                g2.fill(new Ellipse2D.Float(
                        x - r, y - r, r * 2, r * 2));
            }
        }
    }

    static class Glass extends JPanel {

        Glass(LayoutManager layout, int padding) {

            super(layout);

            setOpaque(false);

            setBorder(new EmptyBorder(
                    padding, padding, padding, padding));
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = smooth(g);

            Shape shape = round(
                    getWidth(), getHeight(), 26);

            g2.setColor(alpha(CARD, 165));
            g2.fill(shape);

            g2.setPaint(new GradientPaint(
                    0, 0, alpha(Color.WHITE, 24),
                    0, Math.max(1, getHeight() / 2),
                    alpha(Color.WHITE, 0)
            ));

            g2.fill(shape);

            border(
                    g2,
                    shape,
                    getMousePosition(true) != null
            );

            g2.dispose();
        }
    }

    static Shape round(int w, int h, int arc) {

        return new RoundRectangle2D.Float(
                3, 3, w - 7, h - 7, arc, arc);
    }

    static void border(
            Graphics2D g2, Shape shape, boolean hover) {

        if (hover) {

            g2.setStroke(new BasicStroke(5f));
            g2.setColor(alpha(ELECTRIC, 45));
            g2.draw(shape);
        }

        g2.setStroke(new BasicStroke(1f));
        g2.setColor(alpha(
                LAVENDER, hover ? 165 : 55));

        g2.draw(shape);
    }

    static Color alpha(Color c, int a) {

        return new Color(
                c.getRed(),
                c.getGreen(),
                c.getBlue(),
                a
        );
    }

    static Graphics2D smooth(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        return g2;
    }
}
