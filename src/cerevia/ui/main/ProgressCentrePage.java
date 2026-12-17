
package cerevia.ui.main;

import static cerevia.ui.main.FocusTrainingPage.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import cerevia.model.GameResult;
import cerevia.service.FocusTrainingService;

public class ProgressCentrePage extends JPanel {

    private final int userId;

    public ProgressCentrePage(Runnable onBack, int userId) {

        super(new BorderLayout());

        this.userId = userId;

        // RETRIEVE LOGGED-IN USER'S GAME HISTORY
        FocusTrainingService service = new FocusTrainingService();

        List<GameResult> history =
                service.getGameHistory(this.userId);

        // CALCULATE OVERALL STATISTICS
        int totalGames = history.size();
        int totalQuestions = 0;
        int totalCorrect = 0;
        int totalIncorrect = 0;

        for (GameResult result : history) {

            totalQuestions += result.getTotalQuestions();
            totalCorrect += result.getCorrectAnswers();
            totalIncorrect += result.getIncorrectAnswers();
        }

        double accuracy = totalQuestions > 0
                ? (totalCorrect * 100.0) / totalQuestions
                : 0;

        // LEFT SIDE - SUMMARY
        JPanel summary = new JPanel();

        summary.setOpaque(false);

        summary.setLayout(new BoxLayout(
                summary, BoxLayout.Y_AXIS
        ));

        summary.add(label("YOUR ACTIVITY"));

        summary.add(Box.createVerticalStrut(12));

        summary.add(statCard(
                "Games Completed",
                String.valueOf(totalGames)
        ));

        summary.add(Box.createVerticalStrut(8));

        summary.add(statCard(
                "Questions Attempted",
                String.valueOf(totalQuestions)
        ));

        summary.add(Box.createVerticalStrut(8));

        summary.add(statCard(
                "Correct Answers",
                String.valueOf(totalCorrect)
        ));

        summary.add(Box.createVerticalStrut(8));

        summary.add(statCard(
                "Incorrect Answers",
                String.valueOf(totalIncorrect)
        ));

        summary.add(Box.createVerticalStrut(8));

        summary.add(statCard(
                "Overall Accuracy",
                String.format("%.1f%%", accuracy)
        ));

        // RIGHT SIDE - GAME HISTORY
        JPanel historyPanel = new JPanel();

        historyPanel.setOpaque(false);

        historyPanel.setLayout(new BoxLayout(
                historyPanel, BoxLayout.Y_AXIS
        ));

        JLabel heading = label("Recent Game Activity");

        heading.setFont(new Font(
                "Georgia", Font.BOLD, 27
        ));

        historyPanel.add(heading);

        historyPanel.add(Box.createVerticalStrut(12));

        JLabel description = new JLabel(
                "Your completed Focus Training sessions"
        );

        description.setFont(new Font(
                "Segoe UI", Font.PLAIN, 13
        ));

        description.setForeground(MUTED);

        historyPanel.add(description);

        historyPanel.add(Box.createVerticalStrut(25));

        if (history.isEmpty()) {

            JLabel empty = label(
                    "No games completed yet."
            );

            empty.setFont(new Font(
                    "Georgia", Font.PLAIN, 20
            ));

            historyPanel.add(empty);

            historyPanel.add(Box.createVerticalStrut(10));

            JLabel message = new JLabel(
                    "Complete your first Focus Training exercise "
                            + "to see your progress here."
            );

            message.setForeground(MUTED);

            message.setFont(new Font(
                    "Segoe UI", Font.PLAIN, 14
            ));

            historyPanel.add(message);

        } else {

            for (GameResult result : history) {

                historyPanel.add(createHistoryCard(result));

                historyPanel.add(
                        Box.createVerticalStrut(14)
                );
            }
        }

        // RIGHT HISTORY SCROLL PANE
        JScrollPane scrollPane = new JScrollPane(historyPanel);

        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);

        scrollPane.getViewport().setOpaque(false);

        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // FINAL LAYOUT
        add(new Backdrop(
                "Progress Centre",
                onBack,
                summary,
                scrollPane
        ), BorderLayout.CENTER);
    }

    // STATISTICS CARD
    private JPanel statCard(String title, String value) {

        Glass card = new Glass(
                new BorderLayout(0, 8), 16
        );

        JLabel heading = label(title);

        heading.setFont(new Font(
                "Segoe UI", Font.BOLD, 12
        ));

        JLabel number = new JLabel(value);

        number.setFont(new Font(
                "Georgia", Font.BOLD, 27
        ));

        number.setForeground(TEXT);

        card.add(heading, BorderLayout.NORTH);
        card.add(number, BorderLayout.CENTER);

        card.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, 95
        ));

        return card;
    }

    // RECENT GAME HISTORY CARD
    private JPanel createHistoryCard(GameResult result) {

        Glass card = new Glass(
                new BorderLayout(10, 10), 20
        );

        JPanel top = new JPanel(new BorderLayout());

        top.setOpaque(false);

        JLabel gameName = new JLabel(
                result.getGameName()
        );

        gameName.setFont(new Font(
                "Georgia", Font.BOLD, 20
        ));

        gameName.setForeground(TEXT);

        String[] levels = {
                "Basic", "Intermediate", "High"
        };

        int difficulty = result.getDifficulty();

        String level = (difficulty >= 1 && difficulty <= 3)
                ? levels[difficulty - 1]
                : "Unknown";

        JLabel difficultyLabel = label(level);

        top.add(gameName, BorderLayout.WEST);
        top.add(difficultyLabel, BorderLayout.EAST);

        JPanel details = new JPanel(
                new GridLayout(1, 3, 10, 5)
        );

        details.setOpaque(false);

        details.add(detail(
                "Score",
                result.getScore() + " / "
                        + result.getTotalQuestions()
        ));

        details.add(detail(
                "Correct",
                String.valueOf(result.getCorrectAnswers())
        ));

        details.add(detail(
                "Accuracy",
                String.format("%.0f%%", result.getAccuracy())
        ));

        card.add(top, BorderLayout.NORTH);
        card.add(details, BorderLayout.CENTER);

        card.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, 125
        ));

        return card;
    }

    // HISTORY DETAIL
    private JPanel detail(String title, String value) {

        JPanel panel = new JPanel();

        panel.setOpaque(false);

        panel.setLayout(new BoxLayout(
                panel, BoxLayout.Y_AXIS
        ));

        JLabel heading = new JLabel(title);

        heading.setFont(new Font(
                "Segoe UI", Font.PLAIN, 12
        ));

        heading.setForeground(MUTED);

        JLabel data = new JLabel(value);

        data.setFont(new Font(
                "Segoe UI", Font.BOLD, 15
        ));

        data.setForeground(LAVENDER);

        panel.add(heading);

        panel.add(Box.createVerticalStrut(5));

        panel.add(data);

        return panel;
    }
}
