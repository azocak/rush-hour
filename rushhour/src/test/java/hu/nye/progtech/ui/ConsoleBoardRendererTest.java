package hu.nye.progtech.ui;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Direction;
import hu.nye.progtech.model.Exit;
import hu.nye.progtech.model.HeroCar;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleType;
import hu.nye.progtech.persistence.BoardLoader;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsoleBoardRendererTest {

    @Test
    void shouldRenderBoardAndVehicleLegend() throws IOException {
        Board board = new BoardLoader().loadResource("boards/level1.txt");
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ConsoleBoardRenderer renderer = new ConsoleBoardRenderer(
                new PrintStream(output)
        );

        renderer.render(board);

        String renderedBoard = output.toString();
        assertTrue(renderedBoard.contains("CURRENT BOARD"));
        assertTrue(renderedBoard.contains("VEHICLES:"));
        assertTrue(renderedBoard.contains("A - A (Hero car A_CAR)"));
        assertTrue(renderedBoard.contains("C - C (Obstacle)"));
        assertTrue(renderedBoard.contains("(EXIT)"));
    }

    @Test
    void shouldRenderWinningBoardWhenVehicleExtendsBeyondBoard() throws IOException {
        Board initialBoard = new BoardLoader().loadResource("boards/level1.txt");
        List<Vehicle> vehicles = initialBoard.vehicles().stream()
                .map(vehicle -> vehicle.id().equals("A")
                        ? new Vehicle(
                                vehicle.id(),
                                vehicle.vehicleType(),
                                vehicle.heroCar(),
                                new Position(1, 5),
                                vehicle.orientation(),
                                vehicle.length()
                        )
                        : vehicle)
                .toList();
        Board winningBoard = new Board(
                initialBoard.rows(),
                initialBoard.columns(),
                vehicles,
                initialBoard.exits()
        );
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ConsoleBoardRenderer renderer = new ConsoleBoardRenderer(
                new PrintStream(output)
        );

        assertDoesNotThrow(() -> renderer.render(winningBoard));
        assertTrue(output.toString().contains("CURRENT BOARD"));
    }

    @Test
    void shouldRejectNullBoard() {
        ConsoleBoardRenderer renderer = new ConsoleBoardRenderer(
                new PrintStream(new ByteArrayOutputStream())
        );

        assertThrows(NullPointerException.class, () -> renderer.render(null));
    }

    @Test
    void shouldRejectNullOutputStream() {
        assertThrows(
                NullPointerException.class,
                () -> new ConsoleBoardRenderer(null)
        );
    }

    @Test
    void shouldRenderSymbolsForBothHeroCarsAndObstacles() {
        Board board = new Board(
                6,
                6,
                List.of(
                        new Vehicle(
                                "A",
                                VehicleType.HERO,
                                HeroCar.A_CAR,
                                new Position(1, 1),
                                Orientation.HORIZONTAL,
                                2
                        ),
                        new Vehicle(
                                "B",
                                VehicleType.HERO,
                                HeroCar.B_CAR,
                                new Position(3, 3),
                                Orientation.HORIZONTAL,
                                2
                        ),
                        new Vehicle(
                                "OBSTACLE",
                                VehicleType.OBSTACLE,
                                null,
                                new Position(0, 0),
                                Orientation.VERTICAL,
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
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ConsoleBoardRenderer renderer = new ConsoleBoardRenderer(
                new PrintStream(output)
        );

        renderer.render(board);

        String renderedBoard = output.toString();
        assertTrue(renderedBoard.contains("A - A (Hero car A_CAR)"));
        assertTrue(renderedBoard.contains("B - B (Hero car B_CAR)"));
        assertTrue(renderedBoard.contains("OBSTACLE - OBSTACLE (Obstacle)"));
    }
}
