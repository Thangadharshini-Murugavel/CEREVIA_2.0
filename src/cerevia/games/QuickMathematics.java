
package cerevia.games;

public class QuickMathematics extends FocusExercise {

    private final int[][] basicQuestions = {
        {8, 4, 12},
        {9, 3, 27},
        {20, 5, 4}
    };

    private final String[] basicOperators = {
        "+", "×", "÷"
    };

    private final int[][] intermediateQuestions = {
        {25, 15, 40},
        {12, 8, 96},
        {144, 12, 12},
        {75, 25, 50},
        {15, 15, 225}
    };

    private final String[] intermediateOperators = {
        "+", "×", "÷", "-", "×"
    };

    private final int[][] highQuestions = {
        {125, 25, 150},
        {18, 12, 216},
        {225, 15, 15},
        {250, 75, 175},
        {24, 16, 384},
        {360, 12, 30},
        {45, 15, 3}
    };

    private final String[] highOperators = {
        "+", "×", "÷", "-", "×", "÷", "÷"
    };

    private int[][] selectedQuestions;
    private String[] selectedOperators;

    public QuickMathematics() {
        super("Quick Mathematics");
        setDifficulty(1);
    }

    public void setDifficulty(int level) {

        resetScore();

        switch (level) {

            case 1:
                selectedQuestions = basicQuestions;
                selectedOperators = basicOperators;
                break;

            case 2:
                selectedQuestions = intermediateQuestions;
                selectedOperators = intermediateOperators;
                break;

            case 3:
                selectedQuestions = highQuestions;
                selectedOperators = highOperators;
                break;

            default:
                throw new IllegalArgumentException(
                    "Difficulty must be 1, 2 or 3."
                );
        }
    }

    public int getQuestionCount() {
        return selectedQuestions.length;
    }

    public String getQuestion(int index) {

        return selectedQuestions[index][0] + " "
                + selectedOperators[index] + " "
                + selectedQuestions[index][1] + " = ?";
    }

    public int getCorrectAnswer(int index) {
        return selectedQuestions[index][2];
    }

    public boolean submitAnswer(int index, String answer) {

        boolean correct = false;

        try {
            int userAnswer = Integer.parseInt(answer.trim());

            correct = userAnswer == getCorrectAnswer(index);

        } catch (NumberFormatException e) {
            correct = false;
        }

        checkAnswer(correct);

        return correct;
    }
}
