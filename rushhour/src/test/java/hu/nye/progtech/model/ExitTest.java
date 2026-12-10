
package hu.nye.progtech.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExitTest {

    @Test
    void shouldCreateValidExitForACar() {
        Exit exit = new Exit(
                new Position(2, 5),
                Direction.RIGHT,
                HeroCar.A_CAR
        );

        assertEquals(new Position(2, 5), exit.position());
        assertEquals(Direction.RIGHT, exit.direction());
        assertEquals(HeroCar.A_CAR, exit.targetCar());
    }

    @Test
    void shouldCreateValidExitForBCar() {
        Exit exit = new Exit(
                new Position(3, 0),
                Direction.LEFT,
                HeroCar.B_CAR
        );

        assertEquals(HeroCar.B_CAR, exit.targetCar());
    }

    @Test
    void shouldRejectNullPosition() {
        assertThrows(
                NullPointerException.class,
                () -> new Exit(
                        null,
                        Direction.RIGHT,
                        HeroCar.A_CAR
                )
        );
    }

    @Test
    void shouldRejectNullDirection() {
        assertThrows(
                NullPointerException.class,
                () -> new Exit(
                        new Position(2, 5),
                        null,
                        HeroCar.A_CAR
                )
        );
    }

    @Test
    void shouldRejectNullTargetCar() {
        assertThrows(
                NullPointerException.class,
                () -> new Exit(
                        new Position(2, 5),
                        Direction.RIGHT,
                        null
                )
        );
    }
}
