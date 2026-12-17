
package cerevia.games;

public class SequenceChallenge extends FocusExercise {

    private final String[][] basicQuestions = {
        {"1, 2, 3, 4, ?", "5"},
        {"5, 10, 15, 20, ?", "25"},
        {"2, 4, 6, 8, ?", "10"}
    };

    private final String[][] intermediateQuestions = {
        {"3, 7, 11, 15, ?", "19"},
        {"2, 4, 8, 16, ?", "32"},
        {"10, 20, 30, 40, ?", "50"},
        {"1, 1, 2, 3, 5, ?", "8"},
        {"81, 27, 9, 3, ?", "1"}
    };

    private final String[][] highQuestions = {
        {"3, 6, 12, 24, ?", "48"},
        {"1, 4, 9, 16, 25, ?", "36"},
        {"2, 6, 12, 20, 30, ?", "42"},
        {"100, 90, 81, 73, 66, ?", "60"},
        {"1, 2, 6, 24, 120, ?", "720"},
        {"2, 3, 5, 8, 13, 21, ?", "34"},
        {"1, 8, 27, 64, 125, ?", "216"}
    };

    private String[][] selectedQuestions;

    public SequenceChallenge() {
        super("Sequence Challenge");
        setDifficulty(1);
    }

    public void setDifficulty(int level) {

        resetScore();

        switch (level) {

            case 1:
                selectedQuestions = basicQuestions;
                break;

            case 2:
                selectedQuestions = intermediateQuestions;
                break;

            case 3:
                selectedQuestions = highQuestions;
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
        return selectedQuestions[index][0];
    }

    public String getCorrectAnswer(int index) {
        return selectedQuestions[index][1];
    }

    public boolean submitAnswer(int index, String answer) {

        boolean correct = answer != null
                && answer.trim().equals(getCorrectAnswer(index));

        checkAnswer(correct);

        return correct;
    }
}
