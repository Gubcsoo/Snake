/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author mihal
 */
package snake.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.List;
import java.util.Random;
import org.junit.Test;

public class GameTest {

    private static final Level OPEN = Level.fromLines(List.of(
            ".....",
            ".....",
            ".....",
            ".....",
            "....."));

    private static Level level(String... lines) {
        return Level.fromLines(List.of(lines));
    }

    private static Random firstFreeCellRandom() {
        return new Random() {
            @Override
            public int nextInt(int bound) {
                return 0;
            }
        };
    }

    @Test
    public void newGameStartsInCenterWithLengthTwo() {
        Game game = new Game(OPEN, Direction.RIGHT, firstFreeCellRandom());

        assertEquals(List.of(new Position(2, 2), new Position(2, 1)), game.getSnake());
        assertEquals(0, game.getScore());
        assertFalse(game.isGameOver());

        Position food = game.getFood();
        assertNotNull(food);
        assertTrue(OPEN.isInside(food));
        assertEquals(Tile.SAND, OPEN.getTile(food));
        assertFalse(game.getSnake().contains(food));
    }

    @Test
    public void snakeMovesForwardOnEachTick() {
        Game game = new Game(OPEN, Direction.RIGHT, firstFreeCellRandom());

        game.tick();
        assertEquals(List.of(new Position(2, 3), new Position(2, 2)), game.getSnake());

        game.changeDirection(Direction.DOWN);
        game.tick();
        assertEquals(List.of(new Position(3, 3), new Position(2, 3)), game.getSnake());

        game.changeDirection(Direction.LEFT);
        game.tick();
        assertEquals(List.of(new Position(3, 2), new Position(3, 3)), game.getSnake());

        game.changeDirection(Direction.UP);
        game.tick();
        assertEquals(List.of(new Position(2, 2), new Position(3, 2)), game.getSnake());
    }

    @Test
    public void oppositeDirectionChangeIsIgnored() {
        Game game = new Game(OPEN, Direction.RIGHT, firstFreeCellRandom());

        game.changeDirection(Direction.LEFT);
        game.tick();

        assertEquals(List.of(new Position(2, 3), new Position(2, 2)), game.getSnake());
        assertFalse(game.isGameOver());
    }

    @Test
    public void eatingFoodIncreasesScoreAndLengthAndSpawnsNewFood() {
        Level corridor = level(
                "#####",
                "#####",
                "#....",
                "#####",
                "#####");
        Game game = new Game(corridor, Direction.RIGHT, firstFreeCellRandom());

        assertEquals(new Position(2, 3), game.getFood());

        game.tick();

        assertEquals(1, game.getScore());
        assertEquals(List.of(new Position(2, 3), new Position(2, 2), new Position(2, 1)), game.getSnake());
        assertEquals(new Position(2, 4), game.getFood());
        assertFalse(game.getSnake().contains(game.getFood()));
    }

    @Test
    public void hittingWallEndsTheGame() {
        Game game = new Game(OPEN, Direction.RIGHT, firstFreeCellRandom());

        game.tick();
        game.tick();
        assertFalse(game.isGameOver());

        game.tick();
        assertTrue(game.isGameOver());
    }

    @Test
    public void hittingRockEndsTheGame() {
        Level withRock = level(
                ".....",
                ".....",
                "...#.",
                ".....",
                ".....");
        Game game = new Game(withRock, Direction.RIGHT, firstFreeCellRandom());

        game.tick();

        assertTrue(game.isGameOver());
    }

    @Test
    public void hittingSelfEndsTheGame() {
        Level loopLevel = level(
                "#######",
                "#######",
                "#######",
                "##....#",
                "####..#",
                "###..##",
                "#######");
        Game game = new Game(loopLevel, Direction.RIGHT, firstFreeCellRandom());

        game.tick();
        game.tick();
        game.changeDirection(Direction.DOWN);
        game.tick();
        game.changeDirection(Direction.LEFT);
        game.tick();
        assertFalse(game.isGameOver());

        game.changeDirection(Direction.UP);
        game.tick();

        assertTrue(game.isGameOver());
    }

    @Test
    public void nothingHappensAfterTheGameIsOver() {
        Level withRock = level(
                ".....",
                ".....",
                "...#.",
                ".....",
                ".....");
        Game game = new Game(withRock, Direction.RIGHT, firstFreeCellRandom());

        game.tick();
        assertTrue(game.isGameOver());

        List<Position> snakeBefore = game.getSnake();
        int scoreBefore = game.getScore();

        game.changeDirection(Direction.UP);
        game.tick();

        assertEquals(snakeBefore, game.getSnake());
        assertEquals(scoreBefore, game.getScore());
        assertTrue(game.isGameOver());
    }

}