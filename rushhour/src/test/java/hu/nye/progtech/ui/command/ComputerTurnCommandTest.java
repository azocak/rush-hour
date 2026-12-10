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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

class ComputerTurnCommandTest {

    private Game game;
    private ConsoleView consoleView;
    private ComputerTurnCommand command;
    private Board board;

    @BeforeEach
    void setUp() {
        game = mock(Game.class);
        consoleView = mock(ConsoleView.class);
        command = new ComputerTurnCommand(game, consoleView);
        board = mock(Board.class);
        when(game.currentBoard()).thenReturn(board);
        when(game.state()).thenReturn(GameState.IN_PROGRESS);
        when(game.processComputerMove()).thenReturn(Optional.empty());
    }

    @Test
    void shouldExecuteComputerMoveAndDisplayIt() {
        Move move = new Move("C01", Direction.DOWN, 1);
        when(game.processComputerMove()).thenReturn(
                Optional.of(MoveResult.success(move, board))
        );

        DispatchResult result = command.execute(List.of());

        assertEquals(DispatchResult.CONTINUE, result);
        verify(game).processComputerMove();
        verify(consoleView).displayComputerMove(move);
        verify(consoleView).displayBoard(board);
        verify(consoleView).displayGameState(GameState.IN_PROGRESS);
    }

    @Test
    void shouldRejectUnexpectedArguments() {
        assertThrows(
                IllegalArgumentException.class,
                () -> command.execute(List.of("extra"))
        );
    }

    @Test
    void shouldRejectNullDependencies() {
        assertThrows(
                NullPointerException.class,
                () -> new ComputerTurnCommand(null, consoleView)
        );
        assertThrows(
                NullPointerException.class,
                () -> new ComputerTurnCommand(game, null)
        );
    }
}
