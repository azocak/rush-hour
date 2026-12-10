package hu.nye.progtech.ui;

import hu.nye.progtech.ui.command.GameCommand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CommandDispatcherTest {

    private GameCommand testCommand;
    private ConsoleView consoleView;
    private CommandDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        testCommand = mock(GameCommand.class);
        consoleView = mock(ConsoleView.class);
        dispatcher = new CommandDispatcher(
                Map.of("TEST", testCommand),
                consoleView
        );
    }

    @Test
    void shouldDispatchRegisteredCommandWithArguments() throws IOException {
        when(testCommand.execute(List.of("first", "second")))
                .thenReturn(DispatchResult.CONTINUE);

        DispatchResult result = dispatcher.dispatch("TEST first second");

        assertEquals(DispatchResult.CONTINUE, result);
        verify(testCommand).execute(List.of("first", "second"));
        verifyNoInteractions(consoleView);
    }

    @Test
    void shouldNormalizeCommandNameAndWhitespace() throws IOException {
        when(testCommand.execute(List.of("A01", "RIGHT", "2")))
                .thenReturn(DispatchResult.CONTINUE);

        DispatchResult result = dispatcher.dispatch("  test   A01   RIGHT  2  ");

        assertEquals(DispatchResult.CONTINUE, result);
        verify(testCommand).execute(List.of("A01", "RIGHT", "2"));
    }

    @Test
    void shouldReturnExitResultFromCommand() throws IOException {
        when(testCommand.execute(List.of())).thenReturn(DispatchResult.EXIT);

        DispatchResult result = dispatcher.dispatch("TEST");

        assertEquals(DispatchResult.EXIT, result);
    }

    @Test
    void shouldDisplayErrorForUnknownCommand() throws IOException {
        DispatchResult result = dispatcher.dispatch("UNKNOWN");

        assertEquals(DispatchResult.CONTINUE, result);
        verify(consoleView).displayError("Unknown command: UNKNOWN");
        verifyNoInteractions(testCommand);
    }

    @Test
    void shouldDisplayErrorForEmptyInput() throws IOException {
        DispatchResult result = dispatcher.dispatch("   ");

        assertEquals(DispatchResult.CONTINUE, result);
        verify(consoleView).displayError("Empty command.");
        verifyNoInteractions(testCommand);
    }

    @Test
    void shouldDisplayErrorForNullInput() throws IOException {
        DispatchResult result = dispatcher.dispatch(null);

        assertEquals(DispatchResult.CONTINUE, result);
        verify(consoleView).displayError("Empty command.");
        verifyNoInteractions(testCommand);
    }

    @Test
    void shouldConvertCommandArgumentErrorsToUserMessages() throws IOException {
        when(testCommand.execute(List.of("invalid")))
                .thenThrow(new IllegalArgumentException("Invalid argument"));

        DispatchResult result = dispatcher.dispatch("TEST invalid");

        assertEquals(DispatchResult.CONTINUE, result);
        verify(consoleView).displayError("Invalid argument");
    }

    @Test
    void shouldPropagateIoExceptionsFromCommands() throws IOException {
        doThrow(new IOException("disk failure"))
                .when(testCommand)
                .execute(List.of());

        assertThrows(
                IOException.class,
                () -> dispatcher.dispatch("TEST")
        );
    }

    @Test
    void shouldRejectNullCommandRegistry() {
        org.junit.jupiter.api.Assertions.assertThrows(
                NullPointerException.class,
                () -> new CommandDispatcher(null, consoleView)
        );
    }

    @Test
    void shouldRejectNullConsoleView() {
        org.junit.jupiter.api.Assertions.assertThrows(
                NullPointerException.class,
                () -> new CommandDispatcher(Map.of(), null)
        );
    }

    @Test
    void shouldRejectDuplicateNamesIgnoringCase() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CommandDispatcher(
                        Map.of("TEST", testCommand, "test", mock(GameCommand.class)),
                        consoleView
                )
        );
    }

    @Test
    void shouldNotDispatchWhenInputIsUnknown() throws IOException {
        dispatcher.dispatch("NO_SUCH_COMMAND");

        verify(testCommand, never()).execute(List.of());
    }
}
