package hu.nye.progtech.service;

import hu.nye.progtech.game.Winner;
import hu.nye.progtech.model.HeroCar;
import hu.nye.progtech.model.Player;
import hu.nye.progtech.model.PlayerScore;
import hu.nye.progtech.repository.JdbcScoreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class GameResultIntegrationTest {

    private JdbcScoreRepository repository;
    private GameResultService gameResultService;
    private Player player;

    @BeforeEach
    void setUp() {
        String databaseName =
                "game-result-test-" + UUID.randomUUID();

        String jdbcUrl = "jdbc:h2:mem:" + databaseName
                + ";DB_CLOSE_DELAY=-1";

        repository = new JdbcScoreRepository(jdbcUrl);

        ScoreService scoreService = new ScoreService(repository);

        gameResultService = new GameResultService(scoreService);

        player = new Player("TestPlayer", HeroCar.A_CAR);
    }

    @Test
    void shouldSaveHumanVictoryInDatabase() {
        gameResultService.processResult(
                player,
                Optional.of(Winner.HUMAN)
        );

        List<PlayerScore> scores =
                repository.findAllOrderByWinsDesc();

        assertEquals(1, scores.size());
        assertEquals(player.name(), scores.get(0).playerName());
        assertEquals(1, scores.get(0).wins());
    }

    @Test
    void shouldNotSaveComputerVictoryInDatabase() {
        gameResultService.processResult(
                player,
                Optional.of(Winner.COMPUTER)
        );

        assertTrue(repository.findAllOrderByWinsDesc().isEmpty());
    }

    @Test
    void shouldNotSaveWhenThereIsNoWinner() {
        gameResultService.processResult(
                player,
                Optional.empty()
        );

        assertTrue(repository.findAllOrderByWinsDesc().isEmpty());
    }

    @Test
    void shouldIncrementExistingPlayerVictoryCount() {
        repository.recordWin(player.name());

        gameResultService.processResult(
                player,
                Optional.of(Winner.HUMAN)
        );

        List<PlayerScore> scores =
                repository.findAllOrderByWinsDesc();

        assertEquals(1, scores.size());
        assertEquals(2, scores.get(0).wins());
    }
}
