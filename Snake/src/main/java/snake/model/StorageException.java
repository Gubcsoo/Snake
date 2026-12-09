/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package snake.model;

/**
 *
 * @author mihal
 */
public class StorageException extends Exception {

    private static final long serialVersionUID = 1L;
    
    /**
     * Creates a new storage exception with the given message and underlying cause.
     *
     * @param message the detail message
     * @param cause the underlying exception
     */
    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }

}