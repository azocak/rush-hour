package hu.nye.progtech.persistence;

import hu.nye.progtech.model.Board;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardFileParserTest {

    private final BoardFileParser parser = new BoardFileParser();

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

    @Test
    void shouldParseValidBoardFromLines() {
        Board board = parser.parse(VALID_BOARD.lines().toList());

        assertEquals(6, board.rows());
        assertEquals(6, board.columns());
        assertEquals(4, board.vehicles().size());
        assertEquals(2, board.exits().size());
    }

    @Test
    void shouldIgnoreLeadingAndTrailingWhitespaceOnLines() {
        List<String> lines = VALID_BOARD.lines()
                .map(line -> "   " + line + "   ")
                .toList();

        Board board = parser.parse(lines);

        assertEquals(4, board.vehicles().size());
    }

    @Test
    void shouldPreserveOriginalLineNumbersWhenBlankLinesExist() {
        String boardContent = """
                RUSHHOUR 1
                SIZE 6 6
                VEHICLES 2

                A01 HERO A_CAR 1 1 DIAGONAL 2
                B01 HERO B_CAR 3 3 HORIZONTAL 2
                EXITS 2
                A_CAR 1 6 RIGHT
                B_CAR 3 -1 LEFT
                """;

        BoardFormatException exception = assertThrows(
                BoardFormatException.class,
                () -> parser.parse(boardContent.lines().toList())
        );

        assertTrue(exception.getMessage().contains("Line 5:"));
        assertTrue(exception.getMessage().contains("orientation"));
    }

    @Test
    void shouldReportBothLineNumbersForDuplicateVehicleIds() {
        String boardContent = VALID_BOARD.replace(
                "B01 HERO B_CAR",
                "A01 HERO B_CAR"
        );

        BoardFormatException exception = assertThrows(
                BoardFormatException.class,
                () -> parser.parse(boardContent.lines().toList())
        );

        assertTrue(exception.getMessage().contains("Lines 4 and 5"));
        assertTrue(exception.getMessage().contains("Duplicate vehicle ID"));
    }

    @Test
    void shouldMapDomainValidationErrorToVehicleFileLines() {
        String boardContent = """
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

        BoardFormatException exception = assertThrows(
                BoardFormatException.class,
                () -> parser.parse(boardContent.lines().toList())
        );

        assertTrue(exception.getMessage().contains("Lines 4 and 6"));
        assertTrue(exception.getMessage().contains("H01"));
        assertTrue(exception.getMessage().contains("A01"));
    }

    @Test
    void shouldRejectUnexpectedDataAfterExits() {
        String boardContent = VALID_BOARD + "UNEXPECTED DATA\n";

        BoardFormatException exception = assertThrows(
                BoardFormatException.class,
                () -> parser.parse(boardContent.lines().toList())
        );

        assertTrue(exception.getMessage().contains("Line 11:"));
        assertTrue(exception.getMessage().contains("Unexpected data"));
    }

    @Test
    void shouldRejectNullInputLines() {
        assertThrows(
                NullPointerException.class,
                () -> parser.parse(null)
        );
    }
}
