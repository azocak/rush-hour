package hu.nye.progtech.ui.command;

import hu.nye.progtech.game.Game;
import hu.nye.progtech.game.GameState;
import hu.nye.progtech.model.Board;
import hu.nye.progtech.persistence.BoardLoader;
import hu.nye.progtech.persistence.BoardSavePath;
import hu.nye.progtech.ui.ConsoleView;
import hu.nye.progtech.ui.DispatchResult;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class LoadBoardCommand implements GameCommand {

    private final Game game;
    private final BoardLoader boardLoader;
    private final ConsoleView consoleView;

    public LoadBoardCommand(
            Game game,
            BoardLoader boardLoader,
            ConsoleView consoleView
    ) {
        this.game = Objects.requireNonNull(game, "Game cannot be null");
        this.boardLoader = Objects.requireNonNull(
                boardLoader,
                "BoardLoader cannot be null"
        );
        this.consoleView = Objects.requireNonNull(
                consoleView,
                "ConsoleView cannot be null"
        );
    }

    @Override
    public DispatchResult execute(List<String> arguments) {
        if (arguments.size() != 1) {
            throw new IllegalArgumentException("Usage: LOAD <name>");
        }

        Path savePath = BoardSavePath.resolve(arguments.get(0));

        try {
            Board loadedBoard = boardLoader.load(savePath);
            game.loadBoard(loadedBoard);

            consoleView.displayMessage(
                    "Game board successfully loaded from: " + savePath
            );
            consoleView.displayBoard(game.currentBoard());
            consoleView.displayGameState(game.state());

            if (game.state() == GameState.WON) {
                game.winner().ifPresent(consoleView::displayWinner);
            }
        } catch (IOException exception) {
            consoleView.displayError(
                    "Could not load board: " + exception.getMessage()
            );
        }

        return DispatchResult.CONTINUE;
    }
}
