package hu.nye.progtech.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrientationTest {

    @Test
    void shouldReturnHorizontalDirectionsForHorizontalOrientation() {
        assertEquals(
                List.of(Direction.LEFT, Direction.RIGHT),
                Orientation.HORIZONTAL.allowedDirections()
        );
    }

    @Test
    void shouldReturnVerticalDirectionsForVerticalOrientation() {
        assertEquals(
                List.of(Direction.UP, Direction.DOWN),
                Orientation.VERTICAL.allowedDirections()
        );
    }

    @Test
    void shouldRecognizeAllowedHorizontalDirection() {
        assertTrue(Orientation.HORIZONTAL.allows(Direction.RIGHT));
        assertFalse(Orientation.HORIZONTAL.allows(Direction.UP));
    }

    @Test
    void shouldRecognizeAllowedVerticalDirection() {
        assertTrue(Orientation.VERTICAL.allows(Direction.DOWN));
        assertFalse(Orientation.VERTICAL.allows(Direction.LEFT));
    }

    @Test
    void shouldExposeImmutableAllowedDirections() {
        assertThrows(
                UnsupportedOperationException.class,
                () -> Orientation.HORIZONTAL.allowedDirections().add(Direction.UP)
        );
    }
}
