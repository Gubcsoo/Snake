/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package snake.db;

/**
 *
 * @author mihal
 */
import snake.model.HighScore;
import snake.model.HighScoreRepository;
import snake.model.StorageException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;


public class JdbcHighScoreRepository implements HighScoreRepository {


    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS highscores (
                name       VARCHAR(50) NOT NULL,
                score      INTEGER     NOT NULL,
                created_at TIMESTAMP   NOT NULL
            )""";
    private static final String INSERT
            = "INSERT INTO highscores (name, score, created_at) VALUES (?, ?, ?)";
    private static final String SELECT_TOP = """
            SELECT name, score, created_at
            FROM highscores
            ORDER BY score DESC, created_at ASC
            LIMIT ?""";
    private static final String DELETE_ALL = "DELETE FROM highscores";

    private final String url;
    private final String user;
    private final String password;
    private boolean tableChecked;


    public JdbcHighScoreRepository() {
        this(Database.URL, Database.USER, Database.PASSWORD);
    }

    /**
     * Uses a custom database connection, useful for testing with a temporary database.
     *
     * @param url the JDBC URL
     * @param user the database user (null for SQLite)
     * @param password the database password (null for SQLite)
     */
    public JdbcHighScoreRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /**
     * Saves a new high score entry to the database.
     *
     * @param highScore the score entry to save
     * @throws StorageException if a database error occurs
     */
    @Override
    public void save(HighScore highScore) throws StorageException {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setString(1, highScore.name());
            statement.setInt(2, highScore.score());
            statement.setTimestamp(3, Timestamp.valueOf(highScore.createdAt()));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Could not save the score: " + e.getMessage(), e);
        }
    }

    /**
     * Retrieves the top high scores ordered by score descending and date ascending.
     *
     * @param limit the maximum number of entries to return
     * @return the list of top high scores
     * @throws StorageException if a database error occurs
     */
    @Override
    public List<HighScore> findTop(int limit) throws StorageException {
        List<HighScore> result = new ArrayList<>();
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(SELECT_TOP)) {
            statement.setInt(1, limit);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    result.add(new HighScore(
                            rows.getString("name"),
                            rows.getInt("score"),
                            rows.getTimestamp("created_at").toLocalDateTime()));
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Could not read the leaderboard: " + e.getMessage(), e);
        }
        return result;
    }

    /**
     * Deletes all high score entries from the database.
     *
     * @throws StorageException if a database error occurs
     */
    @Override
    public void deleteAll() throws StorageException {
        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(DELETE_ALL);
        } catch (SQLException e) {
            throw new StorageException("Could not clear the leaderboard: " + e.getMessage(), e);
        }
    }

    /**
     * Opens a new connection and creates the highscores table on the first call if it does not exist.
     *
     * @return the opened connection
     * @throws SQLException if a database error occurs
     */
    private Connection connect() throws SQLException {
        Connection connection = DriverManager.getConnection(url, user, password);
        if (!tableChecked) {
            try (Statement statement = connection.createStatement()) {
                statement.execute(CREATE_TABLE);
                tableChecked = true;
            } catch (SQLException e) {
                connection.close();
                throw e;
            }
        }
        return connection;
    }

}