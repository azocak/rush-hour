package hu.nye.progtech.ui.command;

import hu.nye.progtech.game.Game;
import hu.nye.progtech.game.GameState;
import hu.nye.progtech.game.Move;
import hu.nye.progtech.game.MoveResult;
import hu.nye.progtech.model.Direction;
import hu.nye.progtech.ui.ConsoleView;
import hu.nye.progtech.ui.DispatchResult;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class MoveVehicleCommand implements GameCommand {

    private static final int EXPECTED_ARGUMENT_COUNT = 3;

    private final Game game;
    private final ConsoleView consoleView;

    public MoveVehicleCommand(Game game, ConsoleView consoleView) {
        this.game = Objects.requireNonNull(game, "Game cannot be null");
        this.consoleView = Objects.requireNonNull(
                consoleView,
                "ConsoleView cannot be null"
        );
    }

    @Override
    public DispatchResult execute(List<String> arguments) {
        validateArgumentCount(arguments);

        Move move = createMove(arguments);
        MoveResult result = game.processMove(move);

        consoleView.displayHumanMoveResult(result);
        consoleView.displayBoard(game.currentBoard());
        consoleView.displayGameState(game.state());
        displayFinalGameState();

        return DispatchResult.CONTINUE;
    }

    private void validateArgumentCount(List<String> arguments) {
        if (arguments.size() != EXPECTED_ARGUMENT_COUNT) {
            throw new IllegalArgumentException(
                    "Usage: MOVE <vehicleId> <direction> <distance>"
            );
        }
    }

    private Move createMove(List<String> arguments) {
        String vehicleId = arguments.get(0);
        Direction direction = parseDirection(arguments.get(1));
        int distance = parseDistance(arguments.get(2));

        return new Move(vehicleId, direction, distance);
    }

    private Direction parseDirection(String value) {
        try {
            return Direction.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Invalid direction: " + value);
        }
    }

    private int parseDistance(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Distance must be a valid integer."
            );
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
