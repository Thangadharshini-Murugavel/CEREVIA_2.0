
package cerevia.service;

import cerevia.games.*;
import cerevia.model.GameResult;
import cerevia.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class FocusTrainingService {

    // CREATE GAME
    public FocusExercise createGame(String gameName, int difficulty) {

        FocusExercise game;

        switch (gameName) {

            case "Memory Challenge":
                game = new MemoryChallenge();
                break;

            case "Pattern Recognition":
                game = new PatternRecognition();
                break;

            case "Attention Test":
                game = new AttentionTest();
                break;

            case "Logical Thinking":
                game = new LogicalThinking();
                break;

            case "Quick Mathematics":
                game = new QuickMathematics();
                break;

            case "Sequence Challenge":
                game = new SequenceChallenge();
                break;

            default:
                throw new IllegalArgumentException(
                    "Invalid game selected: " + gameName
                );
        }

        setGameDifficulty(game, difficulty);

        return game;
    }

    // SET DIFFICULTY
    private void setGameDifficulty(
            FocusExercise game, int difficulty) {

        if (game instanceof MemoryChallenge) {
            ((MemoryChallenge) game).setDifficulty(difficulty);

        } else if (game instanceof PatternRecognition) {
            ((PatternRecognition) game).setDifficulty(difficulty);

        } else if (game instanceof AttentionTest) {
            ((AttentionTest) game).setDifficulty(difficulty);

        } else if (game instanceof LogicalThinking) {
            ((LogicalThinking) game).setDifficulty(difficulty);

        } else if (game instanceof QuickMathematics) {
            ((QuickMathematics) game).setDifficulty(difficulty);

        } else if (game instanceof SequenceChallenge) {
            ((SequenceChallenge) game).setDifficulty(difficulty);
        }
    }

    // CREATE GAME RESULT
    public GameResult createResult(
            FocusExercise game, int difficulty) {

        return new GameResult(
            game.getExerciseName(),
            difficulty,
            game.getTotalQuestions(),
            game.getCorrectAnswers(),
            game.getIncorrectAnswers()
        );
    }

    // SAVE GAME RESULT TO DATABASE
    public boolean saveResult(int userId, GameResult result) {

        String sql = "INSERT INTO game_results "
                + "(user_id, game_name, difficulty, total_questions, "
                + "correct_answers, accuracy) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            if (connection == null) {
                System.out.println("Database connection unavailable.");
                return false;
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                String[] levels = {
                    "Basic", "Intermediate", "High"
                };

                int difficulty = result.getDifficulty();

                if (difficulty < 1 || difficulty > 3) {
                    throw new IllegalArgumentException(
                            "Invalid difficulty level."
                    );
                }

                statement.setInt(1, userId);
                statement.setString(2, result.getGameName());
                statement.setString(3, levels[difficulty - 1]);
                statement.setInt(4, result.getTotalQuestions());
                statement.setInt(5, result.getCorrectAnswers());
                statement.setDouble(6, result.getAccuracy());

                int rows = statement.executeUpdate();

                return rows > 0;
            }

        } catch (SQLException e) {

            System.out.println("Unable to save game result.");
            e.printStackTrace();

            return false;
        }
    }

    // GET GAME HISTORY FOR LOGGED-IN USER
    public List<GameResult> getGameHistory(int userId) {

        List<GameResult> history = new ArrayList<>();

        String sql = "SELECT game_name, difficulty, total_questions, "
                + "correct_answers "
                + "FROM game_results "
                + "WHERE user_id = ? "
                + "ORDER BY played_at DESC";

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            if (connection == null) {
                return history;
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, userId);

                try (ResultSet resultSet =
                             statement.executeQuery()) {

                    while (resultSet.next()) {

                        String gameName =
                                resultSet.getString("game_name");

                        String difficultyName =
                                resultSet.getString("difficulty");

                        int difficulty;

                        if ("Basic".equalsIgnoreCase(difficultyName)) {
                            difficulty = 1;

                        } else if ("Intermediate".equalsIgnoreCase(
                                difficultyName)) {
                            difficulty = 2;

                        } else if ("High".equalsIgnoreCase(
                                difficultyName)) {
                            difficulty = 3;

                        } else {
                            difficulty = 1;
                        }

                        int total =
                                resultSet.getInt("total_questions");

                        int correct =
                                resultSet.getInt("correct_answers");

                        int incorrect = total - correct;

                        GameResult gameResult = new GameResult(
                                gameName,
                                difficulty,
                                total,
                                correct,
                                incorrect
                        );

                        history.add(gameResult);
                    }
                }
            }

        } catch (SQLException e) {

            System.out.println("Unable to retrieve game history.");
            e.printStackTrace();
        }

        return history;
    }
}
