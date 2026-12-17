
package cerevia.games;

public class MemoryChallenge extends FocusExercise {

    private final String[] basicWords = {
        "APPLE", "RIVER", "PLANET"
    };

    private final String[] intermediateWords = {
        "APPLE", "RIVER", "PLANET",
        "GUITAR", "FLOWER"
    };

    private final String[] highWords = {
        "APPLE", "RIVER", "PLANET",
        "GUITAR", "FLOWER", "MOUNTAIN", "DIAMOND"
    };

    private String[] selectedWords;

    public MemoryChallenge() {
        super("Memory Challenge");
        setDifficulty(1);
    }

    public void setDifficulty(int level) {

        resetScore();

        switch (level) {

            case 1:
                selectedWords = basicWords.clone();
                break;

            case 2:
                selectedWords = intermediateWords.clone();
                break;

            case 3:
                selectedWords = highWords.clone();
                break;

            default:
                throw new IllegalArgumentException(
                    "Difficulty must be 1, 2 or 3."
                );
        }
    }

    public int getQuestionCount() {
        return selectedWords.length;
    }

    // Used during the memorisation phase
    public String[] getWordsToMemorize() {
        return selectedWords.clone();
    }

    // Used during the recall phase
    public boolean submitRecall(int index, String answer) {

        boolean correct = answer != null
                && answer.trim().equalsIgnoreCase(selectedWords[index]);

        checkAnswer(correct);

        return correct;
    }

    public String getCorrectWord(int index) {
        return selectedWords[index];
    }
}
