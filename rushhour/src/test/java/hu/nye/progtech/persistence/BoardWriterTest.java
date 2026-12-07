package hu.nye.progtech.persistence;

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
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
class BoardWriterTest {

    @TempDir
    Path tempDir;

    private BoardWriter boardWriter;
    private BoardLoader boardLoader;
    private Board testBoard;

    @BeforeEach
    void setUp() {
        boardWriter = new BoardWriter();
        boardLoader = new BoardLoader();

        testBoard = createTestBoard();
    }

    @Test
    void shouldCreateTextFile() throws IOException {
        // Arrange
        Path file = tempDir.resolve("test-board.txt");

        // Act
        boardWriter.write(testBoard, file);

        // Assert
        assertTrue(Files.exists(file));
        assertTrue(Files.isRegularFile(file));
    }

    @Test
    void shouldWriteCorrectFileFormat() throws IOException {
        // Arrange
        Path file = tempDir.resolve("test-board.txt");

        // Act
        boardWriter.write(testBoard, file);

        List<String> lines = Files.readAllLines(file);

        // Assert
        assertEquals(
                List.of(
                        "RUSHHOUR 1",
                        "SIZE 6 6",
                        "VEHICLES 4",
                        "A01 HERO A_CAR 1 1 HORIZONTAL 2",
                        "B01 HERO B_CAR 3 5 VERTICAL 2",
                        "C01 OBSTACLE - 0 0 VERTICAL 2",
                        "D01 OBSTACLE - 0 2 HORIZONTAL 3",
                        "EXITS 2",
                        "A_CAR 1 6 RIGHT",
                        "B_CAR 6 5 DOWN"
                ),
                lines
        );
    }

    @Test
    void shouldLoadSavedBoardSuccessfully() throws IOException {
        // Arrange
        Path file = tempDir.resolve("test-board.txt");

        // Act
        boardWriter.write(testBoard, file);
        Board loadedBoard = boardLoader.load(file);

        // Assert
        assertNotNull(loadedBoard);
    }

    @Test
    void shouldPreserveBoardDataAfterSaveAndLoad()
            throws IOException {
        // Arrange
        Path file = tempDir.resolve("test-board.txt");

        // Act
        boardWriter.write(testBoard, file);
        Board loadedBoard = boardLoader.load(file);

        // Assert
        assertEquals(testBoard.rows(), loadedBoard.rows());
        assertEquals(testBoard.columns(), loadedBoard.columns());
        assertEquals(testBoard.vehicles(), loadedBoard.vehicles());
        assertEquals(testBoard.exits(), loadedBoard.exits());
    }

    private Board createTestBoard() {
        List<Vehicle> vehicles = List.of(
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
                        new Position(3, 5),
                        Orientation.VERTICAL,
                        2
                ),
                new Vehicle(
                        "C01",
                        VehicleType.OBSTACLE,
                        null,
                        new Position(0, 0),
                        Orientation.VERTICAL,
                        2
                ),
                new Vehicle(
                        "D01",
                        VehicleType.OBSTACLE,
                        null,
                        new Position(0, 2),
                        Orientation.HORIZONTAL,
                        3
                )
        );

        List<Exit> exits = List.of(
                new Exit(
                        new Position(1, 6),
                        Direction.RIGHT,
                        HeroCar.A_CAR
                ),
                new Exit(
                        new Position(6, 5),
                        Direction.DOWN,
                        HeroCar.B_CAR
                )
        );

        return new Board(6, 6, vehicles, exits);
    }
}
