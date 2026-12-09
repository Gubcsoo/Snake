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
import static org.junit.Assert.assertTrue;

import java.util.List;
import java.util.Random;
import org.junit.Test;

public class LevelTest {

    @Test
    public void fromLinesReadsTilesAndStart() {
        List<String> lines = List.of(
                "#....",
                "..#..",
                ".....",
                "....#",
                ".....");
        Level level = Level.fromLines(lines);

        assertEquals(5, level.getRows());
        assertEquals(5, level.getCols());
        assertEquals(new Position(2, 2), level.getStart());
        assertEquals(Tile.ROCK, level.getTile(new Position(0, 0)));
        assertEquals(Tile.SAND, level.getTile(new Position(0, 1)));
        assertEquals(Tile.ROCK, level.getTile(new Position(1, 2)));
        assertEquals(Tile.SAND, level.getTile(new Position(2, 2)));
        assertEquals(Tile.ROCK, level.getTile(new Position(3, 4)));
    }

    @Test
    public void isInsideChecksBoardBounds() {
        Level level = Level.fromLines(List.of(
                ".....",
                ".....",
                ".....",
                ".....",
                "....."));

        assertTrue(level.isInside(new Position(0, 0)));
        assertTrue(level.isInside(new Position(4, 4)));
        assertFalse(level.isInside(new Position(-1, 0)));
        assertFalse(level.isInside(new Position(0, -1)));
        assertFalse(level.isInside(new Position(5, 0)));
        assertFalse(level.isInside(new Position(0, 5)));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void getTileOutsideBoardThrowsException() {
        Level level = Level.fromLines(List.of(
                ".....",
                ".....",
                ".....",
                ".....",
                "....."));

        level.getTile(new Position(5, 5));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void raggedRowsAreRejected() {
        Level.fromLines(List.of(
                ".....",
                "....",
                ".....",
                ".....",
                "....."));
    }

    @Test(expected = IllegalArgumentException.class)
    public void unknownCharacterIsRejected() {
        Level.fromLines(List.of(
                ".....",
                "..X..",
                ".....",
                ".....",
                "....."));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void emptyLevelIsRejected() {
        Level.fromLines(List.of());
    }

    @Test
    public void smallLevelCanBeCreatedFromLines() {
        Level level = Level.fromLines(List.of(
                "...",
                "...",
                "..."));

        assertEquals(3, level.getRows());
        assertEquals(3, level.getCols());
        assertEquals(new Position(1, 1), level.getStart());
    }

    @Test
    public void generateRandomCreatesRequestedRocksAndKeepsCenterClear() {
        Level level = Level.generateRandom(15, 17, 10, new Random(42));

        assertEquals(15, level.getRows());
        assertEquals(17, level.getCols());
        Position start = level.getStart();
        assertEquals(new Position(7, 8), start);

        int rocks = 0;
        for (int r = 0; r < level.getRows(); r++) {
            for (int c = 0; c < level.getCols(); c++) {
                if (level.getTile(new Position(r, c)) == Tile.ROCK) {
                    rocks++;
                }
            }
        }
        assertEquals(10, rocks);

        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                assertEquals(Tile.SAND, level.getTile(new Position(start.row() + dr, start.col() + dc)));
            }
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void generateRandomRejectsTooSmallDimensions() {
        Level.generateRandom(4, 17, 5, new Random(42));
    }

    @Test(expected = IllegalArgumentException.class)
    public void generateRandomRejectsNegativeRockCount() {
        Level.generateRandom(15, 17, -1, new Random(42));
    }

    @Test(expected = IllegalArgumentException.class)
    public void generateRandomRejectsTooManyRocks() {
        Level.generateRandom(15, 17, 250, new Random(42));
    }

}