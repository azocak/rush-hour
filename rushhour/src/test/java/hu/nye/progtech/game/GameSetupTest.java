package hu.nye.progtech.game;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Direction;
import hu.nye.progtech.model.Exit;
import hu.nye.progtech.model.HeroCar;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.VehicleType;
import hu.nye.progtech.model.Orientation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameSetupTest {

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
    void shouldAssignBCarToComputerWhenHumanChoosesACar() {
        GameSetup setup = new GameSetup(
                createBoard(),
                HeroCar.A_CAR
        );

        assertEquals(HeroCar.B_CAR, setup.computerCar());
    }

    @Test
    void shouldAssignACarToComputerWhenHumanChoosesBCar() {
        GameSetup setup = new GameSetup(
                createBoard(),
                HeroCar.B_CAR
        );

        assertEquals(HeroCar.A_CAR, setup.computerCar());
    }

    @Test
    void shouldIdentifyHumanPlayer() {
        GameSetup setup = new GameSetup(
                createBoard(),
                HeroCar.A_CAR
        );

        assertEquals(
                PlayerType.HUMAN,
                setup.playerFor(HeroCar.A_CAR)
        );
    }

    @Test
    void shouldIdentifyComputerPlayer() {
        GameSetup setup = new GameSetup(
                createBoard(),
                HeroCar.A_CAR
        );

        assertEquals(
                PlayerType.COMPUTER,
                setup.playerFor(HeroCar.B_CAR)
        );
    }

    @Test
    void shouldRejectNullBoard() {
        assertThrows(
                NullPointerException.class,
                () -> new GameSetup(null, HeroCar.A_CAR)
        );
    }

    @Test
    void shouldRejectNullHumanCar() {
        assertThrows(
                NullPointerException.class,
                () -> new GameSetup(createBoard(), null)
        );
    }

    @Test
    void shouldRejectNullCarInPlayerFor() {
        GameSetup setup = new GameSetup(
                createBoard(),
                HeroCar.A_CAR
        );

        assertThrows(
                NullPointerException.class,
                () -> setup.playerFor(null)
        );
    }
}
