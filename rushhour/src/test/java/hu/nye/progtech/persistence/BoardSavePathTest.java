package hu.nye.progtech.persistence;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BoardSavePathTest {

    @Test
    void shouldResolveValidFileName() {
        Path result = BoardSavePath.resolve("level1");

        assertEquals(
                Path.of("saves", "level1.txt"),
                result
        );
    }

    @Test
    void shouldAllowLettersNumbersUnderscoreAndHyphen() {
        Path result = BoardSavePath.resolve("level_1-test");

        assertEquals(
                Path.of("saves", "level_1-test.txt"),
                result
        );
    }

    @Test
    void shouldTrimFileName() {
        Path result = BoardSavePath.resolve("  level1  ");

        assertEquals(
                Path.of("saves", "level1.txt"),
                result
        );
    }

    @Test
    void shouldRejectNullFileName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> BoardSavePath.resolve(null)
        );
    }

    @Test
    void shouldRejectEmptyFileName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> BoardSavePath.resolve("")
        );
    }

    @Test
    void shouldRejectBlankFileName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> BoardSavePath.resolve("   ")
        );
    }

    @Test
    void shouldRejectPathTraversal() {
        assertThrows(
                IllegalArgumentException.class,
                () -> BoardSavePath.resolve("../level1")
        );
    }

    @Test
    void shouldRejectDirectorySeparator() {
        assertThrows(
                IllegalArgumentException.class,
                () -> BoardSavePath.resolve("folder/level1")
        );
    }

    @Test
    void shouldRejectFileExtensionInName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> BoardSavePath.resolve("level1.txt")
        );
    }

    @Test
    void shouldRejectSpecialCharacters() {
        assertThrows(
                IllegalArgumentException.class,
                () -> BoardSavePath.resolve("level 1!")
        );
    }

    @Test
    void shouldRejectFileNameLongerThanFortyCharacters() {
        String fileName = "a".repeat(41);

        assertThrows(
                IllegalArgumentException.class,
                () -> BoardSavePath.resolve(fileName)
        );
    }
}