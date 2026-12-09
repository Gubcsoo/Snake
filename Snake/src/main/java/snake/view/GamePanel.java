/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package snake.view;

/**
 *
 * @author mihal
 */
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import snake.model.Direction;
import snake.model.Game;
import snake.model.Position;
import snake.model.Tile;

@SuppressWarnings("serial")
public final class GamePanel extends JPanel {

    public static final int CELL = 36;

    private static final Color SAND = new Color(0xE8, 0xD2, 0xA6);
    private static final Color SAND_DARK = new Color(0xDF, 0xC6, 0x95);
    private static final Color ROCK = new Color(0x6E, 0x5A, 0x4F);
    private static final Color ROCK_LIGHT = new Color(0x8C, 0x76, 0x68);
    private static final Color FOOD = new Color(0xD9, 0x38, 0x29);
    private static final Color FOOD_SHINE = new Color(0xFF, 0x9E, 0x94);
    private static final Color SNAKE_HEAD = new Color(0x2E, 0x7D, 0x32);
    private static final Color SNAKE_BODY = new Color(0x43, 0xA0, 0x47);
    private static final Color SNAKE_DARK = new Color(0x1B, 0x5E, 0x20);
    private static final Color RATTLE = new Color(0xC9, 0xA2, 0x27);

    private static final Map<String, Direction> KEYS = Map.of(
            "W", Direction.UP, "UP", Direction.UP,
            "S", Direction.DOWN, "DOWN", Direction.DOWN,
            "A", Direction.LEFT, "LEFT", Direction.LEFT,
            "D", Direction.RIGHT, "RIGHT", Direction.RIGHT);

    private Game game;

    /**
     * Creates a new game panel for the given game model and initializes key bindings.
     *
     * @param game the game model to render
     */
    public GamePanel(Game game) {
        this.game = game;
        updatePreferredSize();
        bindKeys();
    }

    /**
     * Replaces the current game model, updates the panel size, and repaints the board.
     *
     * @param game the new game model
     */
    public void setGame(Game game) {
        this.game = game;
        updatePreferredSize();
        repaint();
    }

    /**
     * Updates the preferred panel size based on the current level dimensions.
     */
    public void updatePreferredSize() {
        int width = game.getLevel().getCols() * CELL;
        int height = game.getLevel().getRows() * CELL;
        setPreferredSize(new Dimension(width, height));
    }

