package hu.nye.progtech.rushhour.persistence;

import hu.nye.progtech.rushhour.exception.PersistenceException;
import hu.nye.progtech.rushhour.model.PlayerScore;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class JdbcScoreRepository implements ScoreRepository {
    private static final String CREATE_TABLE =
            "CREATE TABLE IF NOT EXISTS players (name TEXT PRIMARY KEY, wins INTEGER NOT NULL DEFAULT 0)";
    private static final String INSERT_PLAYER =
            "INSERT OR IGNORE INTO players (name, wins) VALUES (?, 0)";
    private static final String ADD_WIN =
            "INSERT INTO players (name, wins) VALUES (?, 1) ON CONFLICT(name) DO UPDATE SET wins = wins + 1";
    private static final String SELECT_ALL =
            "SELECT name, wins FROM players";

    private final String url;

    public JdbcScoreRepository(String url) {
        this.url = url;
        createTable();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    private void createTable() {
        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {
            statement.execute(CREATE_TABLE);
        } catch (SQLException e) {
            throw new PersistenceException("Cannot initialize the database: " + url, e);
        }
    }

    @Override
    public void registerPlayer(String name) {
        executeUpdate(INSERT_PLAYER, name);
    }

    @Override
    public void addWin(String name) {
        executeUpdate(ADD_WIN, name);
    }

    private void executeUpdate(String sql, String name) {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException("Database update failed!", e);
        }
    }

    @Override
    public List<PlayerScore> findAll() {
        List<PlayerScore> scores = new ArrayList<>();

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                scores.add(new PlayerScore(resultSet.getString("name"), resultSet.getInt("wins")));
            }
        } catch (SQLException e) {
            throw new PersistenceException("Cannot read the high scores!", e);
        }

        Collections.sort(scores);
        return List.copyOf(scores);
    }
}