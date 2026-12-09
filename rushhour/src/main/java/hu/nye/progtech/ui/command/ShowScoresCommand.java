package hu.nye.progtech.ui.command;

import hu.nye.progtech.service.ScoreService;
import hu.nye.progtech.ui.ConsoleView;
import hu.nye.progtech.ui.DispatchResult;

import java.util.List;
import java.util.Objects;

public class ShowScoresCommand implements GameCommand {

    private final ScoreService scoreService;
    private final ConsoleView consoleView;

    public ShowScoresCommand(
            ScoreService scoreService,
            ConsoleView consoleView
    ) {
        this.scoreService = Objects.requireNonNull(
                scoreService,
                "Score service cannot be null"
        );
        this.consoleView = Objects.requireNonNull(
                consoleView,
                "Console view cannot be null"
        );
    }

    @Override
    public DispatchResult execute(List<String> arguments) {
        if (!arguments.isEmpty()) {
            throw new IllegalArgumentException("Usage: SCORES");
        }

        consoleView.displayHighScores(scoreService.getHighScores());
        return DispatchResult.CONTINUE;
    }
}
