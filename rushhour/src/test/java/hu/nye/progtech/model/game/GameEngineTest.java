package hu.nye.progtech.model.game;


import hu.nye.progtech.game.GameEngine;
import hu.nye.progtech.game.Move;
import hu.nye.progtech.game.MoveExecutor;
import hu.nye.progtech.game.MoveResult;
import hu.nye.progtech.game.MoveValidator;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameEngineTest {

    private GameEngine gameEngine;

    @BeforeEach
    void setUp() {
        gameEngine = new GameEngine(
                new MoveValidator(),
                new MoveExecutor()
        );
    }

    /**
     * Alap tesztpálya létrehozása.
     *
     * A_CAR: vízszintes, a 2. sorban.
     * B_CAR: függőleges, az 5. oszlopban.
     */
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
    void shouldThrowExceptionWhenBoardIsNullForAllMoves() {

        assertThrows(
                NullPointerException.class,
                () -> gameEngine.getAllPossibleMoves(null)
        );
    }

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


    @Test
    void shouldRecognizeWinningPosition() {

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

        Board winningBoard = new Board(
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

        assertTrue(gameEngine.isGameWon(winningBoard));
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

    @Test
    void shouldNotConsiderWinningBoardAsStuck() {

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

        Board winningBoard = new Board(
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

        assertFalse(gameEngine.isGameStuck(winningBoard));
    }

    @Test
    void shouldReturnFalseWhenLegalMovesAreAvailable() {

        Board board = createBoard();

        assertFalse(gameEngine.isGameStuck(board));
    }

    @Test
    void shouldThrowExceptionWhenBoardIsNullForStuckCheck() {

        assertThrows(
                NullPointerException.class,
                () -> gameEngine.isGameStuck(null)
        );
    }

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
