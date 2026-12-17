
package cerevia.games;

public class LogicalThinking extends FocusExercise {

    private final String[][] basicQuestions = {
        {"A basket has 5 apples. You take 2. How many apples do you have?",
         "2"},

        {"What comes next: 2, 4, 6, 8, __?",
         "10"},

        {"If today is Monday, what day will it be after 2 days?",
         "WEDNESDAY"}
    };

    private final String[][] intermediateQuestions = {
        {"If all roses are flowers and some flowers fade quickly, must all roses fade quickly?",
         "NO"},

        {"A farmer has 10 sheep. All but 3 run away. How many remain?",
         "3"},

        {"What comes once in a minute, twice in a moment, but never in a thousand years?",
         "M"},

        {"If you overtake the person in second place in a race, what position are you in?",
         "SECOND"},

        {"Which is heavier: 1 kg of iron or 1 kg of cotton?",
         "SAME"}
    };

    private final String[][] highQuestions = {
        {"A clock takes 5 seconds to strike 6 times. How long will it take to strike 12 times?",
         "11"},

        {"Two fathers and two sons go fishing. Each catches one fish, but only 3 fish are caught. How is this possible?",
         "GRANDFATHER, FATHER AND SON"},

        {"A man looks at a photograph and says, 'Brothers and sisters I have none, but that man's father is my father's son.' Who is in the photograph?",
         "HIS SON"},

        {"If 5 machines make 5 products in 5 minutes, how long will 100 machines take to make 100 products?",
         "5"},

        {"A plane crashes on the border of two countries. Where should the survivors be buried?",
         "NOWHERE"},

        {"You have 3 switches outside a closed room. Only one controls a bulb inside. You can enter the room only once. How can you identify the correct switch?",
         "HEAT"},

        {"A doctor gives you 3 tablets and tells you to take one every 30 minutes. How long will the tablets last?",
         "60"}
    };

    private String[][] selectedQuestions;

    public LogicalThinking() {
        super("Logical Thinking");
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

    public String getQuestion(int index) {
        return selectedQuestions[index][0];
    }

    public String getCorrectAnswer(int index) {
        return selectedQuestions[index][1];
    }

    public boolean submitAnswer(int index, String answer) {

        if (answer == null) {
            answer = "";
        }

        String userAnswer = answer.trim().toUpperCase();
        String expectedAnswer = selectedQuestions[index][1];

        boolean correct = userAnswer.equalsIgnoreCase(expectedAnswer);

        // Preserve original flexible validation
        if (selectedQuestions == highQuestions && index == 1) {
            correct = userAnswer.contains("GRANDFATHER")
                    && userAnswer.contains("FATHER")
                    && userAnswer.contains("SON");
        }

        checkAnswer(correct);

        return correct;
    }
}
