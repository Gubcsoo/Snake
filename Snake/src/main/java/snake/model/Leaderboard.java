/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package snake.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author mihal
 */
public class Leaderboard {

    public static final int MAX_NAME_LENGTH = 50;

    private final HighScoreRepository repository;

    /**
     * Creates a new leaderboard backed by the given repository.
     *
     * @param repository the high score storage repository
     */
    public Leaderboard(HighScoreRepository repository) {
        this.repository = repository;
    }

    /**
     * Validates the player name and saves the score with the current timestamp.
     *
     * @param name the player's name
     * @param score the achieved score
     * @throws StorageException if saving to the repository fails
     */
    public void save(String name, int score) throws StorageException {
        if (!isValidName(name)) {
            throw new IllegalArgumentException("Invalid name: '" + name + "'");
        }
        repository.save(new HighScore(name.strip(), score, LocalDateTime.now()));
    }

    /**
     * Retrieves the top high scores with 1-based ranking.
     *
     * @param limit the maximum number of entries to return
     * @return the ranked list of top high scores
     * @throws StorageException if reading from the repository fails
     */
    public List<HighScoreDto> top(int limit) throws StorageException {
        if (limit <= 0) {
            throw new IllegalArgumentException("The limit must be positive: " + limit);
        }
        List<HighScore> best = repository.findTop(limit);
        List<HighScoreDto> result = new ArrayList<>();
        for (int i = 0; i < best.size(); i++) {
            result.add(toDto(i + 1, best.get(i)));
        }
        return result;
    }

    /**
     * Clears all entries from the leaderboard.
     *
     * @throws StorageException if clearing the repository fails
     */
    public void clear() throws StorageException {
        repository.deleteAll();
    }

    /**
     * Converts a HighScore entry into a ranked HighScoreDto.
     *
     * @param rank the 1-based rank
     * @param highScore the score entry to convert
     * @return the resulting DTO
     */
    static HighScoreDto toDto(int rank, HighScore highScore) {
        return new HighScoreDto(rank, highScore.name(), highScore.score(), highScore.createdAt());
    }

    /**
     * Checks whether the given player name is non-blank and within the allowed length.
     *
     * @param name the name to validate
     * @return true if the name is valid
     */
    public static boolean isValidName(String name) {
        return name != null && !name.isBlank() && name.strip().length() <= MAX_NAME_LENGTH;
    }

}