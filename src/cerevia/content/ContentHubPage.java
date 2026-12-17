
package cerevia.content;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.*;
import javax.swing.text.*;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import cerevia.service.BookmarkService;

public class ContentHubPage extends JPanel {

    private static final Color NIGHT = new Color(7, 9, 26);
    private static final Color DEEP = new Color(17, 14, 48);
    private static final Color CARD = new Color(27, 28, 62);
    private static final Color VIOLET = new Color(124, 77, 255);
    private static final Color ELECTRIC = new Color(178, 92, 255);
    private static final Color LAVENDER = new Color(201, 184, 255);
    private static final Color TEXT = new Color(238, 236, 250);
    private static final Color MUTED = new Color(160, 163, 198);

    private final Path articlesPath =
            Paths.get(System.getProperty("user.dir"), "articles");

    // LOGGED-IN USER ID
    private final int userId;

    // BOOKMARK SERVICE
    private final BookmarkService bookmarkService =
            new BookmarkService();

    // CURRENT ARTICLE BOOKMARK DETAILS
    private String currentArticleTitle;
    private String currentCategory;
    private boolean bookmarked = false;

    // IMPORTANT: Initialize animations before creating animated components.
    private final List<Runnable> animations = new ArrayList<>();

    private final float[][] particles = new float[36][4];
    private final Timer timer = new Timer(40, e -> tick());

    private float phase;
    private float fade = 1f;
    private int scrollTarget = -1;

    // UI Components
    private final JComboBox<String> categoryCombo = new GlassCombo<>();
    private final JComboBox<ArticleItem> articleCombo = new GlassCombo<>();

    private final GradientButton exploreButton =
            new GradientButton("EXPLORE", true);

    private final GradientButton bookmarkButton =
            new GradientButton("\u2606  SAVE BOOKMARK", false);

    private final JLabel categoryLabel =
            label("Your reading space", Font.BOLD, 13, LAVENDER);

    private final JTextArea articleTitle = new JTextArea();
    private final JTextPane readerArea = new JTextPane();

    private JScrollPane scrollPane;
    private ReaderCard readerCard;

    public ContentHubPage(Runnable onBack, int userId) {

        this.userId = userId;

        setLayout(new BorderLayout(0, 18));
        setBorder(new EmptyBorder(18, 22, 22, 22));
        setBackground(NIGHT);

        Random random = new Random(7);

        for (float[] p : particles) {
            p[0] = random.nextFloat();
            p[1] = random.nextFloat();
            p[2] = 1.2f + random.nextFloat() * 2.4f;
            p[3] = 0.0004f + random.nextFloat() * 0.0009f;
        }

        add(createHeader(onBack), BorderLayout.NORTH);

        JPanel sidebar = createSidebar();
        readerCard = new ReaderCard();

        JPanel body = new JPanel(null) {

            @Override
            public void doLayout() {

                int gap = 18;

                int left = Math.max(
                        220,
                        Math.round(getWidth() * 0.20f)
                );

                sidebar.setBounds(
                        0, 0, left, getHeight()
                );

                readerCard.setBounds(
                        left + gap,
                        0,
                        Math.max(0, getWidth() - left - gap),
                        getHeight()
                );
            }
        };

        body.setOpaque(false);
        body.add(sidebar);
        body.add(readerCard);

        add(body, BorderLayout.CENTER);

        setPreferredSize(new Dimension(1100, 700));

        categoryCombo.addActionListener(
                e -> loadArticlesForSelectedCategory()
        );

        exploreButton.addActionListener(
                e -> exploreSelectedArticle()
        );

        bookmarkButton.addActionListener(
                e -> toggleBookmark()
        );

        exploreButton.setEnabled(false);
        bookmarkButton.setEnabled(false);

        showText(
                "Welcome to CEREVIA",
                "Your next discovery begins here.\n\n"
                + "Choose a category and an article, then select Explore.\n\n"
                + "Take your time. Read deeply. Learn something new."
        );

        loadCategories();
    }

