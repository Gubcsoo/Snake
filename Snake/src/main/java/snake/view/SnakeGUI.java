/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package snake.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Random;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import snake.model.Direction;
import snake.model.Game;
import snake.model.HighScoreDto;
import snake.model.Leaderboard;
import snake.model.Level;
import snake.model.StorageException;

/**
 *
 * @author mihal
 */
public class SnakeGUI {

    private static final int TOP = 10;
    private static final int TICK_MS = 340;
    private static final int BOARD_ROWS = 15;
    private static final int BOARD_COLS = 17;
    private static final int ROCK_COUNT = 10;

    private final JFrame frame;
    private final GamePanel gamePanel;
    private final JLabel scoreLabel = new JLabel();
    private final JLabel timeLabel = new JLabel();
    private final Timer timer;
    private final Leaderboard leaderboard;
    private final Random random = new Random();
    private Game game;
    private int ticks;
    
    /**
     * Initializes and displays the main game window, menu bar, status bar, and game loop timer.
     *
     * @param leaderboard the leaderboard used to save and query high scores
     */
    public SnakeGUI(Leaderboard leaderboard) {
        this.leaderboard = leaderboard;
        this.game = createNewGame();

        frame = new JFrame("Snake");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setJMenuBar(createMenuBar());

        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        statusBar.add(scoreLabel);
        statusBar.add(timeLabel);
        frame.add(statusBar, BorderLayout.NORTH);

        gamePanel = new GamePanel(game);
        frame.add(gamePanel, BorderLayout.CENTER);
        
        setupKeyBindings();
        
        timer = new Timer(TICK_MS, e -> tick());

        refreshStatus();
        frame.pack();
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        timer.start();
    }

    /**
     * Creates a new game instance with a freshly generated random level and resets the tick counter.
     *
     * @return the new game instance
     */
    private Game createNewGame() {
        ticks = 0;
        Level level = Level.generateRandom(BOARD_ROWS, BOARD_COLS, ROCK_COUNT, random);
        return new Game(level, random);
    }
    
    /**
     * Builds the menu bar containing the Game and Leaderboard menus.
     *
     * @return the configured menu bar
     */
    private JMenuBar createMenuBar() {
        int shortcut = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        JMenu gameMenu = new JMenu("Game");
        gameMenu.setMnemonic(KeyEvent.VK_G);

        JMenuItem newGame = new JMenuItem("New game");
        newGame.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, shortcut));
        newGame.addActionListener(e -> newGame());
        gameMenu.add(newGame);
        
        gameMenu.addSeparator();

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, shortcut));
        exitItem.addActionListener(e -> System.exit(0));
        gameMenu.add(exitItem);

        JMenu leaderboardMenu = new JMenu("Leaderboard");
        leaderboardMenu.setMnemonic(KeyEvent.VK_L);

        JMenuItem highScoresItem = new JMenuItem("Top 10 high scores");
        highScoresItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, shortcut));
        highScoresItem.addActionListener(e -> showHighScores());
        leaderboardMenu.add(highScoresItem);

        JMenuBar menuBar = new JMenuBar();
        menuBar.add(gameMenu);
        menuBar.add(leaderboardMenu);
        return menuBar;
    }
    
    /**
     * Registers arrow and WASD key bindings for controlling the snake's direction.
     */
    private void setupKeyBindings() {
        InputMap inputMap = gamePanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = gamePanel.getActionMap();

        bindDirection(inputMap, actionMap, KeyEvent.VK_UP, "UP", Direction.UP);
        bindDirection(inputMap, actionMap, KeyEvent.VK_W, "UP", Direction.UP);
        bindDirection(inputMap, actionMap, KeyEvent.VK_DOWN, "DOWN", Direction.DOWN);
        bindDirection(inputMap, actionMap, KeyEvent.VK_S, "DOWN", Direction.DOWN);
        bindDirection(inputMap, actionMap, KeyEvent.VK_LEFT, "LEFT", Direction.LEFT);
        bindDirection(inputMap, actionMap, KeyEvent.VK_A, "LEFT", Direction.LEFT);
        bindDirection(inputMap, actionMap, KeyEvent.VK_RIGHT, "RIGHT", Direction.RIGHT);
        bindDirection(inputMap, actionMap, KeyEvent.VK_D, "RIGHT", Direction.RIGHT);
    }

    /**
     * Binds a single key code to a movement direction action.
     *
     * @param inputMap the component input map
     * @param actionMap the component action map
     * @param keyCode the key code to bind
     * @param actionKey the unique action identifier
     * @param dir the direction to apply when pressed
     */
    private void bindDirection(InputMap inputMap, ActionMap actionMap, int keyCode, String actionKey, Direction dir) {
        inputMap.put(KeyStroke.getKeyStroke(keyCode, 0), actionKey);
        actionMap.put(actionKey, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                game.changeDirection(dir);
            }
        });
    }

    /**
     * Advances the game by one tick, refreshes the view, and handles game over if reached.
     */
    private void tick() {
        game.tick();
        if (!game.isGameOver()) {
            ticks++;
        }

        gamePanel.repaint();
        refreshStatus();

        if (game.isGameOver()) {
            timer.stop();
            gameOver();
        }
    }

    /**
     * Updates the score and elapsed time labels in the status bar.
     */
    private void refreshStatus() {
        scoreLabel.setText("Score: " + game.getScore());
        long seconds = ((long) ticks * TICK_MS) / 1000;
        timeLabel.setText(String.format("Time: %d:%02d", seconds / 60, seconds % 60));
    }

    /**
     * Handles the end of a game by prompting for the player's name, saving the score,
     * showing the high scores, and starting a new game.
     */
    private void gameOver() {
        String name = askName();
        if (name != null) {
            try {
                leaderboard.save(name, game.getScore());
            } catch (StorageException e) {
                showDatabaseError(e);
            }
        }
        showHighScores();
        newGame();
    }

    /**
     * Prompts the user for a valid player name via an input dialog.
     *
     * @return the trimmed valid name, or null if the user canceled
     */
    private String askName() {
        String message = "Game over! You collected " + game.getScore() + " pearls in "
                + timeLabel.getText().substring("Time: ".length()) + ".\nYour name:";
        while (true) {
            String name = JOptionPane.showInputDialog(frame, message, "Game over", JOptionPane.PLAIN_MESSAGE);
            if (name == null) {
                return null;
            }
            if (Leaderboard.isValidName(name)) {
                return name.strip();
            }
            message = "Please enter a name (1-" + Leaderboard.MAX_NAME_LENGTH + " characters):";
        }
    }

    /**
     * Pauses the game and displays the top 10 high scores dialog.
     */
    private void showHighScores() {
        boolean wasRunning = timer.isRunning();
        timer.stop();
        try {
            List<HighScoreDto> top = leaderboard.top(TOP);
            new HighScoresDialog(frame, top).setVisible(true);
        } catch (StorageException e) {
            showDatabaseError(e);
        }
        if (wasRunning) {
            timer.start();
        }
    }

    /**
     * Displays an error dialog when a database operation fails.
     *
     * @param e the storage exception containing error details
     */
    private void showDatabaseError(StorageException e) {
        JOptionPane.showMessageDialog(frame,
                "The database is not available:\n" + e.getMessage()
                + "\n\nIs the MySQL container running? (See Database.java and the README.)",
                "Database error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Starts a fresh game session and restarts the game loop timer.
     */
    private void newGame() {
        game = createNewGame();
        gamePanel.setGame(game);
        frame.pack();
        refreshStatus();
        timer.restart();
    }
}