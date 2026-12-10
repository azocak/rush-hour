package hu.nye.progtech.ui;

import hu.nye.progtech.game.Game;
import hu.nye.progtech.game.GameState;
import hu.nye.progtech.game.Winner;
import hu.nye.progtech.model.Board;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * A konzolos játékciklus folytatását, leállítását, EOF- és I/O-hibakezelését teszteli.
 */
class ConsoleGameLoopTest {

    private Game game;
    private InputHandler inputHandler;
    private ConsoleView consoleView;
    private CommandDispatcher commandDispatcher;
    private ConsoleGameLoop gameLoop;

    /**
     * Előkészíti a tesztben használt objektumokat, helyettesítőket és alapadatokat.
     */
    @BeforeEach
    void setUp() {
        game = mock(Game.class);
        inputHandler = mock(InputHandler.class);
        consoleView = mock(ConsoleView.class);
        commandDispatcher = mock(CommandDispatcher.class);

        when(game.currentBoard()).thenReturn(mock(Board.class));
        when(game.state()).thenReturn(GameState.IN_PROGRESS);

        gameLoop = new ConsoleGameLoop(
                game,
                inputHandler,
                consoleView,
                commandDispatcher
        );
    }

    /**
     * Ellenőrzi, hogy EXIT eredmény esetén a konzolos játékciklus leáll.
     */
    @Test
    void shouldStopWhenDispatcherReturnsExit() throws IOException {
        when(inputHandler.readLine()).thenReturn(Optional.of("QUIT"));
        when(commandDispatcher.dispatch("QUIT"))
                .thenReturn(DispatchResult.EXIT);

        gameLoop.run();

        verify(consoleView).displayWelcome();
        verify(consoleView).displayBoard(game.currentBoard());
        verify(consoleView).displayGameState(GameState.IN_PROGRESS);
        verify(commandDispatcher).dispatch("QUIT");
    }

    /**
     * Ellenőrzi, hogy a bemenet végének elérésekor a konzolos játékciklus befejeződik.
     */
    @Test
    void shouldStopWhenInputReachesEndOfFile() throws IOException {
        when(inputHandler.readLine()).thenReturn(Optional.empty());

        gameLoop.run();

        verify(consoleView).displayMessage("Input stream closed.");
        verify(consoleView).displayGoodbye();
        verifyNoInteractions(commandDispatcher);
    }

    /**
     * Ellenőrzi, hogy bemeneti I/O-hiba esetén a ciklus hibaüzenetet jelenít meg és leáll.
     */
    @Test
    void shouldStopAndDisplayErrorWhenInputFails() throws IOException {
        when(inputHandler.readLine())
                .thenThrow(new IOException("input failure"));

        gameLoop.run();

        verify(consoleView).displayError("Input/output error: input failure");
        verify(consoleView).displayGoodbye();
        verifyNoInteractions(commandDispatcher);
    }

    /**
     * Ellenőrzi, hogy CONTINUE parancseredmény esetén a játékciklus újabb bemenetet kér.
     */
    @Test
    void shouldContinueAfterCommandResultContinue() throws IOException {
        when(inputHandler.readLine()).thenReturn(
                Optional.of("UNKNOWN"),
                Optional.of("QUIT")
        );
        when(commandDispatcher.dispatch("UNKNOWN"))
                .thenReturn(DispatchResult.CONTINUE);
        when(commandDispatcher.dispatch("QUIT"))
                .thenReturn(DispatchResult.EXIT);

        gameLoop.run();

        verify(commandDispatcher).dispatch("UNKNOWN");
        verify(commandDispatcher).dispatch("QUIT");
    }

    /**
     * Ellenőrzi, hogy már nyertes kezdőállapot esetén a ciklus megjeleníti a győztest.
     */
    @Test
    void shouldDisplayWinnerWhenGameIsAlreadyWon() throws IOException {
        when(game.state()).thenReturn(GameState.WON);
        when(game.winner()).thenReturn(Optional.of(Winner.HUMAN));

        gameLoop.run();

        verify(consoleView).displayWinner(Winner.HUMAN);
        verify(inputHandler, never()).readLine();
        verifyNoInteractions(commandDispatcher);
    }

    /**
     * Ellenőrzi, hogy a parancs kötelező függőségei nem lehetnek null értékűek.
     */
    @Test
    void shouldRejectNullDependencies() {
        assertThrows(
                NullPointerException.class,
                () -> new ConsoleGameLoop(
                        null,
                        inputHandler,
                        consoleView,
                        commandDispatcher
                )
        );
        assertThrows(
                NullPointerException.class,
                () -> new ConsoleGameLoop(
                        game,
                        null,
                        consoleView,
                        commandDispatcher
                )
        );
        assertThrows(
                NullPointerException.class,
                () -> new ConsoleGameLoop(
                        game,
                        inputHandler,
                        null,
                        commandDispatcher
                )
        );
        assertThrows(
                NullPointerException.class,
                () -> new ConsoleGameLoop(
                        game,
                        inputHandler,
                        consoleView,
                        null
                )
        );
    }
}
