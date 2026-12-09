/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package snake.model;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;
/**
 *
 * @author mihal
 */
public class Game {

    private final Level level;
    private final Random random;
    private final Deque<Position> snake;

    private Direction currentDirection;
    private Direction nextDirection;
    private Position food;
    private int score;
    private boolean gameOver;

    /**
     * Creates a new game on the given level with a default random generator.
     *
     * @param level the game level
     */
    public Game(Level level) {
        this(level, new Random());
    }

    /**
     * Creates a new game on the given level with a random starting direction.
     *
     * @param level the game level
     * @param random the random generator used for direction and food placement
     */
    public Game(Level level, Random random) {
        this(level, null, random);
    }

    /**
     * Creates a new game with an optional fixed starting direction.
     *
     * @param level the game level
     * @param forcedDirection the initial direction, or null to pick randomly
     * @param random the random generator
     */
    public Game(Level level, Direction forcedDirection, Random random) {
        this.level = level;
        this.random = random;
        this.snake = new ArrayDeque<>();
        this.score = 0;
        this.gameOver = false;

        Direction startDir = (forcedDirection != null)
                ? forcedDirection
                : chooseRandomStartDirection();

        this.currentDirection = startDir;
        this.nextDirection = startDir;

        Position head = level.getStart();
        Position rattle = head.step(startDir.opposite());
        snake.addFirst(head);
        snake.addLast(rattle);

        spawnFood();
    }

    /**
     * Picks a random valid starting direction where both the rattle and the first step are free.
     *
     * @return a valid initial direction
     */
    private Direction chooseRandomStartDirection() {
        Position head = level.getStart();
        List<Direction> validDirections = new ArrayList<>();

        for (Direction dir : Direction.values()) {
            Position rattle = head.step(dir.opposite());
            Position firstStep = head.step(dir);
            if (isFreeTile(rattle) && isFreeTile(firstStep)) {
                validDirections.add(dir);
            }
        }

        if (validDirections.isEmpty()) {
            throw new IllegalStateException("The snake has no valid starting direction from the start");
        }

        return validDirections.get(random.nextInt(validDirections.size()));
    }

    /**
     * Checks whether the given position is inside the board and passable.
     *
     * @param pos the position to check
     * @return true if the tile is valid and passable
     */
    private boolean isFreeTile(Position pos) {
        return level.isInside(pos) && level.getTile(pos).isPassable();
    }

    /**
     * Sets the next movement direction if it is not opposite to the current direction.
     *
     * @param newDirection the requested new direction
     */
    public void changeDirection(Direction newDirection) {
        if (gameOver || newDirection == null) {
            return;
        }
        if (newDirection != currentDirection.opposite()) {
            this.nextDirection = newDirection;
        }
    }

    /**
     * Advances the game state by one step, handling collisions, movement, and food consumption.
     */
    public void tick() {
        if (gameOver) {
            return;
        }

        currentDirection = nextDirection;
        Position nextHead = snake.peekFirst().step(currentDirection);

        if (!isFreeTile(nextHead)) {
            gameOver = true;
            return;
        }

        boolean willEat = nextHead.equals(food);


        boolean hitsBody = willEat
                ? snake.contains(nextHead)
                : snake.contains(nextHead) && !nextHead.equals(snake.peekLast());

        if (hitsBody) {
            gameOver = true;
            return;
        }

        snake.addFirst(nextHead);
        if (willEat) {
            score++;
            spawnFood();
        } else {
            snake.removeLast();
        }
    }

    /**
     * Places a new food item on a random free tile not occupied by the snake.
     */
    private void spawnFood() {
        List<Position> freeCells = new ArrayList<>();
        for (int r = 0; r < level.getRows(); r++) {
            for (int c = 0; c < level.getCols(); c++) {
                Position pos = new Position(r, c);
                if (level.getTile(pos).isPassable() && !snake.contains(pos)) {
                    freeCells.add(pos);
                }
            }
        }

        if (freeCells.isEmpty()) {
            food = null;
            gameOver = true;
            return;
        }

        food = freeCells.get(random.nextInt(freeCells.size()));
    }

    /**
     * Returns the current game level.
     *
     * @return the level
     */
    public Level getLevel() {
        return level;
    }

    /**
     * Returns an unmodifiable list of the snake's segment positions from head to rattle.
     *
     * @return the snake positions
     */
    public List<Position> getSnake() {
        return List.copyOf(snake);
    }

    /**
     * Returns the position of the snake's head.
     *
     * @return the head position
     */
    public Position getHead() {
        return snake.peekFirst();
    }

    /**
     * Returns the position of the snake's rattle.
     *
     * @return the rattle position
     */
    public Position getRattle() {
        return snake.peekLast();
    }

    /**
     * Returns the current position of the food item.
     *
     * @return the food position, or null if none exists
     */
    public Position getFood() {
        return food;
    }

    /**
     * Returns the current score (number of eaten food items).
     *
     * @return the score
     */
    public int getScore() {
        return score;
    }

    /**
     * Returns whether the game has ended.
     *
     * @return true if the game is over
     */
    public boolean isGameOver() {
        return gameOver;
    }

    /**
     * Returns the snake's current movement direction.
     *
     * @return the current direction
     */
    public Direction getCurrentDirection() {
        return currentDirection;
    }
}