
package cerevia.games;

public class AttentionTest extends FocusExercise {

    private final String[][] basicQuestions = {
        {"TARGET DETECTION",
         "How many times does A appear?\nB A C A D E A F G",
         "3"},

        {"NUMBER COUNTING",
         "Count the number of 5s:\n5 2 5 8 1 5 4 5",
         "4"},

        {"WORD OBSERVATION",
         "Which word is repeated?\nPEN BOOK BAG PEN BOX",
         "PEN"}
    };

    private final String[][] intermediateQuestions = {
        {"TARGET DETECTION",
         "How many times does A appear?\nB A C A D E A F G A H",
         "4"},

        {"SELECTIVE ATTENTION",
         "Count the number of 7s:\n7 1 7 3 9 7 2 5 7 8 6 7",
         "5"},

        {"ERROR DETECTION",
         "Which word is repeated?\nBOOK PEN TABLE CHAIR PEN CLOCK",
         "PEN"},

        {"CONCENTRATION",
         "How many times does 3 appear?\n3 8 1 3 5 3 9 2 3 7 4 3",
         "5"},

        {"DISTRACTION TEST",
         "Find the number that breaks the even-number pattern:\n2 4 6 8 11 12 14",
         "11"}
    };

    private final String[][] highQuestions = {
        {"ADVANCED COUNTING",
         "How many times does the letter M appear?\nM N M P Q M R S M T M",
         "5"},

        {"NUMBER DETECTION",
         "Count the number of 9s:\n9 3 6 9 1 9 4 7 9 2 9 5 9",
         "6"},

        {"WORD RECOGNITION",
         "Which word appears exactly three times?\nSUN MOON STAR SUN PLANET MOON SUN",
         "SUN"},

        {"PATTERN OBSERVATION",
         "Find the number that breaks the pattern:\n3 6 9 12 16 18 21",
         "16"},

        {"SYMBOL DETECTION",
         "How many @ symbols appear?\n# @ $ @ % & @ * @ # $",
         "4"},

        {"LETTER OBSERVATION",
         "Which letter appears most often?\nA B C A D B A C A",
         "A"},

        {"SEQUENCE ATTENTION",
         "How many numbers are greater than 5?\n2 8 4 9 1 7 3 6 5 10",
         "5"}
    };

    private String[][] selectedQuestions;

    public AttentionTest() {
        super("Attention Test");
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
                    "Select difficulty 1, 2 or 3."
                );
        }
    }

    public int getQuestionCount() {
        return selectedQuestions == null
                ? 0 : selectedQuestions.length;
    }

    public String getQuestionTitle(int index) {
        return selectedQuestions[index][0];
    }

    public String getQuestion(int index) {
        return selectedQuestions[index][1];
    }

    public String getCorrectAnswer(int index) {
        return selectedQuestions[index][2];
    }

    public boolean submitAnswer(int index, String answer) {

        boolean correct = answer != null &&
            answer.trim().equalsIgnoreCase(
                selectedQuestions[index][2]
            );

        checkAnswer(correct);

        return correct;
    }
}
