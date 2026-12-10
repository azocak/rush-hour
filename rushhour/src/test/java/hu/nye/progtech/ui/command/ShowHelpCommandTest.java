package hu.nye.progtech.ui.command;

import hu.nye.progtech.ui.ConsoleView;
import hu.nye.progtech.ui.DispatchResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ShowHelpCommandTest {

    @Test
    void shouldDisplayHelpAndContinue() {
        ConsoleView consoleView = mock(ConsoleView.class);
        ShowHelpCommand command = new ShowHelpCommand(consoleView);

        DispatchResult result = command.execute(List.of());

        assertEquals(DispatchResult.CONTINUE, result);
        verify(consoleView).displayHelp();
    }

    @Test
    void shouldRejectUnexpectedArguments() {
        ShowHelpCommand command = new ShowHelpCommand(mock(ConsoleView.class));

        assertThrows(
                IllegalArgumentException.class,
                () -> command.execute(List.of("extra"))
        );
    }
}
