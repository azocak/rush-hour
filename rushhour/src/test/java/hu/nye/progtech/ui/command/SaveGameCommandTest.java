package hu.nye.progtech.ui.command;

import hu.nye.progtech.game.Game;
import hu.nye.progtech.model.Board;
import hu.nye.progtech.persistence.BoardWriter;
import hu.nye.progtech.ui.ConsoleView;
import hu.nye.progtech.ui.DispatchResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class SaveGameCommandTest {

    private Game game;
    private BoardWriter boardWriter;
    private ConsoleView consoleView;
    private Board board;
    private SaveGameCommand command;

    @BeforeEach
    void setUp() {
        game = mock(Game.class);
        boardWriter = mock(BoardWriter.class);
        consoleView = mock(ConsoleView.class);
        board = mock(Board.class);

        when(game.currentBoard()).thenReturn(board);
        command = new SaveGameCommand(game, boardWriter, consoleView);
    }

    @Test
    void shouldSaveCurrentBoardToQuickSavePath() throws IOException {
        DispatchResult result = command.execute(List.of());

        assertEquals(DispatchResult.CONTINUE, result);
        verify(boardWriter).write(
                board,
                Path.of("data", "saves", "quick-save.txt")
        );
    }

    @Test
    void shouldDisplaySuccessMessageAfterQuickSave() throws IOException {
        command.execute(List.of());

        verify(consoleView).displayMessage(
                "Game board successfully saved to: "
                        + Path.of("data", "saves", "quick-save.txt")
        );
    }

    @Test
    void shouldSaveBoardToNamedSavePath() throws IOException {
        command.execute(List.of("extra"));

        verify(boardWriter).write(board, Path.of("saves", "extra.txt"));
    }

    @Test
    void shouldRejectTooManyArguments() {
        assertThrows(
                IllegalArgumentException.class,
                () -> command.execute(List.of("first", "second"))
        );
        verifyNoInteractions(boardWriter);
    }

    @Test
    void shouldNotDisplaySuccessMessageWhenSavingFails() throws IOException {
        doThrow(new IOException("Disk error"))
                .when(boardWriter)
                .write(board, Path.of("data", "saves", "quick-save.txt"));

        assertThrows(
                IOException.class,
                () -> command.execute(List.of())
        );

        verifyNoInteractions(consoleView);
    }

    @Test
    void shouldRejectNullDependencies() {
        assertThrows(
                NullPointerException.class,
                () -> new SaveGameCommand(null, boardWriter, consoleView)
        );
        assertThrows(
                NullPointerException.class,
                () -> new SaveGameCommand(game, null, consoleView)
        );
        assertThrows(
                NullPointerException.class,
                () -> new SaveGameCommand(game, boardWriter, null)
        );
    }
}
