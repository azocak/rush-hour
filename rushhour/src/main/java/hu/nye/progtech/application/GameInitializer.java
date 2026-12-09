
package hu.nye.progtech.application;

import hu.nye.progtech.game.GameSetup;
import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.HeroCar;
import hu.nye.progtech.model.Player;
import hu.nye.progtech.persistence.BoardLoader;
import hu.nye.progtech.ui.ConsoleView;
import hu.nye.progtech.ui.InputHandler;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GameInitializer {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(GameInitializer.class);

    private static final Path BOARD_PATH =
            Path.of("boards/level1.txt");

    private static final String DEFAULT_BOARD_RESOURCE =
            "boards/level1.txt";

    private final InputHandler inputHandler;
    private final ConsoleView consoleView;
    private final BoardLoader boardLoader;

    public GameInitializer(
            InputHandler inputHandler,
            ConsoleView consoleView,
            BoardLoader boardLoader
    ) {
        this.inputHandler = inputHandler;
        this.consoleView = consoleView;
        this.boardLoader = boardLoader;
    }

    public Optional<GameInitialization> initialize()
            throws IOException {

        Board board = loadBoard();

        Optional<String> playerName = readPlayerName();

        if (playerName.isEmpty()) {
            consoleView.displayMessage(
                    "Game startup cancelled."
            );
            return Optional.empty();
        }

        Optional<HeroCar> selectedCar = chooseHeroCar();

        if (selectedCar.isEmpty()) {
            consoleView.displayMessage(
                    "Game startup cancelled."
            );
            return Optional.empty();
        }

        Player player = new Player(
                playerName.get(),
                selectedCar.get()
        );

        LOGGER.info("Player successfully created.");

        GameSetup setup = new GameSetup(
                board,
                player.heroCar()
        );

        consoleView.displayPlayerInfo(player, setup);

        return Optional.of(
                new GameInitialization(player, setup)
        );
    }

    private Board loadBoard() throws IOException {
        if (Files.exists(BOARD_PATH)) {
            LOGGER.info(
                    "Loading external board: {}",
                    BOARD_PATH
            );

            return boardLoader.load(BOARD_PATH);
        }

        LOGGER.info(
                "External board not found. "
                        + "Loading default board from JAR."
        );

        return boardLoader.loadResource(
                DEFAULT_BOARD_RESOURCE
        );
    }

    private Optional<String> readPlayerName()
            throws IOException {

        while (true) {
            consoleView.displayMessage("Enter your name:");

            Optional<String> input = inputHandler.readLine();

            if (input.isEmpty()) {
                return Optional.empty();
            }

            String name = input.get().trim();

            if (!name.isEmpty()) {
                return Optional.of(name);
            }

            consoleView.displayError(
                    "Player name cannot be empty."
            );
        }
    }

    private Optional<HeroCar> chooseHeroCar()
            throws IOException {

        while (true) {
            consoleView.displayMessage(
                    "Choose your car (A or B):"
            );

            Optional<String> input = inputHandler.readLine();

            if (input.isEmpty()) {
                return Optional.empty();
            }

            String choice = input.get().trim();

            if (choice.equalsIgnoreCase("A")) {
                return Optional.of(HeroCar.A_CAR);
            }

            if (choice.equalsIgnoreCase("B")) {
                return Optional.of(HeroCar.B_CAR);
            }

            consoleView.displayError(
                    "Invalid selection. "
                            + "Please enter A or B."
            );
        }
    }
}
