package hu.nye.progtech.model.game;

import hu.nye.progtech.game.Move;
import hu.nye.progtech.game.MoveResult;
import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Direction;
import hu.nye.progtech.model.Exit;
import hu.nye.progtech.model.HeroCar;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleType;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MoveResultTest {

    private Board createBoard() {
        return new Board(
                6,
                6,
                List.of(
                        new Vehicle(
                                "A01",
                                VehicleType.HERO,
                                HeroCar.A_CAR,
                                new Position(1, 1),
                                Orientation.HORIZONTAL,
                                2
                        ),
                        new Vehicle(
                                "B01",
                                VehicleType.HERO,
                                HeroCar.B_CAR,
                                new Position(3, 3),
                                Orientation.HORIZONTAL,
                                2
                        )
                ),
                List.of(
                        new Exit(
                                new Position(1, 6),
                                Direction.RIGHT,
                                HeroCar.A_CAR
                        ),
                        new Exit(
                                new Position(3, -1),
                                Direction.LEFT,
                                HeroCar.B_CAR
                        )
                )
        );
    }

    @Test
    void shouldCreateSuccessfulMoveResult() {
        Board board = createBoard();

        Move move = new Move(
                "A01",
                Direction.RIGHT,
                1
        );

        MoveResult result = MoveResult.success(move, board);

        assertEquals(move, result.move());
        assertEquals(board, result.board());
        assertTrue(result.successful());
        assertEquals(
                "Move completed successfully.",
                result.message()
        );
    }

    @Test
    void shouldCreateFailedMoveResult() {
        Board board = createBoard();

        Move move = new Move(
                "A01",
                Direction.RIGHT,
                3
        );

        MoveResult result = MoveResult.failure(
                move,
                board,
                "The path is blocked."
        );

        assertEquals(move, result.move());
        assertEquals(board, result.board());
        assertFalse(result.successful());
        assertEquals("The path is blocked.", result.message());
    }

    @Test
    void shouldRejectNullMove() {
        assertThrows(
                NullPointerException.class,
                () -> new MoveResult(
                        null,
                        createBoard(),
                        true,
                        "Success"
                )
        );
    }

    @Test
    void shouldRejectNullBoard() {
        Move move = new Move(
                "A01",
                Direction.RIGHT,
                1
        );

        assertThrows(
                NullPointerException.class,
                () -> new MoveResult(
                        move,
                        null,
                        true,
                        "Success"
                )
        );
    }

    @Test
    void shouldRejectNullMessage() {
        Move move = new Move(
                "A01",
                Direction.RIGHT,
                1
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new MoveResult(
                        move,
                        createBoard(),
                        true,
                        null
                )
        );
    }

    @Test
    void shouldRejectBlankMessage() {
        Move move = new Move(
                "A01",
                Direction.RIGHT,
                1
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new MoveResult(
                        move,
                        createBoard(),
                        true,
                        "   "
                )
        );
    }
}
