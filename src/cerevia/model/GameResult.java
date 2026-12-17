
package cerevia.model;

public class GameResult {

    private String gameName;
    private int difficulty;
    private int totalQuestions;
    private int correctAnswers;
    private int incorrectAnswers;
    private int score;
    private double accuracy;

    public GameResult(
            String gameName,
            int difficulty,
            int totalQuestions,
            int correctAnswers,
            int incorrectAnswers) {

        this.gameName = gameName;
        this.difficulty = difficulty;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
        this.incorrectAnswers = incorrectAnswers;
        this.score = correctAnswers;

        if (totalQuestions > 0) {
            this.accuracy =
                    (correctAnswers * 100.0) / totalQuestions;
        } else {
            this.accuracy = 0;
        }
    }

    public String getGameName() {
        return gameName;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public int getIncorrectAnswers() {
        return incorrectAnswers;
    }

    public int getScore() {
        return score;
    }

    public double getAccuracy() {
        return accuracy;
    }
}
