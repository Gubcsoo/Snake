/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package snake.model;

import java.time.LocalDateTime;

/**
 *
 * @author mihal
 */
public record HighScoreDto(int rank, String name, int score, LocalDateTime createdAt) {

}