    /**
     * Binds WASD and arrow keys to direction changes in the game model.
     */
    private void bindKeys() {
        for (Map.Entry<String, Direction> entry : KEYS.entrySet()) {
            String key = entry.getKey();
            Direction direction = entry.getValue();
            getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke("pressed " + key), "dir-" + key);
            getActionMap().put("dir-" + key, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {

                    game.changeDirection(direction);
                }
            });
        }
    }

    /**
     * Renders the board tiles, food item, and snake segments.
     *
     * @param g the graphics context
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (int row = 0; row < game.getLevel().getRows(); row++) {
            for (int col = 0; col < game.getLevel().getCols(); col++) {
                drawTile(g2, new Position(row, col));
            }
        }

        if (game.getFood() != null) {
            drawFood(g2, game.getFood());
        }

        drawSnake(g2, game.getSnake());
    }

    /**
     * Draws a single desert sand or rock tile at the given grid position.
     *
     * @param g2 the 2D graphics context
     * @param position the tile position
     */
    private void drawTile(Graphics2D g2, Position position) {
        int x = position.col() * CELL;
        int y = position.row() * CELL;
        Tile tile = game.getLevel().getTile(position);

        if (tile == Tile.ROCK) {
            g2.setColor(ROCK);
            g2.fillRect(x, y, CELL, CELL);
            g2.setColor(ROCK_LIGHT);
            g2.fillRect(x + 3, y + 3, CELL - 6, CELL - 6);
        } else {
            g2.setColor((position.row() + position.col()) % 2 == 0 ? SAND : SAND_DARK);
            g2.fillRect(x, y, CELL, CELL);
        }
    }

    /**
     * Draws the food item at the specified position.
     *
     * @param g2 the 2D graphics context
     * @param food the food position
     */
    private void drawFood(Graphics2D g2, Position food) {
        int x = food.col() * CELL;
        int y = food.row() * CELL;
        int d = CELL / 2;
        g2.setColor(FOOD);
        g2.fillOval(x + (CELL - d) / 2, y + (CELL - d) / 2, d, d);
        g2.setColor(FOOD_SHINE);
        g2.fillOval(x + CELL / 2 - 3, y + CELL / 2 - 6, 5, 5);
    }

    /**
     * Draws all segments of the snake from rattle to head.
     *
     * @param g2 the 2D graphics context
     * @param snake the ordered list of snake positions
     */
    private void drawSnake(Graphics2D g2, List<Position> snake) {
        for (int i = snake.size() - 1; i >= 0; i--) {
            Position part = snake.get(i);
            if (i == 0) {
                drawHead(g2, part);
            } else if (i == snake.size() - 1) {
                drawRattle(g2, part);
            } else {
                drawBodySegment(g2, part);
            }
        }
    }

    /**
     * Draws a middle body segment of the snake.
     *
     * @param g2 the 2D graphics context
     * @param pos the segment position
     */
    private void drawBodySegment(Graphics2D g2, Position pos) {
        int x = pos.col() * CELL;
        int y = pos.row() * CELL;
        int pad = 4;
        g2.setColor(SNAKE_BODY);
        g2.fillRoundRect(x + pad, y + pad, CELL - 2 * pad, CELL - 2 * pad, 12, 12);
        g2.setColor(SNAKE_DARK);
        g2.drawRoundRect(x + pad, y + pad, CELL - 2 * pad, CELL - 2 * pad, 12, 12);
    }

    /**
     * Draws the snake's tail rattle at the given position.
     *
     * @param g2 the 2D graphics context
     * @param pos the rattle position
     */
    private void drawRattle(Graphics2D g2, Position pos) {
        int x = pos.col() * CELL;
        int y = pos.row() * CELL;
        int pad = 7;
        g2.setColor(RATTLE);
        g2.fillOval(x + pad, y + pad, CELL - 2 * pad, CELL - 2 * pad);
        g2.setColor(SNAKE_DARK);
        g2.drawOval(x + pad, y + pad, CELL - 2 * pad, CELL - 2 * pad);
    }

    /**
     * Draws the snake's head with eyes oriented toward its current movement direction.
     *
     * @param g2 the 2D graphics context
     * @param pos the head position
     */
    private void drawHead(Graphics2D g2, Position pos) {
        int x = pos.col() * CELL;
        int y = pos.row() * CELL;
        int pad = 3;
        g2.setColor(SNAKE_HEAD);
        g2.fillRoundRect(x + pad, y + pad, CELL - 2 * pad, CELL - 2 * pad, 14, 14);
        g2.setColor(SNAKE_DARK);
        g2.drawRoundRect(x + pad, y + pad, CELL - 2 * pad, CELL - 2 * pad, 14, 14);

        g2.setColor(Color.WHITE);
        switch (game.getCurrentDirection()) {
            case RIGHT -> {
                g2.fillOval(x + CELL - 12, y + 9, 5, 5);
                g2.fillOval(x + CELL - 12, y + CELL - 14, 5, 5);
            }
            case LEFT -> {
                g2.fillOval(x + 7, y + 9, 5, 5);
                g2.fillOval(x + 7, y + CELL - 14, 5, 5);
            }
            case UP -> {
                g2.fillOval(x + 9, y + 7, 5, 5);
                g2.fillOval(x + CELL - 14, y + 7, 5, 5);
            }
            case DOWN -> {
                g2.fillOval(x + 9, y + CELL - 12, 5, 5);
                g2.fillOval(x + CELL - 14, y + CELL - 12, 5, 5);
            }
        }
    }
}