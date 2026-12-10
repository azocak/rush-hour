
package hu.nye.progtech.persistence;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.HeroCar;
import hu.nye.progtech.model.Vehicle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class BoardLoaderTest {

    @TempDir
    Path tempDir;

    private final BoardLoader loader = new BoardLoader();

    private static final String VALID_BOARD = """
            RUSHHOUR 1
            SIZE 6 6
            VEHICLES 4
            A01 HERO A_CAR 1 1 HORIZONTAL 2
            B01 HERO B_CAR 3 5 VERTICAL 2
            C01 OBSTACLE - 0 0 VERTICAL 2
            D01 OBSTACLE - 0 2 HORIZONTAL 3
            EXITS 2
            A_CAR 1 6 RIGHT
            B_CAR 6 5 DOWN
            """;

    private Path createBoardFile(String content)
            throws IOException {

        Path file = tempDir.resolve("test-board.txt");

        Files.writeString(file, content);

        return file;
    }

    @Test
    void shouldLoadValidBoard() throws IOException {
        Path file = createBoardFile(VALID_BOARD);

        Board board = loader.load(file);

        assertEquals(6, board.rows());
        assertEquals(6, board.columns());

        assertEquals(4, board.vehicles().size());
        assertEquals(2, board.exits().size());

        assertTrue(board.findVehicleById("A01").isPresent());
        assertTrue(board.findVehicleById("B01").isPresent());
        assertTrue(board.findVehicleById("C01").isPresent());
        assertTrue(board.findVehicleById("D01").isPresent());

        Vehicle aCar = board.findVehicleById("A01").orElseThrow();

        assertEquals(HeroCar.A_CAR, aCar.heroCar());
        assertEquals(1, aCar.position().row());
        assertEquals(1, aCar.position().column());
    }

    @Test
    void shouldRejectInvalidHeader() throws IOException {
        String content = VALID_BOARD.replace(
                "RUSHHOUR 1",
                "INVALID 1"
        );

        Path file = createBoardFile(content);

        assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );
    }

    @Test
    void shouldRejectInvalidVehicleData() throws IOException {
        String content = VALID_BOARD.replace(
                "A01 HERO A_CAR 1 1 HORIZONTAL 2",
                "A01 HERO A_CAR 1 1 HORIZONTAL"
        );

        Path file = createBoardFile(content);

        assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );
    }

    @Test
    void shouldRejectInvalidExit() throws IOException {
        String content = VALID_BOARD.replace(
                "A_CAR 1 6 RIGHT",
                "A_CAR 1 5 RIGHT"
        );

        Path file = createBoardFile(content);

        assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );
    }

    @Test
    void shouldRejectMissingData() throws IOException {
        String content = """
                RUSHHOUR 1
                SIZE 6 6
                VEHICLES 4
                A01 HERO A_CAR 1 1 HORIZONTAL 2
                """;

        Path file = createBoardFile(content);

        assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );
    }

    @Test
    void shouldRejectUnexpectedDataAfterExits()
            throws IOException {

        String content = VALID_BOARD + "UNEXPECTED DATA\n";

        Path file = createBoardFile(content);

        assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );
    }

    @Test
    void shouldRejectNonExistingFile() {
        Path file = tempDir.resolve("missing-board.txt");

        assertThrows(
                IOException.class,
                () -> loader.load(file)
        );
    }

    @Test
    void shouldRejectMissingClasspathResource() {
        IOException exception = assertThrows(
                IOException.class,
                () -> loader.loadResource("boards/missing-board.txt")
        );

        assertTrue(
                exception.getMessage().contains("Classpath resource not found")
        );
    }

    @Test
    void shouldRejectUnsupportedVersion() throws IOException {
        String content = VALID_BOARD.replace(
                "RUSHHOUR 1",
                "RUSHHOUR 2"
        );

        Path file = createBoardFile(content);

        assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );
    }

    @Test
    void shouldRejectNegativeVehicleCount() throws IOException {
        String content = VALID_BOARD.replace(
                "VEHICLES 4",
                "VEHICLES -1"
        );

        Path file = createBoardFile(content);

        assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );
    }

    @Test
    void shouldRejectInvalidOrientation() throws IOException {
        String content = VALID_BOARD.replace(
                "HORIZONTAL",
                "DIAGONAL"
        );

        Path file = createBoardFile(content);

        assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );
    }

    @Test
    void shouldRejectNonNumericVehicleCount() throws IOException {
        String content = VALID_BOARD.replace(
                "VEHICLES 4",
                "VEHICLES abc"
        );

        Path file = createBoardFile(content);

        BoardFormatException exception = assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );

        assertTrue(exception.getMessage().contains(
                "Vehicle count must be a valid integer."
        ));
    }

    @Test
    void shouldRejectNegativeExitCount() throws IOException {
        String content = VALID_BOARD.replace(
                "EXITS 2",
                "EXITS -1"
        );

        Path file = createBoardFile(content);

        BoardFormatException exception = assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );

        assertTrue(exception.getMessage().contains(
                "Exit count cannot be negative."
        ));
    }

    @Test
    void shouldRejectNonNumericRowCount() throws IOException {
        String content = VALID_BOARD.replace(
                "SIZE 6 6",
                "SIZE abc 6"
        );

        Path file = createBoardFile(content);

        BoardFormatException exception = assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );

        assertTrue(exception.getMessage().contains(
                "Rows must be a valid integer."
        ));
    }

    @Test
    void shouldRejectNonNumericVehicleLength() throws IOException {
        String content = VALID_BOARD.replace(
                "A01 HERO A_CAR 1 1 HORIZONTAL 2",
                "A01 HERO A_CAR 1 1 HORIZONTAL abc"
        );

        Path file = createBoardFile(content);

        BoardFormatException exception = assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );

        assertTrue(exception.getMessage().contains(
                "Vehicle length must be a valid integer."
        ));
    }

    @Test
    void shouldRejectVehicleCountExceedingBoardCapacity() throws IOException {
        Path file = createBoardFile("""
            RUSHHOUR 1
            SIZE 2 2
            VEHICLES 5
            """);

        assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );
    }

    @Test
    void shouldRejectInvalidVehicleType() throws IOException {
        String content = VALID_BOARD.replace(
                "A01 HERO A_CAR",
                "A01 TRUCK A_CAR"
        );

        Path file = createBoardFile(content);

        assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );
    }

    @Test
    void shouldRejectInvalidHeroCar() throws IOException {
        String content = VALID_BOARD.replace(
                "A01 HERO A_CAR",
                "A01 HERO INVALID_CAR"
        );

        Path file = createBoardFile(content);

        assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );
    }

    @Test
    void shouldRejectInvalidExitDirection() throws IOException {
        String content = VALID_BOARD.replace(
                "A_CAR 1 6 RIGHT",
                "A_CAR 1 6 NORTH"
        );

        Path file = createBoardFile(content);

        assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );
    }

    @Test
    void shouldRejectHeroWithoutHeroCar() throws IOException {
        String content = VALID_BOARD.replace(
                "A01 HERO A_CAR",
                "A01 HERO -"
        );

        Path file = createBoardFile(content);

        assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );
    }

    @Test
    void shouldRejectObstacleWithHeroCar() throws IOException {
        String content = VALID_BOARD.replace(
                "C01 OBSTACLE -",
                "C01 OBSTACLE A_CAR"
        );

        Path file = createBoardFile(content);

        assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );
    }

    @Test
    void shouldRejectDuplicateVehicleIds() throws IOException {
        String content = VALID_BOARD.replace(
                "B01 HERO B_CAR",
                "A01 HERO B_CAR"
        );

        Path file = createBoardFile(content);

        assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );
    }

    @Test
    void shouldRejectDuplicateHeroCars() throws IOException {
        String content = VALID_BOARD.replace(
                "B01 HERO B_CAR",
                "B01 HERO A_CAR"
        );

        Path file = createBoardFile(content);

        assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );
    }

    @Test
    void shouldRejectMissingHeroCar() throws IOException {
        String content = VALID_BOARD.replace(
                "B01 HERO B_CAR",
                "B01 OBSTACLE -"
        );

        Path file = createBoardFile(content);

        assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );
    }

    @Test
    void shouldRejectDuplicateExitTargets() throws IOException {
        String content = VALID_BOARD.replace(
                "B_CAR 6 5 DOWN",
                "A_CAR 6 5 DOWN"
        );

        Path file = createBoardFile(content);

        assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );
    }

    @Test
    void shouldRejectExitOnWrongBoardEdge() throws IOException {
        String content = VALID_BOARD.replace(
                "B_CAR 6 5 DOWN",
                "B_CAR 5 5 DOWN"
        );

        Path file = createBoardFile(content);

        assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );
    }

    @Test
    void shouldIncludeOriginalLineNumberInTokenError()
            throws IOException {

        String content = """
            RUSHHOUR 1

            SIZE 6 6
            VEHICLES 4
            A01 HERO A_CAR 1 1 HORIZONTAL
            """;

        Path file = createBoardFile(content);

        BoardFormatException exception = assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );

        assertTrue(
                exception.getMessage().contains("Line 5:")
        );
    }

    @Test
    void shouldIncludeLineNumberInInvalidVehicleTypeError()
            throws IOException {

        String content = VALID_BOARD.replace(
                "A01 HERO A_CAR",
                "A01 TRUCK A_CAR"
        );

        Path file = createBoardFile(content);

        BoardFormatException exception = assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );

        assertTrue(exception.getMessage().contains("Line 4:"));
        assertTrue(exception.getMessage().contains("vehicle type"));
        assertTrue(exception.getMessage().contains("TRUCK"));
    }

    @Test
    void shouldIncludeLineNumberInInvalidOrientationError()
            throws IOException {

        String content = VALID_BOARD.replace(
                "HORIZONTAL 2",
                "DIAGONAL 2"
        );

        Path file = createBoardFile(content);

        BoardFormatException exception = assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );

        assertTrue(exception.getMessage().contains("Line 4:"));
        assertTrue(exception.getMessage().contains("orientation"));
    }

    @Test
    void shouldIncludeLineNumberInInvalidVehicleLengthError()
            throws IOException {

        String content = VALID_BOARD.replace(
                "HORIZONTAL 2",
                "HORIZONTAL abc"
        );

        Path file = createBoardFile(content);

        BoardFormatException exception = assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );

        assertTrue(exception.getMessage().contains("Line 4:"));
        assertTrue(exception.getMessage().contains("Vehicle length"));
    }

    @Test
    void shouldIncludeLineNumberInInvalidExitDirectionError()
            throws IOException {

        String content = VALID_BOARD.replace(
                "A_CAR 1 6 RIGHT",
                "A_CAR 1 6 NORTH"
        );

        Path file = createBoardFile(content);

        BoardFormatException exception = assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );

        assertTrue(exception.getMessage().contains("Line 9:"));
        assertTrue(exception.getMessage().contains("exit direction"));
        assertTrue(exception.getMessage().contains("NORTH"));
    }

    @Test
    void shouldIncludeLineNumberInInvalidHeaderError()
            throws IOException {

        String content = VALID_BOARD.replace(
                "RUSHHOUR 1",
                "INVALID 1"
        );

        Path file = createBoardFile(content);

        BoardFormatException exception = assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );

        assertTrue(exception.getMessage().contains("Line 1:"));
    }

    @Test
    void shouldIncludeLineNumberInInvalidSizeDeclarationError()
            throws IOException {

        String content = VALID_BOARD.replace(
                "SIZE 6 6",
                "BOARD 6 6"
        );

        Path file = createBoardFile(content);

        BoardFormatException exception = assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );

        assertTrue(exception.getMessage().contains("Line 2:"));
    }

    @Test
    void shouldIncludeLineNumberInInvalidVehiclesDeclarationError()
            throws IOException {

        String content = VALID_BOARD.replace(
                "VEHICLES 4",
                "CARS 4"
        );

        Path file = createBoardFile(content);

        BoardFormatException exception = assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );

        assertTrue(exception.getMessage().contains("Line 3:"));
    }

    @Test
    void shouldIncludeLineNumberInInvalidExitsDeclarationError()
            throws IOException {

        String content = VALID_BOARD.replace(
                "EXITS 2",
                "DOORS 2"
        );

        Path file = createBoardFile(content);

        BoardFormatException exception = assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );

        assertTrue(exception.getMessage().contains("Line 8:"));
    }

    @Test
    void shouldIncludeLineNumberInUnexpectedDataError()
            throws IOException {

        String content = VALID_BOARD + "EXTRA DATA\n";

        Path file = createBoardFile(content);

        BoardFormatException exception = assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );

        assertTrue(exception.getMessage().contains("Line 11:"));
    }

    @Test
    void shouldIncludeBothVehicleLineNumbersWhenVehiclesCollide()
            throws IOException {

        String boardData = """
            RUSHHOUR 1
            SIZE 6 6
            VEHICLES 4
            H01 HERO A_CAR 1 1 HORIZONTAL 2
            C01 HERO B_CAR 3 3 HORIZONTAL 2
            A01 OBSTACLE - 1 2 VERTICAL 2
            D01 OBSTACLE - 0 0 VERTICAL 2
            EXITS 2
            A_CAR 1 6 RIGHT
            B_CAR 3 -1 LEFT
            """;

        Path path = createBoardFile(boardData);

        BoardFormatException exception = assertThrows(
                BoardFormatException.class,
                () -> loader.load(path)
        );

        assertTrue(exception.getMessage().contains("Lines 4 and 6"));
        assertTrue(exception.getMessage().contains("H01"));
        assertTrue(exception.getMessage().contains("A01"));
    }

    @Test
    void shouldPreserveOriginalLineNumbersWhenBlankLinesExist()
            throws IOException {

        String boardData = """
            RUSHHOUR 1
            SIZE 6 6
            VEHICLES 4

            H01 HERO A_CAR 1 1 HORIZONTAL 2
            C01 HERO B_CAR 3 3 HORIZONTAL 2
            A01 OBSTACLE - 1 2 VERTICAL 2
            D01 OBSTACLE - 0 0 VERTICAL 2
            EXITS 2
            A_CAR 1 6 RIGHT
            B_CAR 3 -1 LEFT
            """;

        Path path = createBoardFile(boardData);

        BoardFormatException exception = assertThrows(
                BoardFormatException.class,
                () -> loader.load(path)
        );

        assertTrue(exception.getMessage().contains("Lines 5 and 7"));
    }

    @Test
    void shouldIncludeBothLineNumbersWhenVehicleIdIsDuplicated()
            throws IOException {

        String content = VALID_BOARD.replace(
                "B01 HERO B_CAR",
                "A01 HERO B_CAR"
        );

        Path file = createBoardFile(content);

        BoardFormatException exception = assertThrows(
                BoardFormatException.class,
                () -> loader.load(file)
        );

        assertTrue(exception.getMessage().contains("Lines 4 and 5"));
        assertTrue(exception.getMessage().contains("Duplicate vehicle ID"));
        assertTrue(exception.getMessage().contains("A01"));
    }
}

