package hu.nye.progtech.ui.command;

import hu.nye.progtech.game.Game;
import hu.nye.progtech.game.GameState;
import hu.nye.progtech.game.Winner;
import hu.nye.progtech.model.Board;
import hu.nye.progtech.persistence.BoardLoader;
import hu.nye.progtech.persistence.BoardSavePath;
import hu.nye.progtech.ui.ConsoleView;
import hu.nye.progtech.ui.DispatchResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LoadBoardCommandTest {

    private Game game;
    private BoardLoader boardLoader;
    private ConsoleView consoleView;
    private LoadBoardCommand command;
    private Board board;

    @BeforeEach
    void setUp() {
        game = mock(Game.class);
        boardLoader = mock(BoardLoader.class);
        consoleView = mock(ConsoleView.class);
        board = mock(Board.class);
        command = new LoadBoardCommand(game, boardLoader, consoleView);
    }

    @Test
    void shouldLoadNamedBoardAndUpdateGame() throws IOException {
        Path path = BoardSavePath.resolve("level1");
        when(boardLoader.load(path)).thenReturn(board);
        when(game.currentBoard()).thenReturn(board);
        when(game.state()).thenReturn(GameState.IN_PROGRESS);

        DispatchResult result = command.execute(List.of("level1"));

        assertEquals(DispatchResult.CONTINUE, result);
        verify(boardLoader).load(path);
        verify(game).loadBoard(board);
        verify(consoleView).displayBoard(board);
        verify(consoleView).displayGameState(GameState.IN_PROGRESS);
    }

    @Test
    void shouldDisplayWinnerWhenLoadedBoardIsAlreadyWon() throws IOException {
        Path path = BoardSavePath.resolve("won-level");
        when(boardLoader.load(path)).thenReturn(board);
        when(game.currentBoard()).thenReturn(board);
        when(game.state()).thenReturn(GameState.WON);
        when(game.winner()).thenReturn(Optional.of(Winner.HUMAN));

        command.execute(List.of("won-level"));

        verify(game).loadBoard(board);
        verify(consoleView).displayGameState(GameState.WON);
        verify(consoleView).displayWinner(Winner.HUMAN);
    }

    @Test
    void shouldDisplayErrorWhenBoardCannotBeLoaded() throws IOException {
        Path path = BoardSavePath.resolve("missing");
        when(boardLoader.load(path)).thenThrow(new IOException("not found"));

        DispatchResult result = command.execute(List.of("missing"));

        assertEquals(DispatchResult.CONTINUE, result);
        verify(consoleView).displayError("Could not load board: not found");
    }

    @Test
    void shouldRejectIncorrectArgumentCount() {
        assertThrows(
                IllegalArgumentException.class,
                () -> command.execute(List.of())
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> command.execute(List.of("first", "second"))
        );
    }

    @Test
    void shouldRejectNullDependencies() {
        assertThrows(
                NullPointerException.class,
                () -> new LoadBoardCommand(null, boardLoader, consoleView)
        );
        assertThrows(
                NullPointerException.class,
                () -> new LoadBoardCommand(game, null, consoleView)
        );
        assertThrows(
                NullPointerException.class,
                () -> new LoadBoardCommand(game, boardLoader, null)
        );
    }
}
