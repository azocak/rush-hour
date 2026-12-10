package hu.nye.progtech.ui.command;

import hu.nye.progtech.ui.ConsoleView;
import hu.nye.progtech.ui.DispatchResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class QuitGameCommandTest {

    private ConsoleView consoleView;
    private QuitGameCommand command;

    @BeforeEach
    void setUp() {
        consoleView = mock(ConsoleView.class);
        command = new QuitGameCommand(consoleView);
    }

    @Test
    void shouldDisplayGoodbyeAndReturnExit() {
        DispatchResult result = command.execute(List.of());

        assertEquals(DispatchResult.EXIT, result);
        verify(consoleView).displayGoodbye();
    }

    @Test
    void shouldRejectUnexpectedArguments() {
        assertThrows(
                IllegalArgumentException.class,
                () -> command.execute(List.of("extra"))
        );
    }

    @Test
    void shouldRejectNullConsoleView() {
        assertThrows(
                NullPointerException.class,
                () -> new QuitGameCommand(null)
        );
    }
}
