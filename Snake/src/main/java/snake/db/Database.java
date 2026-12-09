/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package snake.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author mihal
 */
public final class Database {

    public static final String URL = "jdbc:sqlite:snake.db";
    public static final String USER = null;
    public static final String PASSWORD = null;



    private Database() {
    }

    /**
     * Opens a new connection to the database. The caller is responsible for
     * closing it.
     *
     * @return the opened connection
     * @throws SQLException if connecting fails
     */
    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

}