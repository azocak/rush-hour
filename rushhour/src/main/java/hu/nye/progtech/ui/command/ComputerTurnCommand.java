package hu.nye.progtech.ui.command;

import hu.nye.progtech.game.Game;
import hu.nye.progtech.game.GameState;
import hu.nye.progtech.game.MoveResult;
import hu.nye.progtech.ui.ConsoleView;
import hu.nye.progtech.ui.DispatchResult;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class ComputerTurnCommand implements GameCommand {

    private final Game game;
    private final ConsoleView consoleView;

    public ComputerTurnCommand(Game game, ConsoleView consoleView) {
        this.game = Objects.requireNonNull(game, "Game cannot be null");
        this.consoleView = Objects.requireNonNull(
                consoleView,
                "ConsoleView cannot be null"
        );
    }

    @Override
    public DispatchResult execute(List<String> arguments) {
        if (!arguments.isEmpty()) {
            throw new IllegalArgumentException("Usage: COMPUTER");
        }

        Optional<MoveResult> result = game.processComputerMove();

        result.ifPresent(this::displayComputerMoveResult);

        consoleView.displayBoard(game.currentBoard());
        consoleView.displayGameState(game.state());
        displayFinalGameState();

        return DispatchResult.CONTINUE;
    }

    private void displayComputerMoveResult(MoveResult result) {
        if (result.successful()) {
            consoleView.displayComputerMove(result.move());
        } else {
            consoleView.displayError(result.message());
        }
    }

    private void displayFinalGameState() {
        if (game.state() == GameState.WON) {
            game.winner().ifPresent(consoleView::displayWinner);
        } else if (game.state() == GameState.STUCK) {
            consoleView.displayGameStuck();
        }
    }
}
