package hu.nye.progtech.ui.command;

import hu.nye.progtech.game.Game;
import hu.nye.progtech.persistence.BoardSavePath;
import hu.nye.progtech.persistence.BoardWriter;
import hu.nye.progtech.ui.ConsoleView;
import hu.nye.progtech.ui.DispatchResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class SaveGameCommand implements GameCommand {

    private static final Path QUICK_SAVE_PATH = Path.of(
            "data",
            "saves",
            "quick-save.txt"
    );

    private final Game game;
    private final BoardWriter boardWriter;
    private final ConsoleView consoleView;

    public SaveGameCommand(
            Game game,
            BoardWriter boardWriter,
            ConsoleView consoleView
    ) {
        this.game = Objects.requireNonNull(game, "Game cannot be null");
        this.boardWriter = Objects.requireNonNull(
                boardWriter,
                "BoardWriter cannot be null"
        );
        this.consoleView = Objects.requireNonNull(
                consoleView,
                "ConsoleView cannot be null"
        );
    }

    @Override
    public DispatchResult execute(List<String> arguments) throws IOException {
        Path savePath = resolveSavePath(arguments);
        saveTo(savePath);
        return DispatchResult.CONTINUE;
    }

    private Path resolveSavePath(List<String> arguments) {
        if (arguments.isEmpty()) {
            return QUICK_SAVE_PATH;
        }

        if (arguments.size() == 1) {
            return BoardSavePath.resolve(arguments.get(0));
        }

        throw new IllegalArgumentException("Usage: SAVE <name>");
    }

    private void saveTo(Path savePath) throws IOException {
        Path parentDirectory = savePath.getParent();

        if (parentDirectory != null) {
            Files.createDirectories(parentDirectory);
        }

        boardWriter.write(game.currentBoard(), savePath);

        consoleView.displayMessage(
                "Game board successfully saved to: " + savePath
        );
    }
}