    // ---------- BOOKMARK FUNCTIONALITY ----------

    private void updateBookmarkButton() {

        if (currentArticleTitle == null ||
                currentCategory == null) {

            bookmarked = false;
            bookmarkButton.setText("\u2606  SAVE BOOKMARK");
            bookmarkButton.setEnabled(false);

            return;
        }

        bookmarked = bookmarkService.isBookmarked(
                userId,
                currentArticleTitle,
                currentCategory
        );

        bookmarkButton.setText(
                bookmarked
                        ? "\u2605  BOOKMARKED"
                        : "\u2606  SAVE BOOKMARK"
        );

        bookmarkButton.setEnabled(true);
    }

    private void toggleBookmark() {

        if (currentArticleTitle == null ||
                currentCategory == null) {

            return;
        }

        boolean success;

        if (bookmarked) {

            success = bookmarkService.removeBookmark(
                    userId,
                    currentArticleTitle,
                    currentCategory
            );

            if (success) {

                bookmarked = false;

                bookmarkButton.setText(
                        "\u2606  SAVE BOOKMARK"
                );
            }

        } else {

            success = bookmarkService.addBookmark(
                    userId,
                    currentArticleTitle,
                    currentCategory
            );

            if (success) {

                bookmarked = true;

                bookmarkButton.setText(
                        "\u2605  BOOKMARKED"
                );
            }
        }

        if (!success) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to update bookmark.\n"
                            + "Please check your database connection and try again.",
                    "Bookmark Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ---------- Animation Lifecycle ----------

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

    private void tick() {

        if (!isShowing()) {
            return;
        }

        phase += 0.012f;

        for (float[] p : particles) {

            p[1] -= p[3];

            if (p[1] < -0.02f) {
                p[1] = 1.02f;
            }
        }

        fade = Math.min(1f, fade + 0.07f);

        if (scrollTarget >= 0 && scrollPane != null) {

            JScrollBar bar = scrollPane.getVerticalScrollBar();

            int diff = scrollTarget - bar.getValue();

            if (Math.abs(diff) <= 3) {

                bar.setValue(scrollTarget);
                scrollTarget = -1;

            } else {

                bar.setValue(
                        bar.getValue() + diff / 3
                        + Integer.signum(diff)
                );
            }
        }

        animations.forEach(Runnable::run);

        repaint();
    }

    // ---------- Ambient Background ----------

    @Override
    protected void paintComponent(Graphics g) {

        Graphics2D g2 = smooth(g);

        int w = getWidth();
        int h = getHeight();

        g2.setPaint(
                new GradientPaint(0, 0, NIGHT, w, h, DEEP)
        );

        g2.fillRect(0, 0, w, h);

        glow(
                g2,
                w * (0.18f + 0.06f * (float) Math.sin(phase * 0.7f)),
                h * 0.25f,
                w * 0.34f,
                VIOLET,
                75
        );

        glow(
                g2,
                w * 0.85f,
                h * (0.75f + 0.08f * (float) Math.cos(phase * 0.5f)),
                w * 0.32f,
                ELECTRIC,
                55
        );

        for (float[] p : particles) {

            int alpha = 45 + (int) (
                    35 * Math.sin(phase * 3 + p[0] * 20)
            );

            g2.setColor(alpha(LAVENDER, alpha));

            g2.fill(
                    new Ellipse2D.Float(
                            p[0] * w,
                            p[1] * h,
                            p[2],
                            p[2]
                    )
            );
        }

        g2.dispose();
    }

    private void glow(
            Graphics2D g2,
            float x,
            float y,
            float radius,
            Color color,
            int strength
    ) {

        if (radius <= 0) {
            return;
        }

        g2.setPaint(
                new RadialGradientPaint(
                        x,
                        y,
                        radius,
                        new float[]{0f, 1f},
                        new Color[]{
                                alpha(color, strength),
                                alpha(color, 0)
                        }
                )
        );

        g2.fill(
                new Ellipse2D.Float(
                        x - radius,
                        y - radius,
                        radius * 2,
                        radius * 2
                )
        );
    }

    // ---------- Header and Sidebar ----------

    private JPanel createHeader(Runnable onBack) {

        GlassPanel header = new GlassPanel(
                new BorderLayout(20, 0)
        );

        header.setBorder(
                new EmptyBorder(12, 16, 12, 22)
        );

        GradientButton back = new GradientButton(
                "\u2190  Back",
                false
        );

        back.addActionListener(e -> {

            if (onBack != null) {
                onBack.run();
            }
        });

        header.add(back, BorderLayout.WEST);

        header.add(
                label("CEREVIA", Font.BOLD, 26, TEXT),
                BorderLayout.CENTER
        );

        header.add(
                label("Content Hub 2.0", Font.PLAIN, 14, LAVENDER),
                BorderLayout.EAST
        );

        return header;
    }

    private JPanel createSidebar() {

        GlassPanel panel = new GlassPanel(null);

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setBorder(
                new EmptyBorder(26, 18, 22, 18)
        );

        stack(
                panel,
                label("Explore", Font.BOLD, 21, TEXT),
                8
        );

        stack(
                panel,
                label(
                        "<html>Less short-form.<br>More long-form.</html>",
                        Font.PLAIN,
                        13,
                        MUTED
                ),
                30
        );

        stack(
                panel,
                label("Category", Font.BOLD, 13, LAVENDER),
                8
        );

        stack(panel, categoryCombo, 22);

        stack(
                panel,
                label("Article", Font.BOLD, 13, LAVENDER),
                8
        );

        stack(panel, articleCombo, 28);

        stack(panel, exploreButton, 0);

        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private void stack(
            JPanel panel,
            JComponent component,
            int space
    ) {

        component.setAlignmentX(Component.LEFT_ALIGNMENT);

        component.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        component.getPreferredSize().height
                )
        );

        panel.add(component);
        panel.add(Box.createVerticalStrut(space));
    }

