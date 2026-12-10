
package hu.nye.progtech.service;

import hu.nye.progtech.game.Winner;
import hu.nye.progtech.model.HeroCar;
import hu.nye.progtech.model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class GameResultServiceTest {

    private ScoreService scoreService;
    private GameResultService gameResultService;
    private Player player;

    @BeforeEach
    void setUp() {
        scoreService = mock(ScoreService.class);
        gameResultService = new GameResultService(scoreService);
        player = new Player("TestPlayer", HeroCar.A_CAR);
    }

    @Test
    void shouldRecordVictoryWhenHumanWins() {
        gameResultService.processResult(
                player,
                Optional.of(Winner.HUMAN)
        );

        verify(scoreService, times(1)).recordVictory(player);
    }

    @Test
    void shouldNotRecordVictoryWhenComputerWins() {
        gameResultService.processResult(
                player,
                Optional.of(Winner.COMPUTER)
        );

        verify(scoreService, never()).recordVictory(any());
    }

    @Test
    void shouldNotRecordVictoryWhenThereIsNoWinner() {
        gameResultService.processResult(
                player,
                Optional.empty()
        );

        verify(scoreService, never()).recordVictory(any());
    }

    @Test
    void shouldNotAllowProcessingResultMoreThanOnce() {
        gameResultService.processResult(
                player,
                Optional.of(Winner.HUMAN)
        );

        assertThrows(
                IllegalStateException.class,
                () -> gameResultService.processResult(
                        player,
                        Optional.of(Winner.HUMAN)
                )
        );

        verify(scoreService, times(1)).recordVictory(player);
    }

    @Test
    void shouldAllowRetryWhenRecordingVictoryFails() {
        doThrow(new RuntimeException("Database error"))
                .doNothing()
                .when(scoreService)
                .recordVictory(player);

        assertThrows(
                RuntimeException.class,
                () -> gameResultService.processResult(
                        player,
                        Optional.of(Winner.HUMAN)
                )
        );

        gameResultService.processResult(
                player,
                Optional.of(Winner.HUMAN)
        );

        verify(scoreService, times(2)).recordVictory(player);
    }

    @Test
    void shouldRejectNullPlayer() {
        assertThrows(
                NullPointerException.class,
                () -> gameResultService.processResult(
                        null,
                        Optional.of(Winner.HUMAN)
                )
        );

        verifyNoInteractions(scoreService);
    }

    @Test
    void shouldRejectNullWinner() {
        assertThrows(
                NullPointerException.class,
                () -> gameResultService.processResult(
                        player,
                        null
                )
        );

        verifyNoInteractions(scoreService);
    }
}
