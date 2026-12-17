
package cerevia.ui.main;

import static cerevia.ui.main.FocusTrainingPage.*;

import javax.swing.*;
import java.awt.*;

import cerevia.model.GameResult;

public class GameResultPage extends JPanel {

    private final int userId;

    public GameResultPage(
            Runnable onBack,
            GameResult result,
            int userId) {

        super(new BorderLayout());

        this.userId = userId;

        String[] levels = {
            "Basic", "Intermediate", "High"
        };

        String summary = "Exercise: " + result.getGameName()
                + "\nDifficulty: " + levels[result.getDifficulty() - 1]
                + "\nTotal questions: " + result.getTotalQuestions()
                + "\nCorrect answers: " + result.getCorrectAnswers()
                + "\nIncorrect answers: " + result.getIncorrectAnswers()
                + String.format(
                        "%nAccuracy: %.0f%%",
                        result.getAccuracy()
                );

        JButton again = button("Train again");

        again.addActionListener(e ->
                go(this, new FocusTrainingPage(onBack, userId)));

        JButton dashboard = button("Back to Dashboard");

        dashboard.addActionListener(e -> onBack.run());

        add(new Backdrop(
                "Results",
                onBack,
                column(again, dashboard),
                column(
                        label("Exercise complete"),
                        text(
                                "Score: " + result.getScore()
                                + " / " + result.getTotalQuestions(),
                                new Font("Georgia", Font.BOLD, 36),
                                TEXT
                        ),
                        text(
                                summary,
                                new Font("Georgia", Font.PLAIN, 20),
                                TEXT
                        )
                )
        ));
    }
}
