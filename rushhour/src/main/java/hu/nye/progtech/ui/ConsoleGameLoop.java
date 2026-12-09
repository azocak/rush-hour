package hu.nye.progtech.ui;

import hu.nye.progtech.game.Game;
import hu.nye.progtech.game.GameState;
import hu.nye.progtech.game.Winner;

import java.io.IOException;
import java.util.Objects;
import java.util.Optional;

public class ConsoleGameLoop {

    private final Game game;
    private final InputHandler inputHandler;
    private final ConsoleView consoleView;
    private final CommandDispatcher commandDispatcher;

    public ConsoleGameLoop(
            Game game,
            InputHandler inputHandler,
            ConsoleView consoleView,
            CommandDispatcher commandDispatcher
    ) {
        this.game = Objects.requireNonNull(game, "Game cannot be null");
        this.inputHandler = Objects.requireNonNull(
                inputHandler,
                "InputHandler cannot be null"
        );
        this.consoleView = Objects.requireNonNull(
                consoleView,
                "ConsoleView cannot be null"
        );
        this.commandDispatcher = Objects.requireNonNull(
                commandDispatcher,
                "CommandDispatcher cannot be null"
        );
    }

    public void run() {
        displayInitialState();

        if (game.state() != GameState.IN_PROGRESS) {
            displayFinalGameState();
            return;
        }

        while (game.state() == GameState.IN_PROGRESS) {
            consoleView.displayMessage(
                    "Enter a command (HELP for available commands):"
            );

            try {
                Optional<String> input = inputHandler.readLine();

                if (input.isEmpty()) {
                    consoleView.displayMessage("Input stream closed.");
                    consoleView.displayGoodbye();
                    return;
                }

                DispatchResult result = commandDispatcher.dispatch(
                        input.orElseThrow()
                );

                if (result == DispatchResult.EXIT) {
                    return;
                }
            } catch (IOException exception) {
                consoleView.displayError(
                        "Input/output error: " + exception.getMessage()
                );
                consoleView.displayGoodbye();
                return;
            }
        }
    }

    private void displayInitialState() {
        consoleView.displayWelcome();
        consoleView.displayBoard(game.currentBoard());
        consoleView.displayGameState(game.state());
    }

    private void displayFinalGameState() {
        if (game.state() == GameState.WON) {
            Optional<Winner> winner = game.winner();
            winner.ifPresent(consoleView::displayWinner);
        } else if (game.state() == GameState.STUCK) {
            consoleView.displayGameStuck();
        }
    }
}
