package hu.nye.progtech.ui;

import hu.nye.progtech.ui.command.GameCommand;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class CommandDispatcher {

    private final Map<String, GameCommand> commands;
    private final ConsoleView consoleView;

    public CommandDispatcher(
            Map<String, GameCommand> commands,
            ConsoleView consoleView
    ) {
        this.commands = createCommandRegistry(commands);
        this.consoleView = Objects.requireNonNull(
                consoleView,
                "ConsoleView cannot be null"
        );
    }

    public DispatchResult dispatch(String input) throws IOException {
        if (input == null || input.isBlank()) {
            consoleView.displayError("Empty command.");
            return DispatchResult.CONTINUE;
        }

        String[] parts = input.trim().split("\\s+");
        String commandName = parts[0].toUpperCase(Locale.ROOT);
        GameCommand command = commands.get(commandName);

        if (command == null) {
            consoleView.displayError("Unknown command: " + commandName);
            return DispatchResult.CONTINUE;
        }

        List<String> arguments = List.copyOf(
                Arrays.asList(parts).subList(1, parts.length)
        );

        try {
            return Objects.requireNonNull(
                    command.execute(arguments),
                    "Command result cannot be null"
            );
        } catch (IllegalArgumentException exception) {
            consoleView.displayError(exception.getMessage());
            return DispatchResult.CONTINUE;
        }
    }

    private Map<String, GameCommand> createCommandRegistry(
            Map<String, GameCommand> registeredCommands
    ) {
        Objects.requireNonNull(
                registeredCommands,
                "Command registry cannot be null"
        );

        Map<String, GameCommand> normalizedCommands = new HashMap<>();

        registeredCommands.forEach((name, command) -> {
            String normalizedName = Objects.requireNonNull(
                    name,
                    "Command name cannot be null"
            ).trim().toUpperCase(Locale.ROOT);

            if (normalizedName.isEmpty()) {
                throw new IllegalArgumentException(
                        "Command name cannot be blank"
                );
            }

            GameCommand previousCommand = normalizedCommands.put(
                    normalizedName,
                    Objects.requireNonNull(
                            command,
                            "Command cannot be null"
                    )
            );

            if (previousCommand != null) {
                throw new IllegalArgumentException(
                        "Duplicate command name: " + normalizedName
                );
            }
        });

        return Map.copyOf(normalizedCommands);
    }
}
