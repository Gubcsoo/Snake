/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.snake;

/**
 *
 * @author mihal
 */
import javax.swing.SwingUtilities;
import snake.db.JdbcHighScoreRepository;
import snake.model.Leaderboard;
import snake.view.SnakeGUI;

public class Snake {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JdbcHighScoreRepository repository = new JdbcHighScoreRepository();
            Leaderboard leaderboard = new Leaderboard(repository);
            new SnakeGUI(leaderboard);
        });
    }
}