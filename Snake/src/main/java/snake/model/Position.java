/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package snake.model;

/**
 *
 * @author mihal
 */
public record Position(int row, int col) {

    /**
     * Returns a new position shifted by one step in the given direction.
     *
     * @param direction the direction to move
     * @return the adjacent position
     */
    public Position step(Direction direction) {
        return new Position(row + direction.getDRow(), col + direction.getDCol());
    }

}