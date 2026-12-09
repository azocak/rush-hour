package hu.nye.progtech.ui.command;

import hu.nye.progtech.ui.ConsoleView;
import hu.nye.progtech.ui.DispatchResult;

import java.util.List;
import java.util.Objects;

public class ShowHelpCommand implements GameCommand {

    private final ConsoleView consoleView;

    public ShowHelpCommand(ConsoleView consoleView) {
        this.consoleView = Objects.requireNonNull(
                consoleView,
                "ConsoleView cannot be null"
        );
    }

    @Override
    public DispatchResult execute(List<String> arguments) {
        if (!arguments.isEmpty()) {
            throw new IllegalArgumentException("Usage: HELP");
        }

        consoleView.displayHelp();
        return DispatchResult.CONTINUE;
    }
}
