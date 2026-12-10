package hu.nye.progtech.game;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Direction;
import hu.nye.progtech.model.Exit;
import hu.nye.progtech.model.HeroCar;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleType;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameEngineTest {

    private GameEngine gameEngine;

    @BeforeEach
    void setUp() {
        gameEngine = new GameEngine(
                new MoveValidator(),
                new MoveExecutor()
        );
    }

    private Board createBoard() {

        Vehicle aCar = new Vehicle(
                "A01",
                VehicleType.HERO,
                HeroCar.A_CAR,
                new Position(2, 1),
                Orientation.HORIZONTAL,
                2
        );

        Vehicle bCar = new Vehicle(
                "B01",
                VehicleType.HERO,
                HeroCar.B_CAR,
                new Position(0, 5),
                Orientation.VERTICAL,
                2
        );

        Exit aExit = new Exit(
                new Position(2, 6),
                Direction.RIGHT,
                HeroCar.A_CAR
        );

        Exit bExit = new Exit(
                new Position(6, 5),
                Direction.DOWN,
                HeroCar.B_CAR
        );

        return new Board(
                6,
                6,
                List.of(aCar, bCar),
                List.of(aExit, bExit)
        );
    }

    // --------------------------------------------------
    // 1. getPossibleMoves() tesztek
    // --------------------------------------------------

    @Test
    void shouldReturnAllPossibleMovesForHorizontalVehicle() {

        Board board = createBoard();

        List<Move> moves = gameEngine.getPossibleMoves(
                board,
                "A01"
        );

        assertEquals(5, moves.size());

        assertTrue(moves.contains(
                new Move("A01", Direction.LEFT, 1)
        ));

        assertTrue(moves.contains(
                new Move("A01", Direction.RIGHT, 1)
        ));

        assertTrue(moves.contains(
                new Move("A01", Direction.RIGHT, 2)
        ));

        assertTrue(moves.contains(
                new Move("A01", Direction.RIGHT, 3)
        ));

        assertTrue(moves.contains(
                new Move("A01", Direction.RIGHT, 4)
        ));
    }

    @Test
    void shouldStopCheckingFurtherDistancesAfterFirstInvalidMove() {
        CountingMoveValidator countingValidator = new CountingMoveValidator();
        GameEngine engine = new GameEngine(
                countingValidator,
                new MoveExecutor()
        );
        Board board = createBoardWithBlockedRightPath();

        List<Move> moves = engine.getPossibleMoves(board, "A01");

        assertEquals(
                List.of(
                        new Move("A01", Direction.LEFT, 1),
                        new Move("A01", Direction.RIGHT, 1)
                ),
                moves
        );
        assertEquals(4, countingValidator.validationCount());
    }

    @Test
    void shouldReturnAllPossibleMovesForVerticalVehicle() {

        Board board = createBoard();

        List<Move> moves = gameEngine.getPossibleMoves(
                board,
                "B01"
        );

        assertEquals(5, moves.size());

        assertTrue(moves.contains(
                new Move("B01", Direction.DOWN, 1)
        ));

        assertTrue(moves.contains(
                new Move("B01", Direction.DOWN, 2)
        ));

        assertTrue(moves.contains(
                new Move("B01", Direction.DOWN, 3)
        ));

        assertTrue(moves.contains(
                new Move("B01", Direction.DOWN, 4)
        ));

        assertTrue(moves.contains(
                new Move("B01", Direction.DOWN, 5)
        ));
    }

    @Test
    void shouldReturnEmptyListForUnknownVehicle() {

        Board board = createBoard();

        List<Move> moves = gameEngine.getPossibleMoves(
                board,
                "UNKNOWN"
        );

        assertTrue(moves.isEmpty());
    }

    @Test
    void shouldThrowExceptionWhenBoardIsNull() {

        assertThrows(
                NullPointerException.class,
                () -> gameEngine.getPossibleMoves(
                        null,
                        "A01"
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenVehicleIdIsNull() {

        Board board = createBoard();

        assertThrows(
                NullPointerException.class,
                () -> gameEngine.getPossibleMoves(
                        board,
                        null
                )
        );
    }

    // --------------------------------------------------
    // 2. getAllPossibleMoves() tesztek
    // --------------------------------------------------

    @Test
    void shouldReturnMovesForAllVehicles() {

        Board board = createBoard();

        List<Move> moves = gameEngine.getAllPossibleMoves(board);

        assertEquals(10, moves.size());

        assertTrue(moves.stream().anyMatch(
                move -> move.vehicleId().equals("A01")
        ));

        assertTrue(moves.stream().anyMatch(
                move -> move.vehicleId().equals("B01")
        ));
    }

    @Test
    void shouldReturnImmutableListOfPossibleMoves() {

        Board board = createBoard();

        List<Move> moves = gameEngine.getAllPossibleMoves(board);

        assertThrows(
                UnsupportedOperationException.class,
                () -> moves.add(
                        new Move("A01", Direction.RIGHT, 1)
                )
        );
    }

    @Test
    void shouldRecognizeWhenAnyLegalMoveExists() {
        assertTrue(gameEngine.hasAnyPossibleMove(createBoard()));
    }

    @Test
    void shouldReturnFalseWhenNoLegalMoveExists() {
        assertFalse(gameEngine.hasAnyPossibleMove(createUnplayableBoard()));
    }

    @Test
    void shouldThrowExceptionWhenBoardIsNullForAnyMoveCheck() {
        assertThrows(
                NullPointerException.class,
                () -> gameEngine.hasAnyPossibleMove(null)
        );
    }

    @Test
    void shouldThrowExceptionWhenBoardIsNullForAllMoves() {

        assertThrows(
                NullPointerException.class,
                () -> gameEngine.getAllPossibleMoves(null)
        );
    }

    // --------------------------------------------------
    // 3. processMove() tesztek
    // --------------------------------------------------

    @Test
    void shouldExecuteValidMoveSuccessfully() {

        Board board = createBoard();

        Move move = new Move(
                "A01",
                Direction.RIGHT,
                1
        );

        MoveResult result = gameEngine.processMove(
                board,
                move
        );

        assertTrue(result.successful());

        assertEquals(move, result.move());

        assertNotSame(board, result.board());

        Vehicle movedVehicle = result.board()
                .findVehicleById("A01")
                .orElseThrow();

        assertEquals(
                new Position(2, 2),
                movedVehicle.position()
        );
    }

    @Test
    void shouldRejectInvalidMove() {

        Board board = createBoard();

        Move move = new Move(
                "A01",
                Direction.UP,
                1
        );

        MoveResult result = gameEngine.processMove(
                board,
                move
        );

        assertFalse(result.successful());

        assertEquals(board, result.board());

        assertFalse(result.message().isBlank());
    }

    @Test
    void shouldKeepOriginalBoardUnchangedAfterSuccessfulMove() {

        Board board = createBoard();

        Move move = new Move(
                "A01",
                Direction.RIGHT,
                1
        );

        gameEngine.processMove(board, move);

        Vehicle originalVehicle = board.findVehicleById("A01")
                .orElseThrow();

        assertEquals(
                new Position(2, 1),
                originalVehicle.position()
        );
    }

    @Test
    void shouldThrowExceptionWhenMoveIsNull() {

        Board board = createBoard();

        assertThrows(
                NullPointerException.class,
                () -> gameEngine.processMove(board, null)
        );
    }

    // --------------------------------------------------
    // 4. isGameWon() tesztek
    // --------------------------------------------------

    @Test
    void shouldRecognizeWinningPosition() {
        assertTrue(gameEngine.isGameWon(createWinningBoard()));
    }

    @Test
    void shouldFindWinningHeroCar() {
        assertEquals(
                Optional.of(HeroCar.A_CAR),
                gameEngine.findWinningHeroCar(createWinningBoard())
        );
    }

    @Test
    void shouldFindSecondWinningHeroCar() {
        Board winningBoard = new Board(
                6,
                6,
                List.of(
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
                                new Position(5, 5),
                                Orientation.VERTICAL,
                                2
                        )
                ),
                List.of(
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
                )
        );

        assertEquals(
                Optional.of(HeroCar.B_CAR),
                gameEngine.findWinningHeroCar(winningBoard)
        );
    }

    @Test
    void shouldReturnEmptyWhenNoHeroCarReachedItsExit() {
        assertTrue(gameEngine.findWinningHeroCar(createBoard()).isEmpty());
    }

    @Test
    void shouldThrowExceptionWhenBoardIsNullForWinningHeroSearch() {
        assertThrows(
                NullPointerException.class,
                () -> gameEngine.findWinningHeroCar(null)
        );
    }

    @Test
    void shouldReturnFalseWhenNoVehicleReachedItsExit() {

        Board board = createBoard();

        assertFalse(gameEngine.isGameWon(board));
    }

    @Test
    void shouldThrowExceptionWhenBoardIsNullForWinCheck() {

        assertThrows(
                NullPointerException.class,
                () -> gameEngine.isGameWon(null)
        );
    }

    private Board createWinningBoard() {
        Vehicle aCar = new Vehicle(
                "A01",
                VehicleType.HERO,
                HeroCar.A_CAR,
                new Position(2, 5),
                Orientation.HORIZONTAL,
                2
        );

        Vehicle bCar = new Vehicle(
                "B01",
                VehicleType.HERO,
                HeroCar.B_CAR,
                new Position(0, 5),
                Orientation.VERTICAL,
                2
        );

        return new Board(
                6,
                6,
                List.of(aCar, bCar),
                List.of(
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
                )
        );
    }

    private Board createBoardWithBlockedRightPath() {
        Vehicle aCar = new Vehicle(
                "A01",
                VehicleType.HERO,
                HeroCar.A_CAR,
                new Position(2, 1),
                Orientation.HORIZONTAL,
                2
        );
        Vehicle bCar = new Vehicle(
                "B01",
                VehicleType.HERO,
                HeroCar.B_CAR,
                new Position(0, 5),
                Orientation.VERTICAL,
                2
        );
        Vehicle obstacle = new Vehicle(
                "C01",
                VehicleType.OBSTACLE,
                null,
                new Position(2, 4),
                Orientation.HORIZONTAL,
                2
        );

        return new Board(
                6,
                6,
                List.of(aCar, bCar, obstacle),
                List.of(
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
                )
        );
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
                        new Position(6, 1),
                        Direction.DOWN,
                        HeroCar.B_CAR
                )
        );
    }

    private static class CountingMoveValidator extends MoveValidator {

        private int validationCount;

        @Override
        public Optional<String> validate(Board board, Move move) {
            validationCount++;
            return super.validate(board, move);
        }

        private int validationCount() {
            return validationCount;
        }
    }

    // --------------------------------------------------
    // 5. Konstruktor tesztek
    // --------------------------------------------------
    @Test
    void shouldRejectNullMoveValidator() {

        assertThrows(
                NullPointerException.class,
                () -> new GameEngine(
                        null,
                        new MoveExecutor()
                )
        );
    }

    @Test
    void shouldRejectNullMoveExecutor() {

        assertThrows(
                NullPointerException.class,
                () -> new GameEngine(
                        new MoveValidator(),
                        null
                )
        );
    }
}
