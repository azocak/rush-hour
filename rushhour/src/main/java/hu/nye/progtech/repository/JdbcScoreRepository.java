package hu.nye.progtech.repository;

import hu.nye.progtech.model.PlayerScore;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class JdbcScoreRepository implements ScoreRepository {

    private static final String CREATE_TABLE_SQL = """
            CREATE TABLE IF NOT EXISTS PLAYER_SCORES (
                PLAYER_NAME VARCHAR(100) PRIMARY KEY,
                WINS INTEGER NOT NULL DEFAULT 0,
                CONSTRAINT CHK_PLAYER_WINS CHECK (WINS >= 0)
            )
            """;

    private static final String UPDATE_SCORE_SQL = """
            UPDATE PLAYER_SCORES
            SET WINS = WINS + 1
            WHERE PLAYER_NAME = ?
            """;

    private static final String INSERT_SCORE_SQL = """
            INSERT INTO PLAYER_SCORES (PLAYER_NAME, WINS)
            VALUES (?, 1)
            """;

    private static final String FIND_ALL_SQL = """
            SELECT PLAYER_NAME, WINS
            FROM PLAYER_SCORES
            ORDER BY WINS DESC, PLAYER_NAME ASC
            """;

    private final String jdbcUrl;

    public JdbcScoreRepository(String jdbcUrl) {
        this.jdbcUrl = Objects.requireNonNull(
                jdbcUrl,
                "JDBC URL cannot be null"
        );

        if (jdbcUrl.isBlank()) {
            throw new IllegalArgumentException(
                    "JDBC URL cannot be empty"
            );
        }

        initializeDatabase();
    }

    private void initializeDatabase() {
        try (
                Connection connection = getConnection();
                Statement statement = connection.createStatement()
        ) {
            statement.execute(CREATE_TABLE_SQL);
        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not initialize the score database",
                    exception
            );
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }

    @Override
    public void recordWin(String playerName) {
        Objects.requireNonNull(
                playerName,
                "Player name cannot be null"
        );

        String normalizedName = playerName.trim();

        if (normalizedName.isEmpty()) {
            throw new IllegalArgumentException(
                    "Player name cannot be empty"
            );
        }

        if (normalizedName.length() > 100) {
            throw new IllegalArgumentException(
                    "Player name cannot exceed 100 characters"
            );
        }

        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);

            try {
                int updatedRows;

                try (PreparedStatement updateStatement =
                             connection.prepareStatement(UPDATE_SCORE_SQL)) {

                    updateStatement.setString(1, normalizedName);
                    updatedRows = updateStatement.executeUpdate();
                }

                if (updatedRows == 0) {
                    try (PreparedStatement insertStatement =
                                 connection.prepareStatement(INSERT_SCORE_SQL)) {

                        insertStatement.setString(1, normalizedName);
                        insertStatement.executeUpdate();
                    }
                }

                connection.commit();

            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not record player victory",
                    exception
            );
        }
    }

    @Override
    public List<PlayerScore> findAllOrderByWinsDesc() {
        List<PlayerScore> scores = new ArrayList<>();

        try (
                Connection connection = getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(FIND_ALL_SQL);
                ResultSet resultSet = statement.executeQuery()
        ) {
            while (resultSet.next()) {
                scores.add(
                        new PlayerScore(
                                resultSet.getString("PLAYER_NAME"),
                                resultSet.getInt("WINS")
                        )
                );
            }

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not retrieve player scores",
                    exception
            );
        }

        return List.copyOf(scores);
    }
}
