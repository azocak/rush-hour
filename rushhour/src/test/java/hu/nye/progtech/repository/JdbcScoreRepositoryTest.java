
package hu.nye.progtech.repository;

import hu.nye.progtech.model.PlayerScore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JdbcScoreRepositoryTest {

    private JdbcScoreRepository repository;

    @BeforeEach
    void setUp() {
        String databaseName = "score-test-" + UUID.randomUUID();

        String jdbcUrl = "jdbc:h2:mem:" + databaseName
                + ";DB_CLOSE_DELAY=-1";

        repository = new JdbcScoreRepository(jdbcUrl);
    }

    @Test
    void shouldReturnEmptyListWhenDatabaseIsEmpty() {
        List<PlayerScore> scores =
                repository.findAllOrderByWinsDesc();

        assertNotNull(scores);
        assertTrue(scores.isEmpty());
    }

    @Test
    void shouldInsertNewPlayerWithOneWin() {
        repository.recordWin("Alice");

        List<PlayerScore> scores =
                repository.findAllOrderByWinsDesc();

        assertEquals(1, scores.size());
        assertEquals(
                new PlayerScore("Alice", 1),
                scores.get(0)
        );
    }

    @Test
    void shouldIncrementWinsForExistingPlayer() {
        repository.recordWin("Alice");
        repository.recordWin("Alice");
        repository.recordWin("Alice");

        List<PlayerScore> scores =
                repository.findAllOrderByWinsDesc();

        assertEquals(1, scores.size());
        assertEquals(
                new PlayerScore("Alice", 3),
                scores.get(0)
        );
    }

    @Test
    void shouldSortPlayersByWinsDescending() {
        repository.recordWin("Alice");

        repository.recordWin("Bob");
        repository.recordWin("Bob");

        repository.recordWin("Charlie");
        repository.recordWin("Charlie");
        repository.recordWin("Charlie");

        List<PlayerScore> scores =
                repository.findAllOrderByWinsDesc();

        assertEquals(3, scores.size());

        assertEquals(
                List.of(
                        new PlayerScore("Charlie", 3),
                        new PlayerScore("Bob", 2),
                        new PlayerScore("Alice", 1)
                ),
                scores
        );
    }

    @Test
    void shouldSortPlayersAlphabeticallyWhenWinsAreEqual() {
        repository.recordWin("Charlie");
        repository.recordWin("Alice");
        repository.recordWin("Bob");

        List<PlayerScore> scores =
                repository.findAllOrderByWinsDesc();

        assertEquals(
                List.of(
                        new PlayerScore("Alice", 1),
                        new PlayerScore("Bob", 1),
                        new PlayerScore("Charlie", 1)
                ),
                scores
        );
    }

    @Test
    void shouldTrimPlayerNameBeforeSaving() {
        repository.recordWin("  Alice  ");

        List<PlayerScore> scores =
                repository.findAllOrderByWinsDesc();

        assertEquals(
                new PlayerScore("Alice", 1),
                scores.get(0)
        );
    }

    @Test
    void shouldReturnImmutableList() {
        List<PlayerScore> scores =
                repository.findAllOrderByWinsDesc();

        assertThrows(
                UnsupportedOperationException.class,
                () -> scores.add(new PlayerScore("Alice", 1))
        );
    }
}
