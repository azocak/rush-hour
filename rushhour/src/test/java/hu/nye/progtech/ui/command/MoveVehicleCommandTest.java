package hu.nye.progtech.ui.command;

import hu.nye.progtech.game.Game;
import hu.nye.progtech.game.GameState;
import hu.nye.progtech.game.Move;
import hu.nye.progtech.game.MoveResult;
import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Direction;
import hu.nye.progtech.ui.ConsoleView;
import hu.nye.progtech.ui.DispatchResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MoveVehicleCommandTest {

    private Game game;
    private ConsoleView consoleView;
    private MoveVehicleCommand command;
    private Board board;

    @BeforeEach
    void setUp() {
        game = mock(Game.class);
        consoleView = mock(ConsoleView.class);
        board = mock(Board.class);
        command = new MoveVehicleCommand(game, consoleView);
        when(game.currentBoard()).thenReturn(board);
        when(game.state()).thenReturn(GameState.IN_PROGRESS);
    }

    @Test
    void shouldExecuteValidMoveAndDisplayResult() {
        Move move = new Move("A01", Direction.RIGHT, 2);
        MoveResult result = MoveResult.failure(move, board, "blocked");
        when(game.processMove(move)).thenReturn(result);

        DispatchResult dispatchResult = command.execute(
                List.of("A01", "RIGHT", "2")
        );

        assertEquals(DispatchResult.CONTINUE, dispatchResult);
        verify(game).processMove(move);
        verify(consoleView).displayHumanMoveResult(result);
        verify(consoleView).displayBoard(board);
        verify(consoleView).displayGameState(GameState.IN_PROGRESS);
    }

    @Test
    void shouldAcceptLowercaseDirection() {
        Move move = new Move("A01", Direction.RIGHT, 1);
        when(game.processMove(move)).thenReturn(
                MoveResult.success(move, board)
        );

        command.execute(List.of("A01", "right", "1"));

        verify(game).processMove(move);
    }

    @Test
    void shouldRejectIncorrectArgumentCount() {
        assertThrows(
                IllegalArgumentException.class,
                () -> command.execute(List.of("A01", "RIGHT"))
        );
        verify(game, never()).processMove(any());
    }

    @Test
    void shouldRejectInvalidDirection() {
        assertThrows(
                IllegalArgumentException.class,
                () -> command.execute(List.of("A01", "DIAGONAL", "1"))
        );
        verify(game, never()).processMove(any());
    }

    @Test
    void shouldRejectNonNumericDistance() {
        assertThrows(
                IllegalArgumentException.class,
                () -> command.execute(List.of("A01", "RIGHT", "two"))
        );
        verify(game, never()).processMove(any());
    }

    @Test
    void shouldRejectNullDependencies() {
        assertThrows(
                NullPointerException.class,
                () -> new MoveVehicleCommand(null, consoleView)
        );
        assertThrows(
                NullPointerException.class,
                () -> new MoveVehicleCommand(game, null)
        );
    }
}
