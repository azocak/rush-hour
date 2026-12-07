package hu.nye.progtech.model.ai;

import hu.nye.progtech.ai.RandomAI;
import hu.nye.progtech.game.GameEngine;
import hu.nye.progtech.game.Move;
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
import java.util.random.RandomGenerator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RandomAITest {

    private GameEngine gameEngine;
    private RandomGenerator random;
    private RandomAI randomAI;
    private Board board;

    @BeforeEach
    void setUp() {
        gameEngine = mock(GameEngine.class);
        random = mock(RandomGenerator.class);

        randomAI = new RandomAI(gameEngine, random);

        board = createBoard();
    }

    @Test
    void shouldSelectRandomMovableVehicleAndOneOfItsMoves() {
        Move aCarMove = new Move("A01", Direction.RIGHT, 1);

        Move bCarMove1 = new Move("B01", Direction.DOWN, 1);
        Move bCarMove2 = new Move("B01", Direction.DOWN, 2);
        Move bCarMove3 = new Move("B01", Direction.UP, 1);

        when(gameEngine.getPossibleMoves(board, "A01"))
                .thenReturn(List.of(aCarMove));

        when(gameEngine.getPossibleMoves(board, "B01"))
                .thenReturn(List.of(
                        bCarMove1,
                        bCarMove2,
                        bCarMove3
                ));

        when(gameEngine.getPossibleMoves(board, "C01"))
                .thenReturn(List.of());

        // A két mozgatható jármű közül a másodikat választjuk.
        when(random.nextInt(2)).thenReturn(1);

        // A kiválasztott jármű három lépése közül a harmadikat választjuk.
        when(random.nextInt(3)).thenReturn(2);

        Optional<Move> result = randomAI.chooseMove(board);

        assertEquals(Optional.of(bCarMove3), result);
    }

    @Test
    void shouldReturnEmptyWhenNoVehicleCanMove() {
        when(gameEngine.getPossibleMoves(board, "A01"))
                .thenReturn(List.of());

        when(gameEngine.getPossibleMoves(board, "B01"))
                .thenReturn(List.of());

        when(gameEngine.getPossibleMoves(board, "C01"))
                .thenReturn(List.of());

        Optional<Move> result = randomAI.chooseMove(board);

        assertEquals(Optional.empty(), result);
    }

    @Test
    void shouldRejectNullBoard() {
        assertThrows(
                NullPointerException.class,
                () -> randomAI.chooseMove(null)
        );
    }

    @Test
    void shouldRejectNullGameEngine() {
        assertThrows(
                NullPointerException.class,
                () -> new RandomAI(null, random)
        );
    }

    @Test
    void shouldRejectNullRandomGenerator() {
        assertThrows(
                NullPointerException.class,
                () -> new RandomAI(gameEngine, null)
        );
    }

    private Board createBoard() {
        List<Vehicle> vehicles = List.of(
                new Vehicle(
                        "A01",
                        VehicleType.HERO,
                        HeroCar.A_CAR,
                        new Position(2, 0),
                        Orientation.HORIZONTAL,
                        2
                ),
                new Vehicle(
                        "B01",
                        VehicleType.HERO,
                        HeroCar.B_CAR,
                        new Position(0, 4),
                        Orientation.VERTICAL,
                        2
                ),
                new Vehicle(
                        "C01",
                        VehicleType.OBSTACLE,
                        null,
                        new Position(4, 0),
                        Orientation.VERTICAL,
                        2
                )
        );

        List<Exit> exits = List.of(
                new Exit(
                        new Position(2, 6),
                        Direction.RIGHT,
                        HeroCar.A_CAR
                ),
                new Exit(
                        new Position(6, 4),
                        Direction.DOWN,
                        HeroCar.B_CAR
                )
        );

        return new Board(6, 6, vehicles, exits);
    }


    @Test
    void shouldSelectOnlyMovableVehicleWhenOthersCannotMove() {
        Move aCarMove1 = new Move("A01", Direction.RIGHT, 1);
        Move aCarMove2 = new Move("A01", Direction.RIGHT, 2);

        when(gameEngine.getPossibleMoves(board, "A01"))
                .thenReturn(List.of(aCarMove1, aCarMove2));

        when(gameEngine.getPossibleMoves(board, "B01"))
                .thenReturn(List.of());

        when(gameEngine.getPossibleMoves(board, "C01"))
                .thenReturn(List.of());

        // Csak egyetlen mozgatható jármű van.
        when(random.nextInt(1)).thenReturn(0);

        // A két lehetséges lépés közül a másodikat választjuk.
        when(random.nextInt(2)).thenReturn(1);

        Optional<Move> result = randomAI.chooseMove(board);

        assertEquals(Optional.of(aCarMove2), result);
    }

}
