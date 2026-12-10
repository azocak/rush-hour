package hu.nye.progtech.ui.command;

import hu.nye.progtech.model.PlayerScore;
import hu.nye.progtech.service.ScoreService;
import hu.nye.progtech.ui.ConsoleView;
import hu.nye.progtech.ui.DispatchResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ShowScoresCommandTest {

    @Test
    void shouldRetrieveAndDisplayScores() {
        ScoreService scoreService = mock(ScoreService.class);
        ConsoleView consoleView = mock(ConsoleView.class);
        List<PlayerScore> scores = List.of(new PlayerScore("Anna", 8));
        when(scoreService.getHighScores()).thenReturn(scores);

        ShowScoresCommand command = new ShowScoresCommand(
                scoreService,
                consoleView
        );

        DispatchResult result = command.execute(List.of());

        assertEquals(DispatchResult.CONTINUE, result);
        verify(scoreService).getHighScores();
        verify(consoleView).displayHighScores(scores);
    }

    @Test
    void shouldRejectUnexpectedArguments() {
        ShowScoresCommand command = new ShowScoresCommand(
                mock(ScoreService.class),
                mock(ConsoleView.class)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> command.execute(List.of("extra"))
        );
    }
}
