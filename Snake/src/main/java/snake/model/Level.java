/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package snake.model;


/**
 *
 * @author mihal
 */

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Level {

    private final Tile[][] tiles;
    private final Position start;

    private Level(Tile[][] tiles, Position start) {
        this.tiles = tiles;
        this.start = start;
    }

    /**
     * Generates a random desert level with the specified dimensions and number of rocks,
     * keeping the center area clear for the snake to spawn.
     *
     * @param rows the number of rows
     * @param cols the number of columns
     * @param rockCount the number of rocks to place
     * @param random the random generator
     * @return the generated level
     */
    public static Level generateRandom(int rows, int cols, int rockCount, Random random) {
        if (rows < 5 || cols < 5) {
            throw new IllegalArgumentException("The map must be at least 5x5.");
        }

        Tile[][] tiles = new Tile[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                tiles[r][c] = Tile.SAND;
            }
        }

        Position start = new Position(rows / 2, cols / 2);

        
        List<Position> candidates = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (Math.abs(r - start.row()) <= 1 && Math.abs(c - start.col()) <= 1) {
                    continue;
                }
                candidates.add(new Position(r, c));
            }
        }

        if (rockCount < 0 || rockCount > candidates.size()) {
            throw new IllegalArgumentException("Invalid rock count:" + rockCount);
        }

        Collections.shuffle(candidates, random);
        for (int i = 0; i < rockCount; i++) {
            Position rockPos = candidates.get(i);
            tiles[rockPos.row()][rockPos.col()] = Tile.ROCK;
        }

        return new Level(tiles, start);
    }

    /**
     * Parses a level from a list of text rows, starting the snake in the center.
     *
     * @param lines the text lines representing the grid
     * @return the parsed level
     */
    //for testing from files
    public static Level fromLines(List<String> lines) {
        int rows = lines.size();
        int cols = lines.get(0).length();
        Tile[][] tiles = new Tile[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                tiles[r][c] = Tile.fromChar(lines.get(r).charAt(c));
            }
        }
        return new Level(tiles, new Position(rows / 2, cols / 2));
    }

    /**
     * Returns the number of rows on the board.
     *
     * @return the row count
     */
    public int getRows() {
        return tiles.length;
    }

    /**
     * Returns the number of columns on the board.
     *
     * @return the column count
     */
    public int getCols() {
        return tiles[0].length;
    }

    /**
     * Returns the starting position of the snake's head.
     *
     * @return the start position
     */
    public Position getStart() {
        return start;
    }

    /**
     * Checks whether the given position lies within the bounds of the level.
     *
     * @param pos the position to check
     * @return true if inside the board
     */
    public boolean isInside(Position pos) {
        return pos.row() >= 0 && pos.row() < getRows()
                && pos.col() >= 0 && pos.col() < getCols();
    }

    /**
     * Returns the tile at the specified position.
     *
     * @param pos the position on the board
     * @return the tile at that position
     */
    public Tile getTile(Position pos) {
        if (!isInside(pos)) {
            throw new IndexOutOfBoundsException("Pályán kívüli pozíció: " + pos);
        }
        return tiles[pos.row()][pos.col()];
    }
}