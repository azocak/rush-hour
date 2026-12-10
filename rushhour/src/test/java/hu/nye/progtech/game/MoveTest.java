package hu.nye.progtech.game;

import hu.nye.progtech.model.Direction;
import hu.nye.progtech.model.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MoveTest {

    @Test
    void shouldCreateValidMove() {
        Move move = new Move(
                "A01",
                Direction.RIGHT,
                3
        );

        assertEquals("A01", move.vehicleId());
        assertEquals(Direction.RIGHT, move.direction());
        assertEquals(3, move.distance());
    }

    @Test
    void shouldRejectNullVehicleId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Move(null, Direction.RIGHT, 1)
        );
    }

    @Test
    void shouldRejectBlankVehicleId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Move("   ", Direction.RIGHT, 1)
        );
    }

    @Test
    void shouldRejectNullDirection() {
        assertThrows(
                NullPointerException.class,
                () -> new Move("A01", null, 1)
        );
    }

    @Test
    void shouldRejectZeroDistance() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Move("A01", Direction.RIGHT, 0)
        );
    }

    @Test
    void shouldRejectNegativeDistance() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Move("A01", Direction.RIGHT, -2)
        );
    }

    @Test
    void shouldCalculateDestinationForEveryDirection() {
        Position origin = new Position(4, 5);

        assertEquals(
                new Position(1, 5),
                new Move("A01", Direction.UP, 3).destinationFrom(origin)
        );
        assertEquals(
                new Position(7, 5),
                new Move("A01", Direction.DOWN, 3).destinationFrom(origin)
        );
        assertEquals(
                new Position(4, 2),
                new Move("A01", Direction.LEFT, 3).destinationFrom(origin)
        );
        assertEquals(
                new Position(4, 8),
                new Move("A01", Direction.RIGHT, 3).destinationFrom(origin)
        );
    }

    @Test
    void shouldRejectNullOriginWhenCalculatingDestination() {
        Move move = new Move("A01", Direction.RIGHT, 1);

        assertThrows(
                NullPointerException.class,
                () -> move.destinationFrom(null)
        );
    }
}