    // ---------- Article Loading ----------

    private void loadCategories() {

        categoryCombo.removeAllItems();

        if (!Files.isDirectory(articlesPath)) {

            showMessage(
                    "Articles folder not found:\n" + articlesPath
            );

            return;
        }

        try (Stream<Path> stream = Files.list(articlesPath)) {

            List<Path> categories = stream
                    .filter(Files::isDirectory)
                    .sorted()
                    .collect(Collectors.toList());

            for (Path category : categories) {

                categoryCombo.addItem(
                        category.getFileName().toString()
                );
            }

            if (categories.isEmpty()) {

                showMessage(
                        "No category folders found in:\n" + articlesPath
                );
            }

        } catch (IOException ex) {

            showMessage(
                    "Unable to load categories:\n" + ex.getMessage()
            );
        }
    }

    private void loadArticlesForSelectedCategory() {

        articleCombo.removeAllItems();
        exploreButton.setEnabled(false);

        String category =
                (String) categoryCombo.getSelectedItem();

        if (category == null) {
            return;
        }

        try (Stream<Path> stream =
                     Files.list(articlesPath.resolve(category))) {

            List<Path> files = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName()
                            .toString()
                            .toLowerCase()
                            .endsWith(".txt"))
                    .sorted()
                    .collect(Collectors.toList());

            for (Path file : files) {

                String title = file.getFileName()
                        .toString()
                        .replaceFirst("(?i)\\.txt$", "");

                articleCombo.addItem(
                        new ArticleItem(title, file)
                );
            }

            exploreButton.setEnabled(!files.isEmpty());

            if (files.isEmpty()) {

                showMessage(
                        "No articles available in this category."
                );
            }

        } catch (IOException ex) {

            showMessage(
                    "Unable to load articles:\n" + ex.getMessage()
            );
        }
    }

    private void exploreSelectedArticle() {

        ArticleItem selected =
                (ArticleItem) articleCombo.getSelectedItem();

        if (selected == null) {
            return;
        }

        try {

            String content = Files.readString(
                    selected.file,
                    StandardCharsets.UTF_8
            );

            currentArticleTitle = selected.title;
            currentCategory =
                    (String) categoryCombo.getSelectedItem();

            categoryLabel.setText(
                    currentCategory + "  /  Reading"
            );

            showText(selected.title, content);

            updateBookmarkButton();

        } catch (IOException ex) {

            showMessage(
                    "Unable to read this article:\n" + ex.getMessage()
            );
        }
    }

    private void showMessage(String message) {

        currentArticleTitle = null;
        currentCategory = null;
        bookmarked = false;

        bookmarkButton.setText("\u2606  SAVE BOOKMARK");
        bookmarkButton.setEnabled(false);

        categoryLabel.setText("Content Hub");

        showText(
                "Explore your knowledge",
                message
        );
    }

    private void showText(
            String title,
            String content
    ) {

        articleTitle.setText(title);
        readerArea.setText(content);

        SimpleAttributeSet spacing = new SimpleAttributeSet();

        StyleConstants.setLineSpacing(
                spacing,
                0.35f
        );

        StyledDocument document =
                readerArea.getStyledDocument();

        document.setParagraphAttributes(
                0,
                document.getLength() + 1,
                spacing,
                false
        );

        readerArea.setCaretPosition(0);

        scrollTarget = -1;
        fade = 0f;

        if (readerCard != null) {
            readerCard.revalidate();
        }

        SwingUtilities.invokeLater(() -> {

            if (scrollPane != null) {
                scrollPane.getVerticalScrollBar().setValue(0);
            }
        });
    }

    // ---------- Article Model ----------

    private static class ArticleItem {

        private final String title;
        private final Path file;

        ArticleItem(String title, Path file) {

            this.title = title;
            this.file = file;
        }

        @Override
        public String toString() {
            return title;
        }
    }

    // ---------- Glass Panel ----------

    private class GlassPanel extends JPanel {

        private float hover;

        GlassPanel(LayoutManager layout) {

            super(layout);

            setOpaque(false);

            animations.add(
                    () -> hover = ease(
                            hover,
                            getMousePosition(true) != null
                    )
            );
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = smooth(g);

            int w = getWidth();
            int h = getHeight();

            RoundRectangle2D shape =
                    new RoundRectangle2D.Float(
                            3, 3, w - 7, h - 7, 26, 26
                    );

            g2.setColor(alpha(CARD, 165));
            g2.fill(shape);

            g2.setPaint(
                    new GradientPaint(
                            0, 0,
                            new Color(255, 255, 255, 24),
                            0, Math.max(1, h / 2),
                            new Color(255, 255, 255, 0)
                    )
            );

            g2.fill(shape);

            float x = (phase * 90) % (w * 4f + 1) - w;

            g2.setPaint(
                    new GradientPaint(
                            x, 0,
                            alpha(LAVENDER, 0),
                            x + 120, 60,
                            alpha(LAVENDER, 12),
                            true
                    )
            );

            g2.clip(shape);

            g2.fill(
                    new Rectangle2D.Float(
                            x - 120, 0, 240, h
                    )
            );

            g2.setClip(g.getClip());

            paintGlow(g2, shape, hover);

            g2.dispose();
        }
    }

    // ---------- Reading Card ----------

    private class ReaderCard extends GlassPanel {

        ReaderCard() {

            super(null);

            articleTitle.setUI(new BasicTextAreaUI());
            articleTitle.setEditable(false);
            articleTitle.setFocusable(false);
            articleTitle.setOpaque(false);
            articleTitle.setLineWrap(true);
            articleTitle.setWrapStyleWord(true);
            articleTitle.setFont(
                    new Font("Georgia", Font.BOLD, 32)
            );
            articleTitle.setForeground(TEXT);

            readerArea.setUI(new BasicTextPaneUI());
            readerArea.setEditable(false);
            readerArea.setOpaque(false);
            readerArea.setFont(
                    new Font("Georgia", Font.PLAIN, 18)
            );
            readerArea.setForeground(TEXT);
            readerArea.setSelectionColor(VIOLET);
            readerArea.setSelectedTextColor(Color.WHITE);
            readerArea.setBorder(
                    new EmptyBorder(0, 0, 24, 12)
            );

            scrollPane = new JScrollPane(
                    readerArea,
                    ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                    ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
            );

            scrollPane.setBorder(null);
            scrollPane.setOpaque(false);

            scrollPane.getViewport().setOpaque(false);

            scrollPane.getViewport().setScrollMode(
                    JViewport.SIMPLE_SCROLL_MODE
            );

            styleScrollBar(
                    scrollPane.getVerticalScrollBar()
            );

            scrollPane.setWheelScrollingEnabled(false);

            scrollPane.addMouseWheelListener(e -> {

                JScrollBar bar =
                        scrollPane.getVerticalScrollBar();

                int from = scrollTarget < 0
                        ? bar.getValue()
                        : scrollTarget;

                int next = from + (int) Math.round(
                        e.getPreciseWheelRotation() * 90
                );

                scrollTarget = Math.max(
                        0,
                        Math.min(
                                next,
                                bar.getMaximum() - bar.getVisibleAmount()
                        )
                );
            });

            add(categoryLabel);
            add(bookmarkButton);
            add(articleTitle);
            add(scrollPane);
        }

        @Override
        public void doLayout() {

            int pad = Math.max(
                    34,
                    (getWidth() - 820) / 2
            );

            int width = Math.max(
                    1,
                    getWidth() - pad * 2
            );

            int buttonWidth = 174;

            categoryLabel.setBounds(
                    pad,
                    30,
                    Math.max(1, width - buttonWidth - 16),
                    36
            );

            bookmarkButton.setBounds(
                    pad + width - buttonWidth,
                    22,
                    buttonWidth,
                    42
            );

            articleTitle.setSize(
                    width,
                    Short.MAX_VALUE
            );

            int titleHeight =
                    articleTitle.getPreferredSize().height;

            articleTitle.setBounds(
                    pad,
                    78,
                    width,
                    titleHeight
            );

            int top = 78 + titleHeight + 26;

            scrollPane.setBounds(
                    pad,
                    top,
                    width,
                    Math.max(0, getHeight() - top - 22)
            );
        }

        @Override
        protected void paintChildren(Graphics g) {

            Graphics2D g2 =
                    (Graphics2D) g.create();

            g2.setComposite(
                    AlphaComposite.SrcOver.derive(fade)
            );

            super.paintChildren(g2);

            g2.setColor(alpha(VIOLET, 150));

            g2.fillRoundRect(
                    articleTitle.getX(),
                    scrollPane.getY() - 14,
                    64,
                    3,
                    3,
                    3
            );

            g2.dispose();
        }
    }

    // ---------- Gradient Button ----------

    private class GradientButton extends JButton {

        private float hover;

        GradientButton(
                String text,
                boolean primary
        ) {

            super(text);

            setUI(new BasicButtonUI());

            setFont(
                    new Font("Segoe UI", Font.BOLD, 14)
            );

            setForeground(Color.WHITE);
            setOpaque(false);
            setContentAreaFilled(false);
            setFocusPainted(false);

            setBorder(
                    new EmptyBorder(14, 22, 14, 22)
            );

            setCursor(
                    Cursor.getPredefinedCursor(
                            Cursor.HAND_CURSOR
                    )
            );

            putClientProperty("primary", primary);

            animations.add(
                    () -> hover = ease(
                            hover,
                            isEnabled() && (
                                    getModel().isRollover()
                                    || isFocusOwner()
                            )
                    )
            );
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = smooth(g);

            boolean primary = Boolean.TRUE.equals(
                    getClientProperty("primary")
            );

            RoundRectangle2D shape =
                    new RoundRectangle2D.Float(
                            3, 3,
                            getWidth() - 7,
                            getHeight() - 7,
                            18, 18
                    );

            int strength = !isEnabled()
                    ? 60
                    : primary
                    ? 205 + (int) (50 * hover)
                    : 50 + (int) (90 * hover);

            g2.setPaint(
                    new GradientPaint(
                            0, 0,
                            alpha(VIOLET, strength),
                            getWidth(),
                            getHeight(),
                            alpha(ELECTRIC, strength)
                    )
            );

            g2.fill(shape);

            if (getModel().isPressed()) {

                g2.setColor(
                        new Color(0, 0, 0, 60)
                );

                g2.fill(shape);
            }

            paintGlow(g2, shape, hover);

            g2.dispose();

            super.paintComponent(g);
        }
    }

    // ---------- Glass Dropdown ----------

    private class GlassCombo<E> extends JComboBox<E> {

        private float hover;

        GlassCombo() {

            setOpaque(false);

            setFont(
                    new Font("Segoe UI", Font.PLAIN, 14)
            );

            setForeground(TEXT);
            setBackground(CARD);

            setBorder(
                    new EmptyBorder(0, 0, 0, 0)
            );

            setPreferredSize(
                    new Dimension(180, 46)
            );

            setMinimumSize(
                    new Dimension(100, 46)
            );

            setCursor(
                    Cursor.getPredefinedCursor(
                            Cursor.HAND_CURSOR
                    )
            );

            setUI(new BasicComboBoxUI() {

                @Override
                protected JButton createArrowButton() {

                    JButton button = new JButton();
                    button.setVisible(false);

                    return button;
                }

                @Override
                protected ComboPopup createPopup() {

                    BasicComboPopup popup =
                            new BasicComboPopup(comboBox) {

                        @Override
                        protected JScrollPane createScroller() {

                            JScrollPane scroller =
                                    super.createScroller();

                            styleScrollBar(
                                    scroller.getVerticalScrollBar()
                            );

                            scroller.getViewport().setBackground(CARD);

                            return scroller;
                        }
                    };

                    popup.setBorder(
                            BorderFactory.createLineBorder(VIOLET)
                    );

                    popup.getList().setBackground(CARD);

                    return popup;
                }

                @Override
                public void paint(
                        Graphics g,
                        JComponent c
                ) {

                    Graphics2D g2 = smooth(g);

                    int w = c.getWidth();
                    int h = c.getHeight();

                    RoundRectangle2D shape =
                            new RoundRectangle2D.Float(
                                    3, 3,
                                    w - 7,
                                    h - 7,
                                    16, 16
                            );

                    g2.setColor(alpha(NIGHT, 190));
                    g2.fill(shape);

                    paintGlow(g2, shape, hover);

                    g2.setColor(LAVENDER);

                    g2.setStroke(
                            new BasicStroke(
                                    2f,
                                    BasicStroke.CAP_ROUND,
                                    BasicStroke.JOIN_ROUND
                            )
                    );

                    g2.drawPolyline(
                            new int[]{
                                    w - 26,
                                    w - 21,
                                    w - 16
                            },
                            new int[]{
                                    h / 2 - 2,
                                    h / 2 + 3,
                                    h / 2 - 2
                            },
                            3
                    );

                    g2.setFont(c.getFont());
                    g2.setColor(TEXT);

                    Object item = comboBox.getSelectedItem();

                    FontMetrics fm = g2.getFontMetrics();

                    String text =
                            SwingUtilities.layoutCompoundLabel(
                                    fm,
                                    item == null
                                            ? "None available"
                                            : item.toString(),
                                    null,
                                    SwingConstants.CENTER,
                                    SwingConstants.LEFT,
                                    SwingConstants.CENTER,
                                    SwingConstants.RIGHT,
                                    new Rectangle(
                                            14, 0,
                                            Math.max(0, w - 48),
                                            h
                                    ),
                                    new Rectangle(),
                                    new Rectangle(),
                                    0
                            );

                    g2.drawString(
                            text,
                            14,
                            (h - fm.getHeight()) / 2 + fm.getAscent()
                    );

                    g2.dispose();
                }
            });

            setRenderer(
                    new DefaultListCellRenderer() {

                @Override
                public Component getListCellRendererComponent(
                        JList<?> list,
                        Object value,
                        int index,
                        boolean selected,
                        boolean focus
                ) {

                    super.getListCellRendererComponent(
                            list,
                            value,
                            index,
                            selected,
                            focus
                    );

                    setBorder(
                            new EmptyBorder(9, 14, 9, 14)
                    );

                    setBackground(
                            selected ? VIOLET : CARD
                    );

                    setForeground(TEXT);

                    setToolTipText(
                            value == null
                                    ? null
                                    : value.toString()
                    );

                    return this;
                }
            });

            animations.add(
                    () -> hover = ease(
                            hover,
                            getMousePosition(true) != null
                                    || isPopupVisible()
                                    || isFocusOwner()
                    )
            );
        }
    }

    // ---------- Helpers ----------

    private static void styleScrollBar(JScrollBar bar) {

        bar.setUI(new BasicScrollBarUI() {

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return emptyButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return emptyButton();
            }

            @Override
            protected void paintTrack(
                    Graphics g,
                    JComponent c,
                    Rectangle r
            ) {
                // Transparent track.
            }

            @Override
            protected void paintThumb(
                    Graphics g,
                    JComponent c,
                    Rectangle r
            ) {

                Graphics2D g2 = smooth(g);

                g2.setColor(
                        alpha(
                                LAVENDER,
                                isThumbRollover() ? 170 : 90
                        )
                );

                g2.fillRoundRect(
                        r.x + 2,
                        r.y,
                        r.width - 4,
                        r.height,
                        8,
                        8
                );

                g2.dispose();
            }
        });

        bar.setOpaque(false);

        bar.setPreferredSize(
                new Dimension(10, 0)
        );

        bar.setUnitIncrement(18);
    }

    private static JButton emptyButton() {

        JButton button = new JButton();

        button.setPreferredSize(
                new Dimension(0, 0)
        );

        return button;
    }

    private static void paintGlow(
            Graphics2D g2,
            Shape shape,
            float amount
    ) {

        for (int width = 6; width >= 2; width -= 2) {

            g2.setStroke(
                    new BasicStroke(width)
            );

            g2.setColor(
                    alpha(
                            ELECTRIC,
                            (int) (amount * (48 - width * 6))
                    )
            );

            g2.draw(shape);
        }

        g2.setStroke(new BasicStroke(1f));

        g2.setColor(
                alpha(
                        LAVENDER,
                        55 + (int) (110 * amount)
                )
        );

        g2.draw(shape);
    }

    private static float ease(
            float current,
            boolean active
    ) {

        return current + (
                (active ? 1f : 0f) - current
        ) * 0.2f;
    }

    private static Color alpha(
            Color c,
            int a
    ) {

        return new Color(
                c.getRed(),
                c.getGreen(),
                c.getBlue(),
                Math.max(0, Math.min(255, a))
        );
    }

    private static Graphics2D smooth(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );

        return g2;
    }

    private static JLabel label(
            String text,
            int style,
            int size,
            Color color
    ) {

        JLabel label = new JLabel(text);

        label.setFont(
                new Font("Segoe UI", style, size)
        );

        label.setForeground(color);

        return label;
    }
}
