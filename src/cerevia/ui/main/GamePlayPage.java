
package cerevia.ui.main;

import static cerevia.ui.main.FocusTrainingPage.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicTextFieldUI;
import java.awt.*;

import cerevia.games.*;
import cerevia.model.GameResult;
import cerevia.service.FocusTrainingService;

public class GamePlayPage extends JPanel {

    private final Runnable onBack;
    private final int userId;
    private final FocusExercise game;
    private final int difficulty;
    private final int total;

    private final JLabel progress = label("");
    private final JLabel scoreLabel = label("Score: 0");
    private final JTextArea title = text("", new Font("Georgia", Font.BOLD, 30), TEXT);
    private final JTextArea question = text("", new Font("Georgia", Font.PLAIN, 21), TEXT);
    private final JTextArea feedback = text("", new Font("Segoe UI", Font.BOLD, 15), LAVENDER);
    private final JTextField answer = new JTextField();
    private final JButton action = button("Submit answer");

    private Timer countdown;
    private int index;
    private int seconds;
    private boolean answered;

    public GamePlayPage(
            Runnable onBack, int userId,
            FocusExercise game, int difficulty) {

        super(new BorderLayout());

        this.onBack = onBack;
        this.userId = userId;
        this.game = game;
        this.difficulty = difficulty;
        this.total = questionCount();

        answer.setUI(new BasicTextFieldUI());
        answer.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        answer.setBackground(NIGHT);
        answer.setForeground(TEXT);
        answer.setCaretColor(TEXT);
        answer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(VIOLET),
                new EmptyBorder(12, 14, 12, 14)));

        answer.addActionListener(e -> action.doClick());
        action.addActionListener(e -> advance());

        JButton quit = button("Quit exercise");
        quit.addActionListener(e ->
                go(this, new FocusTrainingPage(onBack, userId)));

        add(new Backdrop(game.getExerciseName(), onBack,
                column(progress, scoreLabel, quit),
                column(title, question, answer, action, feedback)));

        if (game instanceof MemoryChallenge) {
            memorise((MemoryChallenge) game);
        } else {
            showQuestion();
        }
    }

    private void memorise(MemoryChallenge memory) {
        seconds = total * 2;
        progress.setText("Memorise " + total + " words");
        title.setText("Memorise these words in order");
        question.setText(String.join("\n", memory.getWordsToMemorize()));
        answer.setVisible(false);
        action.setVisible(false);
        feedback.setText("Hiding in " + seconds + " seconds");

        countdown = new Timer(1000, e -> {
            seconds--;
            feedback.setText("Hiding in " + seconds + " seconds");

            if (seconds <= 0) {
                countdown.stop();
                showQuestion();
            }
        });

        countdown.start();
    }

    private void showQuestion() {
        answered = false;
        progress.setText("Question " + (index + 1) + " of " + total);

        title.setText(game instanceof AttentionTest
                ? ((AttentionTest) game).getQuestionTitle(index)
                : "Question " + (index + 1));

        question.setText(questionText());
        feedback.setText("Type a short answer, then press Enter.");
        answer.setText("");
        answer.setEditable(true);
        answer.setVisible(true);
        action.setText("Submit answer");
        action.setVisible(true);

        revalidate();
        SwingUtilities.invokeLater(answer::requestFocusInWindow);
    }

    private void advance() {

        if (answered) {

            if (++index < total) {
                showQuestion();
            } else {
                finishGame();
            }

            return;
        }

        String value = answer.getText().trim();

        if (value.isEmpty()) {
            feedback.setText("Enter an answer first.");
            return;
        }

        boolean correct = submit(value);

        answered = true;
        answer.setEditable(false);

        scoreLabel.setText("Score: " + game.getScore());

        feedback.setText(correct
                ? "Correct!"
                : "Not quite. Correct answer: " + correctAnswer());

        action.setText(index + 1 < total
                ? "Next question"
                : "See results");
    }

    // FINISH GAME AND SAVE RESULT
    private void finishGame() {

        FocusTrainingService service = new FocusTrainingService();

        GameResult result = service.createResult(game, difficulty);

        boolean saved = service.saveResult(userId, result);

        if (!saved) {
            JOptionPane.showMessageDialog(
                    this,
                    "Your game result could not be saved.\n"
                    + "You can still view your score.",
                    "Save Error",
                    JOptionPane.WARNING_MESSAGE
            );
        }

        go(this, new GameResultPage(onBack, result, userId));
    }

    @Override
    public void removeNotify() {
        if (countdown != null) {
            countdown.stop();
        }
        super.removeNotify();
    }

    // ---------- Existing game logic ----------

    private int questionCount() {
        if (game instanceof MemoryChallenge) return ((MemoryChallenge) game).getQuestionCount();
        if (game instanceof PatternRecognition) return ((PatternRecognition) game).getQuestionCount();
        if (game instanceof AttentionTest) return ((AttentionTest) game).getQuestionCount();
        if (game instanceof LogicalThinking) return ((LogicalThinking) game).getQuestionCount();
        if (game instanceof QuickMathematics) return ((QuickMathematics) game).getQuestionCount();
        return ((SequenceChallenge) game).getQuestionCount();
    }

    private String questionText() {
        if (game instanceof MemoryChallenge) return "What was word number " + (index + 1) + "?";
        if (game instanceof PatternRecognition) return ((PatternRecognition) game).getQuestion(index);
        if (game instanceof AttentionTest) return ((AttentionTest) game).getQuestion(index);
        if (game instanceof LogicalThinking) return ((LogicalThinking) game).getQuestion(index);
        if (game instanceof QuickMathematics) return ((QuickMathematics) game).getQuestion(index);
        return ((SequenceChallenge) game).getQuestion(index);
    }

    private boolean submit(String value) {
        if (game instanceof MemoryChallenge) return ((MemoryChallenge) game).submitRecall(index, value);
        if (game instanceof PatternRecognition) return ((PatternRecognition) game).submitAnswer(index, value);
        if (game instanceof AttentionTest) return ((AttentionTest) game).submitAnswer(index, value);
        if (game instanceof LogicalThinking) return ((LogicalThinking) game).submitAnswer(index, value);
        if (game instanceof QuickMathematics) return ((QuickMathematics) game).submitAnswer(index, value);
        return ((SequenceChallenge) game).submitAnswer(index, value);
    }

    private String correctAnswer() {
        if (game instanceof MemoryChallenge) return ((MemoryChallenge) game).getCorrectWord(index);
        if (game instanceof PatternRecognition) return ((PatternRecognition) game).getCorrectAnswer(index);
        if (game instanceof AttentionTest) return ((AttentionTest) game).getCorrectAnswer(index);
        if (game instanceof LogicalThinking) return ((LogicalThinking) game).getCorrectAnswer(index);
        if (game instanceof QuickMathematics) {
            return String.valueOf(((QuickMathematics) game).getCorrectAnswer(index));
        }
        return ((SequenceChallenge) game).getCorrectAnswer(index);
    }
}
