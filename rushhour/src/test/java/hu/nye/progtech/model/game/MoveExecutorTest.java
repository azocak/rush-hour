package hu.nye.progtech.model.game;

import hu.nye.progtech.game.Move;
import hu.nye.progtech.game.MoveExecutor;
import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Direction;
import hu.nye.progtech.model.Exit;
import hu.nye.progtech.model.HeroCar;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleType;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoveExecutorTest {

    private final MoveExecutor executor = new MoveExecutor();

    // 1. Szabályos vízszintes mozgatás
    @Test
    void shouldExecuteValidHorizontalMove() {

        Board board = createBoard(List.of());

        Move move = new Move("A", Direction.RIGHT, 1);

        Board updatedBoard = executor.execute(board, move);

        Vehicle movedVehicle = updatedBoard.findVehicleById("A")
                .orElseThrow();

        assertEquals(
                new Position(2, 2),
                movedVehicle.position(),
                "Az A autónak egy mezővel jobbra kell kerülnie."
        );

        assertNotSame(
                board,
                updatedBoard,
                "A végrehajtásnak új Board objektumot kell létrehoznia."
        );
    }

    // 2. Szabályos függőleges mozgatás
    @Test
    void shouldExecuteValidVerticalMove() {

        Board board = createBoard(List.of());

        Move move = new Move("B", Direction.DOWN, 1);

        Board updatedBoard = executor.execute(board, move);

        Vehicle movedVehicle = updatedBoard.findVehicleById("B")
                .orElseThrow();

        assertEquals(
                new Position(1, 5),
                movedVehicle.position(),
                "A B autónak egy mezővel lefelé kell kerülnie."
        );
    }

    // 3. A többi jármű változatlan marad
    @Test
    void shouldPreserveOtherVehicles() {

        Vehicle obstacle = new Vehicle(
                "OBS1",
                VehicleType.OBSTACLE,
                null,
                new Position(4, 1),
                Orientation.VERTICAL,
                2
        );

        Board board = createBoard(List.of(obstacle));

        Move move = new Move("A", Direction.RIGHT, 1);

        Board updatedBoard = executor.execute(board, move);

        Vehicle originalObstacle = board.findVehicleById("OBS1")
                .orElseThrow();

        Vehicle updatedObstacle = updatedBoard.findVehicleById("OBS1")
                .orElseThrow();

        assertSame(
                originalObstacle,
                updatedObstacle,
                "A nem mozgatott jármű objektumát változatlanul kell megőrizni."
        );
    }

    // 4. A tábla mérete és kijáratai változatlanok
    @Test
    void shouldPreserveBoardDimensionsAndExits() {

        Board board = createBoard(List.of());

        Move move = new Move("A", Direction.RIGHT, 1);

        Board updatedBoard = executor.execute(board, move);

        assertEquals(board.rows(), updatedBoard.rows());
        assertEquals(board.columns(), updatedBoard.columns());

        assertEquals(
                board.exits(),
                updatedBoard.exits(),
                "A kijáratok nem változhatnak meg mozgatáskor."
        );
    }

    // 5. Az eredeti Board változatlan marad
    @Test
    void shouldNotModifyOriginalBoard() {

        Board originalBoard = createBoard(List.of());

        Position originalPosition = originalBoard
                .findVehicleById("A")
                .orElseThrow()
                .position();

        Move move = new Move("A", Direction.RIGHT, 1);

        Board updatedBoard = executor.execute(originalBoard, move);

        Vehicle originalVehicle = originalBoard
                .findVehicleById("A")
                .orElseThrow();

        Vehicle updatedVehicle = updatedBoard
                .findVehicleById("A")
                .orElseThrow();

        assertEquals(
                originalPosition,
                originalVehicle.position(),
                "Az eredeti jármű pozíciója nem változhat meg."
        );

        assertEquals(
                new Position(2, 2),
                updatedVehicle.position()
        );

        assertNotSame(originalVehicle, updatedVehicle);
    }

    // 6. Nem létező jármű kezelése
    @Test
    void shouldThrowExceptionWhenVehicleDoesNotExist() {

        Board board = createBoard(List.of());

        Move move = new Move("UNKNOWN", Direction.RIGHT, 1);

        assertThrows(
                IllegalArgumentException.class,
                () -> executor.execute(board, move)
        );
    }

    // 7. Null Board kezelése
    @Test
    void shouldThrowExceptionWhenBoardIsNull() {

        Move move = new Move("A", Direction.RIGHT, 1);

        assertThrows(
                NullPointerException.class,
                () -> executor.execute(null, move)
        );
    }

    // 8. Null Move kezelése
    @Test
    void shouldThrowExceptionWhenMoveIsNull() {

        Board board = createBoard(List.of());

        assertThrows(
                NullPointerException.class,
                () -> executor.execute(board, null)
        );
    }

    // Közös tesztpálya létrehozása
    private Board createBoard(List<Vehicle> additionalVehicles) {

        Vehicle aCar = new Vehicle(
                "A",
                VehicleType.HERO,
                HeroCar.A_CAR,
                new Position(2, 1),
                Orientation.HORIZONTAL,
                2
        );

        Vehicle bCar = new Vehicle(
                "B",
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

        List<Vehicle> vehicles = new ArrayList<>();
        vehicles.add(aCar);
        vehicles.add(bCar);
        vehicles.addAll(additionalVehicles);

        return new Board(
                6,
                6,
                vehicles,
                List.of(aExit, bExit)
        );
    }
}
