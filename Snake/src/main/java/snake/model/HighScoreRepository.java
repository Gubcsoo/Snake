/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package snake.model;

import java.util.List;

/**
 *
 * @author mihal
 */
public interface HighScoreRepository {

    /**
     * Persists a high score entry.
     *
     * @param highScore the entry to save
     * @throws StorageException if saving fails
     */
    void save(HighScore highScore) throws StorageException;

    /**
     * Returns the top high score entries up to the given limit.
     *
     * @param limit the maximum number of entries to return
     * @return the list of top high scores
     * @throws StorageException if querying fails
     */
    List<HighScore> findTop(int limit) throws StorageException;

    /**
     * Deletes all stored high score entries.
     *
     * @throws StorageException if deletion fails
     */
    void deleteAll() throws StorageException;

}