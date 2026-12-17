
package cerevia.games;

public abstract class FocusExercise {

    protected String exerciseName;
    protected int score;
    protected int correctAnswers;
    protected int incorrectAnswers;

    public FocusExercise(String exerciseName) {
        this.exerciseName = exerciseName;
        resetScore();
    }

    // Reset scores for a new attempt
    public void resetScore() {
        score = 0;
        correctAnswers = 0;
        incorrectAnswers = 0;
    }

    // Validate and record an answer
    protected void checkAnswer(boolean correct) {
        if (correct) {
            score++;
            correctAnswers++;
        } else {
            incorrectAnswers++;
        }
    }

    // Get exercise details
    public String getExerciseName() {
        return exerciseName;
    }

    public int getScore() {
        return score;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public int getIncorrectAnswers() {
        return incorrectAnswers;
    }

    public int getTotalQuestions() {
        return correctAnswers + incorrectAnswers;
    }

    public double getAccuracy() {
        int total = getTotalQuestions();

        if (total == 0) {
            return 0;
        }

        return (correctAnswers * 100.0) / total;
    }
}
