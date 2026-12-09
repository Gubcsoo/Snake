/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package snake.model;

/**
 *
 * @author mihal
 */
public enum Tile {
    SAND('.', true),
    ROCK('#', false);

    private final char symbol;
    private final boolean passable;

    Tile(char symbol, boolean passable) {
        this.symbol = symbol;
        this.passable = passable;
    }

    /**
     * Returns the character representation of this tile.
     *
     * @return the tile symbol
     */
    public char getSymbol() {
        return symbol;
    }

    /**
     * Returns whether the snake can move onto this tile.
     *
     * @return true if passable
     */
    public boolean isPassable() {
        return passable;
    }

    /**
     * Converts a map character into its corresponding Tile enum value.
     *
     * @param c the map character
     * @return the matching Tile
     */
    public static Tile fromChar(char c) {
        return switch (c) {
            case '.', 'S' -> SAND;
            case '#' -> ROCK;
            default -> throw new IllegalArgumentException("Ismeretlen mező karakter: " + c);
        };
    }
}