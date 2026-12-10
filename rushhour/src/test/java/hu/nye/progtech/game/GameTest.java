package hu.nye.progtech.game;

import hu.nye.progtech.ai.MoveStrategy;
import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Direction;
import hu.nye.progtech.model.Exit;
import hu.nye.progtech.model.HeroCar;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class GameTest {

    private GameEngine gameEngine;
    private GameSetup gameSetup;
    private MoveStrategy moveStrategy;
    private Game game;

    @BeforeEach
    void setUp() {
        gameEngine = new GameEngine(
                new MoveValidator(),
                new MoveExecutor()
        );
        gameSetup = new GameSetup(createBoard(), HeroCar.A_CAR);
        moveStrategy = mock(MoveStrategy.class);
        game = new Game(gameSetup, gameEngine, moveStrategy);
    }

    @Test
    void shouldCreateGameInProgress() {
        assertEquals(GameState.IN_PROGRESS, game.state());
    }

    @Test
    void shouldCreateGameInWonState() {
        Game winningGame = new Game(
                new GameSetup(createWinningBoard(), HeroCar.A_CAR),
                gameEngine,
                moveStrategy
        );

        assertEquals(GameState.WON, winningGame.state());
    }

    @Test
    void shouldRejectUnplayableInitialBoard() {
        GameSetup unplayableSetup = new GameSetup(
                createUnplayableBoard(),
                HeroCar.A_CAR
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Game(unplayableSetup, gameEngine, moveStrategy)
        );
    }

    @Test
    void shouldThrowExceptionWhenSetupIsNull() {
        assertThrows(
                NullPointerException.class,
                () -> new Game(null, gameEngine, moveStrategy)
        );
    }

    @Test
    void shouldThrowExceptionWhenGameEngineIsNull() {
        assertThrows(
                NullPointerException.class,
                () -> new Game(gameSetup, null, moveStrategy)
        );
    }

    @Test
    void shouldThrowExceptionWhenMoveStrategyIsNull() {
        assertThrows(
                NullPointerException.class,
                () -> new Game(gameSetup, gameEngine, null)
        );
    }

    @Test
    void shouldReturnCurrentBoard() {
        assertSame(gameSetup.board(), game.currentBoard());
    }

    @Test
    void shouldReturnCurrentGameState() {
        assertEquals(GameState.IN_PROGRESS, game.state());
    }

    @Test
    void shouldReturnOriginalGameSetup() {
        assertSame(gameSetup, game.gameSetup());
    }

    @Test
    void shouldLoadBoardAndRecalculateGameState() {
        Board winningBoard = createWinningBoard();

        game.loadBoard(winningBoard);

        assertSame(winningBoard, game.currentBoard());
        assertEquals(GameState.WON, game.state());
        assertEquals(Optional.of(Winner.HUMAN), game.winner());
    }

    @Test
    void shouldThrowExceptionWhenLoadedBoardIsNull() {
        assertThrows(
                NullPointerException.class,
                () -> game.loadBoard(null)
        );
    }

    @Test
    void shouldRejectUnplayableLoadedBoardWithoutChangingCurrentGame() {
        Board originalBoard = game.currentBoard();
        Board unplayableBoard = createUnplayableBoard();

        assertThrows(
                IllegalArgumentException.class,
                () -> game.loadBoard(unplayableBoard)
        );

        assertSame(originalBoard, game.currentBoard());
        assertEquals(GameState.IN_PROGRESS, game.state());
    }

    @Test
    void shouldProcessValidMoveSuccessfully() {
        Move move = new Move("A01", Direction.RIGHT, 1);

        MoveResult result = game.processMove(move);

        assertTrue(result.successful());
        assertEquals(GameState.IN_PROGRESS, game.state());
        assertTrue(gameEngine.hasAnyPossibleMove(game.currentBoard()));
        assertEquals(
                new Position(2, 2),
                game.currentBoard()
                        .findVehicleById("A01")
                        .orElseThrow()
                        .position()
        );
        assertNotSame(gameSetup.board(), game.currentBoard());
    }

    @Test
    void shouldKeepBoardUnchangedAfterInvalidMove() {
        Board originalBoard = game.currentBoard();
        Move invalidMove = new Move("A01", Direction.UP, 1);

        MoveResult result = game.processMove(invalidMove);

        assertFalse(result.successful());
        assertSame(originalBoard, game.currentBoard());
        assertEquals(GameState.IN_PROGRESS, game.state());
    }

    @Test
    void shouldSetGameStateToWonAfterWinningMove() {
        Game gameBeforeWinningMove = new Game(
                new GameSetup(createBoardBeforeHumanWin(), HeroCar.A_CAR),
                gameEngine,
                moveStrategy
        );

        MoveResult result = gameBeforeWinningMove.processMove(
                new Move("A01", Direction.RIGHT, 1)
        );

        assertTrue(result.successful());
        assertEquals(GameState.WON, gameBeforeWinningMove.state());
        assertEquals(
                Optional.of(Winner.HUMAN),
                gameBeforeWinningMove.winner()
        );
    }

    @Test
    void shouldRejectMoveAfterGameHasWon() {
        Game winningGame = new Game(
                new GameSetup(createWinningBoard(), HeroCar.A_CAR),
                gameEngine,
                moveStrategy
        );

        MoveResult result = winningGame.processMove(
                new Move("A01", Direction.LEFT, 1)
        );

        assertFalse(result.successful());
        assertEquals(GameState.WON, winningGame.state());
    }

    @Test
    void shouldThrowExceptionWhenMoveIsNull() {
        assertThrows(
                NullPointerException.class,
                () -> game.processMove(null)
        );
    }

    @Test
    void shouldExecuteComputerMoveOnlyWhenExplicitlyRequested() {
        Move computerMove = new Move("B01", Direction.DOWN, 1);
        when(moveStrategy.chooseMove(game.currentBoard()))
                .thenReturn(Optional.of(computerMove));

        Optional<MoveResult> result = game.processComputerMove();

        assertTrue(result.isPresent());
        assertTrue(result.orElseThrow().successful());
        assertEquals(
                new Position(1, 5),
                game.currentBoard()
                        .findVehicleById("B01")
                        .orElseThrow()
                        .position()
        );
        verify(moveStrategy).chooseMove(gameSetup.board());
    }

    @Test
    void shouldRejectEmptyComputerMoveForPlayableBoard() {
        Board originalBoard = game.currentBoard();
        when(moveStrategy.chooseMove(any(Board.class)))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalStateException.class,
                game::processComputerMove
        );

        assertSame(originalBoard, game.currentBoard());
        assertEquals(GameState.IN_PROGRESS, game.state());
    }

    @Test
    void shouldNotRequestComputerMoveWhenGameHasEnded() {
        Game winningGame = new Game(
                new GameSetup(createWinningBoard(), HeroCar.A_CAR),
                gameEngine,
                moveStrategy
        );

        assertTrue(winningGame.processComputerMove().isEmpty());
        verifyNoInteractions(moveStrategy);
    }

    @Test
    void shouldReturnEmptyWinnerWhenGameIsNotWon() {
        assertTrue(game.winner().isEmpty());
    }

    @Test
    void shouldIdentifyComputerAsWinnerWhenComputerCarReachesExit() {
        Game computerWinningGame = new Game(
                new GameSetup(createWinningBoard(), HeroCar.B_CAR),
                gameEngine,
                moveStrategy
        );

        assertEquals(
                Optional.of(Winner.COMPUTER),
                computerWinningGame.winner()
        );
    }

    private Board createBoard() {
        List<Vehicle> vehicles = List.of(
                new Vehicle(
                        "A01",
                        VehicleType.HERO,
                        HeroCar.A_CAR,
                        new Position(2, 1),
                        Orientation.HORIZONTAL,
                        2
                ),
                new Vehicle(
                        "B01",
                        VehicleType.HERO,
                        HeroCar.B_CAR,
                        new Position(0, 5),
                        Orientation.VERTICAL,
                        2
                )
        );

        return new Board(6, 6, vehicles, createExits());
    }

    private Board createUnplayableBoard() {
        List<Vehicle> vehicles = List.of(
                new Vehicle(
                        "A01",
                        VehicleType.HERO,
                        HeroCar.A_CAR,
                        new Position(2, 2),
                        Orientation.HORIZONTAL,
                        2
                ),
                new Vehicle(
                        "B01",
                        VehicleType.HERO,
                        HeroCar.B_CAR,
                        new Position(1, 1),
                        Orientation.VERTICAL,
                        3
                ),
                new Vehicle(
                        "C01",
                        VehicleType.OBSTACLE,
                        null,
                        new Position(1, 4),
                        Orientation.VERTICAL,
                        3
                ),
                new Vehicle(
                        "D01",
                        VehicleType.OBSTACLE,
                        null,
                        new Position(0, 0),
                        Orientation.HORIZONTAL,
                        3
                ),
                new Vehicle(
                        "E01",
                        VehicleType.OBSTACLE,
                        null,
                        new Position(0, 3),
                        Orientation.HORIZONTAL,
                        3
                ),
                new Vehicle(
                        "F01",
                        VehicleType.OBSTACLE,
                        null,
                        new Position(4, 0),
                        Orientation.HORIZONTAL,
                        3
                ),
                new Vehicle(
                        "G01",
                        VehicleType.OBSTACLE,
                        null,
                        new Position(4, 3),
                        Orientation.HORIZONTAL,
                        3
                )
        );

        return new Board(
                6,
                6,
                vehicles,
                List.of(
                        new Exit(
                                new Position(2, 6),
                                Direction.RIGHT,
                                HeroCar.A_CAR
                        ),
                        new Exit(
                                new Position(6, 1),
                                Direction.DOWN,
                                HeroCar.B_CAR
                        )
                )
        );
    }

    private Board createWinningBoard() {
        List<Vehicle> vehicles = List.of(
                new Vehicle(
                        "A01",
                        VehicleType.HERO,
                        HeroCar.A_CAR,
                        new Position(2, 5),
                        Orientation.HORIZONTAL,
                        2
                ),
                new Vehicle(
                        "B01",
                        VehicleType.HERO,
                        HeroCar.B_CAR,
                        new Position(0, 5),
                        Orientation.VERTICAL,
                        2
                )
        );

        return new Board(6, 6, vehicles, createExits());
    }

    private Board createBoardBeforeHumanWin() {
        List<Vehicle> vehicles = List.of(
                new Vehicle(
                        "A01",
                        VehicleType.HERO,
                        HeroCar.A_CAR,
                        new Position(2, 4),
                        Orientation.HORIZONTAL,
                        2
                ),
                new Vehicle(
                        "B01",
                        VehicleType.HERO,
                        HeroCar.B_CAR,
                        new Position(0, 5),
                        Orientation.VERTICAL,
                        2
                )
        );

        return new Board(6, 6, vehicles, createExits());
    }

    private List<Exit> createExits() {
        return List.of(
                new Exit(
                        new Position(2, 6),
                        Direction.RIGHT,
                        HeroCar.A_CAR
                ),
                new Exit(
                        new Position(6, 5),
                        Direction.DOWN,
                        HeroCar.B_CAR
                )
        );
    }
}
