
package hu.nye.progtech.application;

import hu.nye.progtech.ai.MoveStrategy;
import hu.nye.progtech.ai.RandomAI;
import hu.nye.progtech.game.Game;
import hu.nye.progtech.game.GameEngine;
import hu.nye.progtech.game.MoveExecutor;
import hu.nye.progtech.game.MoveValidator;
import hu.nye.progtech.persistence.BoardLoader;
import hu.nye.progtech.persistence.BoardWriter;
import hu.nye.progtech.repository.JdbcScoreRepository;
import hu.nye.progtech.service.GameResultService;
import hu.nye.progtech.service.ScoreService;
import hu.nye.progtech.ui.CommandDispatcher;
import hu.nye.progtech.ui.ConsoleGameLoop;
import hu.nye.progtech.ui.ConsoleView;
import hu.nye.progtech.ui.InputHandler;
import hu.nye.progtech.ui.command.ComputerTurnCommand;
import hu.nye.progtech.ui.command.GameCommand;
import hu.nye.progtech.ui.command.LoadBoardCommand;
import hu.nye.progtech.ui.command.MoveVehicleCommand;
import hu.nye.progtech.ui.command.QuitGameCommand;
import hu.nye.progtech.ui.command.SaveGameCommand;
import hu.nye.progtech.ui.command.ShowHelpCommand;
import hu.nye.progtech.ui.command.ShowScoresCommand;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class GameApplication {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(GameApplication.class);


    public void start() throws IOException {
        LOGGER.info("Rush Hour application started.");

        InputHandler inputHandler = new InputHandler();
        ConsoleView consoleView = new ConsoleView();

        // Adatbázis és szolgáltatások inicializálása.
        Path databaseDirectory = Path.of("data");
        Files.createDirectories(databaseDirectory);

        JdbcScoreRepository scoreRepository =
                new JdbcScoreRepository(
                        "jdbc:h2:file:./data/rushhour"
                );

        ScoreService scoreService =
                new ScoreService(scoreRepository);

        GameResultService gameResultService =
                new GameResultService(scoreService);

        // A játék előkészítése.
        BoardLoader boardLoader = new BoardLoader();
        GameInitializer gameInitializer =
                new GameInitializer(
                        inputHandler,
                        consoleView,
                        boardLoader
                );

        Optional<GameInitialization> initialization =
                gameInitializer.initialize();

        if (initialization.isEmpty()) {
            LOGGER.info("Game startup cancelled.");
            return;
        }

        GameInitialization gameInitialization =
                initialization.get();

        // Játékmotor létrehozása.
        GameEngine gameEngine = new GameEngine(
                new MoveValidator(),
                new MoveExecutor()
        );

        // Számítógépes játékos stratégiája.
        MoveStrategy moveStrategy = new RandomAI(
                gameEngine,
                new Random()
        );

        // Játék létrehozása.
        Game game = new Game(
                gameInitialization.setup(),
                gameEngine,
                moveStrategy
        );

        Map<String, GameCommand> commands = Map.of(
                "MOVE", new MoveVehicleCommand(game, consoleView),
                "COMPUTER", new ComputerTurnCommand(game, consoleView),
                "SAVE", new SaveGameCommand(
                        game,
                        new BoardWriter(),
                        consoleView
                ),
                "LOAD", new LoadBoardCommand(
                        game,
                        boardLoader,
                        consoleView
                ),
                "SCORES", new ShowScoresCommand(scoreService, consoleView),
                "HELP", new ShowHelpCommand(consoleView),
                "QUIT", new QuitGameCommand(consoleView)
        );

        CommandDispatcher commandDispatcher = new CommandDispatcher(
                commands,
                consoleView
        );

        ConsoleGameLoop gameLoop = new ConsoleGameLoop(
                game,
                inputHandler,
                consoleView,
                commandDispatcher
        );

        LOGGER.info("Game started.");

        // Konzolos játékciklus elindítása.
        gameLoop.run();

        // Eredmény feldolgozása pontosan egyszer.
        LOGGER.info("Processing game result.");

        gameResultService.processResult(
                gameInitialization.player(),
                game.winner()
        );

        LOGGER.info("Rush Hour application finished.");
    }
}
