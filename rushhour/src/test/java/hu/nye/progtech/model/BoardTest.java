package hu.nye.progtech.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardTest {

    private Board createValidBoard() {
        List<Vehicle> vehicles = List.of(
                new Vehicle(
                        "H01",
                        VehicleType.HERO,
                        HeroCar.A_CAR,
                        new Position(1, 1),
                        Orientation.HORIZONTAL,
                        2
                ),
                new Vehicle(
                        "C01",
                        VehicleType.HERO,
                        HeroCar.B_CAR,
                        new Position(3, 3),
                        Orientation.HORIZONTAL,
                        2
                ),
                new Vehicle(
                        "O01",
                        VehicleType.OBSTACLE,
                        null,
                        new Position(0, 0),
                        Orientation.VERTICAL,
                        2
                )
        );

        List<Exit> exits = List.of(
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
        );

        return new Board(6, 6, vehicles, exits);
    }


    @Test
    void shouldCreateValidBoard() {
        Board board = createValidBoard();

        assertEquals(6, board.rows());
        assertEquals(6, board.columns());
        assertEquals(3, board.vehicles().size());
        assertEquals(2, board.exits().size());
    }

    @Test
    void shouldCreateNewBoardWhenUpdatingExistingVehicle() {
        Board originalBoard = createValidBoard();
        Vehicle originalVehicle = originalBoard.findVehicleById("O01")
                .orElseThrow();
        Vehicle unchangedVehicle = originalBoard.findVehicleById("H01")
                .orElseThrow();

        Vehicle updatedVehicle = originalVehicle.withPosition(
                new Position(1, 0)
        );
        Board updatedBoard = originalBoard.withUpdatedVehicle(updatedVehicle);

        assertEquals(
                new Position(0, 0),
                originalBoard.findVehicleById("O01")
                        .orElseThrow().position()
        );
        assertEquals(
                new Position(1, 0),
                updatedBoard.findVehicleById("O01")
                        .orElseThrow().position()
        );
        assertSame(
                unchangedVehicle,
                updatedBoard.findVehicleById("H01").orElseThrow()
        );
        assertNotSame(originalBoard, updatedBoard);
        assertEquals(originalBoard.rows(), updatedBoard.rows());
        assertEquals(originalBoard.columns(), updatedBoard.columns());
        assertEquals(originalBoard.exits(), updatedBoard.exits());
    }

    @Test
    void shouldRejectUpdateForUnknownVehicle() {
        Board board = createValidBoard();
        Vehicle unknownVehicle = new Vehicle(
                "UNKNOWN",
                VehicleType.OBSTACLE,
                null,
                new Position(4, 0),
                Orientation.HORIZONTAL,
                2
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> board.withUpdatedVehicle(unknownVehicle)
        );
    }

    @Test
    void shouldValidateBoardAfterUpdatingVehicle() {
        Board board = createValidBoard();
        Vehicle obstacle = board.findVehicleById("O01").orElseThrow();
        Vehicle overlappingObstacle = obstacle.withPosition(
                new Position(1, 1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> board.withUpdatedVehicle(overlappingObstacle)
        );
    }

    @Test
    void shouldRejectNullUpdatedVehicle() {
        Board board = createValidBoard();

        assertThrows(
                NullPointerException.class,
                () -> board.withUpdatedVehicle(null)
        );
    }

    @Test
    void shouldDefensivelyCopyInputLists() {
        Board validBoard = createValidBoard();
        List<Vehicle> vehicles = new ArrayList<>(validBoard.vehicles());
        List<Exit> exits = new ArrayList<>(validBoard.exits());

        Board board = new Board(6, 6, vehicles, exits);

        vehicles.clear();
        exits.clear();

        assertEquals(3, board.vehicles().size());
        assertEquals(2, board.exits().size());
    }

    @Test
    void shouldExposeUnmodifiableVehicleAndExitLists() {
        Board board = createValidBoard();

        assertThrows(
                UnsupportedOperationException.class,
                () -> board.vehicles().clear()
        );
        assertThrows(
                UnsupportedOperationException.class,
                () -> board.exits().clear()
        );
    }

    @Test
    void shouldRejectNullExitList() {
        assertThrows(
                NullPointerException.class,
                () -> new Board(6, 6, List.of(), null)
        );
    }

    @Test
    void shouldSupportRectangularBoard() {
        Board board = new Board(
                4,
                7,
                List.of(
                        new Vehicle(
                                "H01",
                                VehicleType.HERO,
                                HeroCar.A_CAR,
                                new Position(1, 1),
                                Orientation.HORIZONTAL,
                                2
                        ),

                        new Vehicle(
                                "C01",
                                VehicleType.HERO,
                                HeroCar.B_CAR,
                                new Position(3, 3),
                                Orientation.HORIZONTAL,
                                2
                        )
                ),
                List.of(
                        new Exit(
                                new Position(1, 7),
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

        assertEquals(4, board.rows());
        assertEquals(7, board.columns());
    }

    @Test
    void shouldAcceptVerticalExitsAndWinningPositions() {
        Board upperExitBoard = new Board(
                6,
                6,
                List.of(
                        new Vehicle(
                                "H01",
                                VehicleType.HERO,
                                HeroCar.A_CAR,
                                new Position(-1, 1),
                                Orientation.VERTICAL,
                                2
                        ),
                        new Vehicle(
                                "C01",
                                VehicleType.HERO,
                                HeroCar.B_CAR,
                                new Position(3, 3),
                                Orientation.HORIZONTAL,
                                2
                        )
                ),
                List.of(
                        new Exit(
                                new Position(-1, 1),
                                Direction.UP,
                                HeroCar.A_CAR
                        ),
                        new Exit(
                                new Position(3, -1),
                                Direction.LEFT,
                                HeroCar.B_CAR
                        )
                )
        );

        Board lowerExitBoard = new Board(
                6,
                6,
                List.of(
                        new Vehicle(
                                "H01",
                                VehicleType.HERO,
                                HeroCar.A_CAR,
                                new Position(5, 1),
                                Orientation.VERTICAL,
                                2
                        ),
                        new Vehicle(
                                "C01",
                                VehicleType.HERO,
                                HeroCar.B_CAR,
                                new Position(3, 3),
                                Orientation.HORIZONTAL,
                                2
                        )
                ),
                List.of(
                        new Exit(
                                new Position(6, 1),
                                Direction.DOWN,
                                HeroCar.A_CAR
                        ),
                        new Exit(
                                new Position(3, -1),
                                Direction.LEFT,
                                HeroCar.B_CAR
                        )
                )
        );

        assertEquals(2, upperExitBoard.vehicles().size());
        assertEquals(2, lowerExitBoard.vehicles().size());
    }

    @Test
    void shouldRejectZeroRows() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(0, 6, List.of(), List.of())
        );
    }

    @Test
    void shouldRejectNegativeColumns() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(6, -1, List.of(), List.of())
        );
    }

    @Test
    void shouldRejectNullVehicleList() {
        assertThrows(
                NullPointerException.class,
                () -> new Board(6, 6, null, List.of())
        );
    }

    @Test
    void shouldRejectVehicleOutsideBoard() {
        Vehicle vehicle = new Vehicle(
                "H01",
                VehicleType.HERO,
                HeroCar.A_CAR,
                new Position(1, 6),
                Orientation.HORIZONTAL,
                2
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(
                        6,
                        6,
                        List.of(
                                vehicle,
                                new Vehicle(
                                        "C01",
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
                )
        );
    }

    @Test
    void shouldRejectOverlappingVehicles() {
        Vehicle human = new Vehicle(
                "H01",
                VehicleType.HERO,
                HeroCar.A_CAR,
                new Position(1, 1),
                Orientation.HORIZONTAL,
                2
        );

        Vehicle obstacle = new Vehicle(
                "A01",
                VehicleType.OBSTACLE,
                null,
                new Position(1, 2),
                Orientation.VERTICAL,
                2
        );

        Vehicle computer = new Vehicle(
                "C01",
                VehicleType.HERO,
                HeroCar.B_CAR,
                new Position(3, 3),
                Orientation.HORIZONTAL,
                2
        );

        BoardValidationException exception = assertThrows(
                BoardValidationException.class,
                () -> new Board(
                        6,
                        6,
                        List.of(human, obstacle, computer),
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
                )
        );

        assertEquals("H01", exception.subjectId());
        assertEquals("A01", exception.relatedId());
    }

    @Test
    void shouldRejectDuplicateVehicleIds() {
        Vehicle human = new Vehicle(
                "H01",
                VehicleType.HERO,
                HeroCar.A_CAR,
                new Position(1, 1),
                Orientation.HORIZONTAL,
                2
        );

        Vehicle computer = new Vehicle(
                "C01",
                VehicleType.HERO,
                HeroCar.B_CAR,
                new Position(3, 3),
                Orientation.HORIZONTAL,
                2
        );

        Vehicle first = new Vehicle(
                "A01",
                VehicleType.OBSTACLE,
                null,
                new Position(0, 0),
                Orientation.HORIZONTAL,
                2
        );

        Vehicle second = new Vehicle(
                "A01",
                VehicleType.OBSTACLE,
                null,
                new Position(2, 2),
                Orientation.HORIZONTAL,
                2
        );

        BoardValidationException exception = assertThrows(
                BoardValidationException.class,
                () -> new Board(
                        6,
                        6,
                        List.of(human, computer, first, second),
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
                )
        );

        assertEquals("A01", exception.subjectId());
        assertNull(exception.relatedId());
    }

    @Test
    void shouldRejectIncorrectNumberOfExits() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(
                        6,
                        6,
                        List.of(),
                        List.of(
                                new Exit(
                                        new Position(1, 6),
                                        Direction.RIGHT,
                                        HeroCar.A_CAR
                                )
                        )
                )
        );
    }

    @Test
    void shouldRejectExitOnWrongEdge() {
        Board board = createValidBoard();

        List<Exit> invalidExits = List.of(
                new Exit(
                        new Position(1, 4),
                        Direction.RIGHT,
                        HeroCar.A_CAR
                ),
                new Exit(
                        new Position(3, -1),
                        Direction.LEFT,
                        HeroCar.B_CAR
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(
                        board.rows(),
                        board.columns(),
                        board.vehicles(),
                        invalidExits
                )
        );
    }



    @Test
    void shouldRejectExitInWrongLane() {
        Board board = createValidBoard();

        List<Exit> invalidExits = List.of(
                new Exit(
                        new Position(2, 6),
                        Direction.RIGHT,
                        HeroCar.A_CAR
                ),
                new Exit(
                        new Position(3, -1),
                        Direction.LEFT,
                        HeroCar.B_CAR
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(
                        6,
                        6,
                        board.vehicles(),
                        invalidExits
                )
        );
    }


    @Test
    void shouldCheckPositionInsideBoard() {
        Board board = createValidBoard();

        // Ervenyes poziciok
        assertTrue(board.isInside(new Position(0, 0)));
        assertTrue(board.isInside(new Position(5, 5)));

        // A tabla meretein kivuli poziciok
        assertFalse(board.isInside(new Position(6, 0)));
        assertFalse(board.isInside(new Position(0, 6)));
    }


    @Test
    void shouldFindVehicleAtPosition() {
        Board board = createValidBoard();

        assertTrue(
                board.vehicleAt(new Position(1, 1)).isPresent()
        );

        assertEquals(
                "H01",
                board.vehicleAt(new Position(1, 1))
                        .orElseThrow()
                        .id()
        );

        assertTrue(
                board.vehicleAt(new Position(5, 5)).isEmpty()
        );
    }

    @Test
    void shouldFindVehicleById() {
        Board board = createValidBoard();

        assertTrue(board.findVehicleById("H01").isPresent());

        assertEquals(
                "C01",
                board.findVehicleById("C01")
                        .orElseThrow()
                        .id()
        );

        assertTrue(board.findVehicleById("UNKNOWN").isEmpty());
    }

    @Test
    void shouldValidateVehiclePlacement() {
        Board board = createValidBoard();

        Vehicle movedHuman = new Vehicle(
                "H01",
                VehicleType.HERO,
                HeroCar.A_CAR,
                new Position(1, 3),
                Orientation.HORIZONTAL,
                2
        );

        Vehicle overlappingVehicle = new Vehicle(
                "X01",
                VehicleType.OBSTACLE,
                null,
                new Position(1, 2),
                Orientation.VERTICAL,
                2
        );

        assertTrue(board.isValidPlacement(movedHuman));
        assertFalse(board.isValidPlacement(overlappingVehicle));
    }


    @Test
    void shouldRejectMissingHeroCar() {
        List<Vehicle> vehicles = List.of(
                new Vehicle(
                        "H01",
                        VehicleType.HERO,
                        HeroCar.A_CAR,
                        new Position(1, 1),
                        Orientation.HORIZONTAL,
                        2
                )
        );

        List<Exit> exits = List.of(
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
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(6, 6, vehicles, exits)
        );
    }

    @Test
    void shouldRejectDuplicateHeroCarIdentity() {
        List<Vehicle> vehicles = List.of(
                new Vehicle(
                        "H01",
                        VehicleType.HERO,
                        HeroCar.A_CAR,
                        new Position(1, 1),
                        Orientation.HORIZONTAL,
                        2
                ),
                new Vehicle(
                        "H02",
                        VehicleType.HERO,
                        HeroCar.A_CAR,
                        new Position(3, 3),
                        Orientation.HORIZONTAL,
                        2
                )
        );

        List<Exit> exits = List.of(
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
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(6, 6, vehicles, exits)
        );
    }

    @Test
    void shouldRejectTwoExitsForSameHeroCar() {
        List<Vehicle> vehicles = List.of(
                new Vehicle(
                        "H01",
                        VehicleType.HERO,
                        HeroCar.A_CAR,
                        new Position(1, 1),
                        Orientation.HORIZONTAL,
                        2
                ),
                new Vehicle(
                        "C01",
                        VehicleType.HERO,
                        HeroCar.B_CAR,
                        new Position(3, 3),
                        Orientation.HORIZONTAL,
                        2
                )
        );

        List<Exit> exits = List.of(
                new Exit(
                        new Position(1, 6),
                        Direction.RIGHT,
                        HeroCar.A_CAR
                ),
                new Exit(
                        new Position(3, -1),
                        Direction.LEFT,
                        HeroCar.A_CAR
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(6, 6, vehicles, exits)
        );
    }

}
