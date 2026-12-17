
package cerevia.games;

public class PatternRecognition extends FocusExercise {

    private final String[][] basicQuestions = {
        {"2, 4, 6, 8, ?", "10"},
        {"A, B, C, D, ?", "E"},
        {"5, 10, 15, 20, ?", "25"}
    };

    private final String[][] intermediateQuestions = {
        {"A, C, E, G, ?", "I"},
        {"AB, CD, EF, GH, ?", "IJ"},
        {"MONDAY, WEDNESDAY, FRIDAY, ?", "SUNDAY"},
        {"2, 6, 12, 20, ?", "30"},
        {"CAT, DOG, CAT, DOG, ?", "CAT"}
    };

    private final String[][] highQuestions = {
        {"AZ, BY, CX, ?", "DW"},
        {"1, 4, 9, 16, 25, ?", "36"},
        {"3, 6, 12, 24, ?", "48"},
        {"2, 3, 5, 8, 13, ?", "21"},
        {"Z, X, V, T, ?", "R"},
        {"1, 1, 2, 3, 5, 8, ?", "13"},
        {"1, 8, 27, 64, ?", "125"}
    };

    private String[][] selectedQuestions;

    public PatternRecognition() {
        super("Pattern Recognition");
    }

    // Select difficulty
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
                    "Select difficulty 1, 2 or 3."
                );
        }
    }

    // Get total questions
    public int getQuestionCount() {

        if (selectedQuestions == null) {
            return 0;
        }

        return selectedQuestions.length;
    }

    // Get question text
    public String getQuestion(int index) {

        return selectedQuestions[index][0];
    }

    // Validate answer and update score
    public boolean submitAnswer(int index, String answer) {

        boolean correct = answer != null &&
            answer.trim().equalsIgnoreCase(
                selectedQuestions[index][1]
            );

        checkAnswer(correct);

        return correct;
    }

    // Get correct answer for feedback
    public String getCorrectAnswer(int index) {

        return selectedQuestions[index][1];
    }
}
