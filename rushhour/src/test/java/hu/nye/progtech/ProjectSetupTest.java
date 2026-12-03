
package hu.nye.progtech;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Verifies that the project test environment is configured correctly.
 */
class ProjectSetupTest {

    @Test
    void shouldRunJUnitTestSuccessfully() {
        assertEquals(2, 1 + 1);
    }
}
