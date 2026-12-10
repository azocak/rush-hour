
package hu.nye.progtech.game;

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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MoveValidatorTest {

    private final MoveValidator validator = new MoveValidator();

    // 1. Szabályos vízszintes mozgatás
    @Test
    void shouldAllowValidHorizontalMove() {
        Board board = createBoard(List.of());

        Move move = new Move("A", Direction.RIGHT, 1);

        Optional<String> result = validator.validate(board, move);

        assertTrue(result.isEmpty(),
                "A szabályos vízszintes mozgatást engedélyezni kell.");
    }

    // 2. Szabályos függőleges mozgatás
    @Test
    void shouldAllowValidVerticalMove() {
        Board board = createBoard(List.of());

        Move move = new Move("B", Direction.DOWN, 1);

        Optional<String> result = validator.validate(board, move);

        assertTrue(result.isEmpty(),
                "A szabályos függőleges mozgatást engedélyezni kell.");
    }

    // 3. Nem megfelelő irányú mozgatás
    @Test
    void shouldRejectInvalidDirection() {
        Board board = createBoard(List.of());

        Move move = new Move("A", Direction.UP, 1);

        Optional<String> result = validator.validate(board, move);

        assertTrue(result.isPresent(),
                "A vízszintes járművet nem lehet függőlegesen mozgatni.");
    }

    // 4. Nem létező jármű
    @Test
    void shouldRejectUnknownVehicle() {
        Board board = createBoard(List.of());

        Move move = new Move("UNKNOWN", Direction.RIGHT, 1);

        Optional<String> result = validator.validate(board, move);

        assertTrue(result.isPresent(),
                "A nem létező jármű mozgatását el kell utasítani.");
    }

    // 5. Másik jármű akadályozza a mozgást
    @Test
    void shouldRejectMoveWhenPathIsBlocked() {
        Vehicle obstacle = new Vehicle(
                "OBS1",
                VehicleType.OBSTACLE,
                null,
                new Position(2, 3),
                Orientation.HORIZONTAL,
                2
        );

        Board board = createBoard(List.of(obstacle));

        Move move = new Move("A", Direction.RIGHT, 1);

        Optional<String> result = validator.validate(board, move);

        assertTrue(result.isPresent(),
                "Az akadályba ütköző mozgatást el kell utasítani.");
    }

    // 6. A hőskocsi szabályosan eléri a saját kijáratát
    @Test
    void shouldAllowHeroCarToReachRightExit() {
        Board board = createBoard(List.of());

        Move move = new Move("A", Direction.RIGHT, 4);

        Optional<String> result = validator.validate(board, move);

        assertTrue(result.isEmpty(),
                "Az A autónak el kell érnie a saját kijáratát.");
    }

    // 7. A második hőskocsi szabályosan eléri a saját kijáratát
    @Test
    void shouldAllowSecondHeroCarToReachBottomExit() {
        Board board = createBoard(List.of());

        Move move = new Move("B", Direction.DOWN, 5);

        Optional<String> result = validator.validate(board, move);

        assertTrue(result.isEmpty(),
                "A B autónak el kell érnie a saját kijáratát.");
    }

    // 8. Túllépés a bal oldali táblahatáron
    @Test
    void shouldRejectMoveBeyondLeftBoundary() {
        Board board = createBoard(List.of());

        Move move = new Move("A", Direction.LEFT, 2);

        Optional<String> result = validator.validate(board, move);

        assertTrue(result.isPresent(),
                "A jármű nem lépheti át a bal oldali táblahatárt.");
    }

    // 9. Null tábla ellenőrzése
    @Test
    void shouldThrowExceptionWhenBoardIsNull() {
        Move move = new Move("A", Direction.RIGHT, 1);

        assertThrows(NullPointerException.class,
                () -> validator.validate(null, move));
    }

    // 10. Null lépés ellenőrzése
    @Test
    void shouldThrowExceptionWhenMoveIsNull() {
        Board board = createBoard(List.of());

        assertThrows(NullPointerException.class,
                () -> validator.validate(board, null));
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

        List<Vehicle> vehicles = new java.util.ArrayList<>();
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

    @Test
    void shouldAllowHeroCarToReachItsOwnExit() {
        Board board = createBoard(List.of());

        Move move = new Move("A", Direction.RIGHT, 4);

        Optional<String> result = validator.validate(board, move);

        assertTrue(result.isEmpty(),
                "A hőskocsinak ki kell jutnia a saját kijáratán.");
    }

    @Test
    void shouldAllowSecondHeroCarToReachItsOwnExit() {
        Board board = createBoard(List.of());

        Move move = new Move("B", Direction.DOWN, 5);

        Optional<String> result = validator.validate(board, move);

        assertTrue(result.isEmpty(),
                "A második hőskocsinak is ki kell jutnia a saját kijáratán.");
    }

    @Test
    void shouldRejectObstacleLeavingBoard() {
        Vehicle obstacle = new Vehicle(
                "OBS1",
                VehicleType.OBSTACLE,
                null,
                new Position(4, 3),
                Orientation.HORIZONTAL,
                2
        );

        Board board = createBoard(List.of(obstacle));

        Move move = new Move("OBS1", Direction.RIGHT, 2);

        Optional<String> result = validator.validate(board, move);

        assertTrue(result.isPresent(),
                "A normál akadály nem hagyhatja el a táblát.");
    }

    @Test
    void shouldRejectHeroCarMovingBeyondItsExit() {
        Board board = createBoard(List.of());

        Move move = new Move("A", Direction.RIGHT, 5);

        Optional<String> result = validator.validate(board, move);

        assertTrue(result.isPresent(),
                "A hőskocsi nem léphet túl a saját kijárati mezőjén.");
    }


    @Test
    void shouldRejectMoveBeyondMaximumAllowedDistance() {
        Board board = createBoard(List.of());

        Move move = new Move("A", Direction.RIGHT, 8);

        Optional<String> result = validator.validate(board, move);

        assertTrue(
                result.isPresent(),
                "A mozgatás nem haladhatja meg a tábla méretéhez kötött felső korlátot."
        );
    }

    @Test
    void shouldRejectHeroCarUsingWrongExit() {
        Board board = createBoard(List.of());

        Move move = new Move("A", Direction.LEFT, 2);

        Optional<String> result = validator.validate(board, move);

        assertTrue(result.isPresent(),
                "A hőskocsi csak a saját kijáratán távozhat.");
    }
}
