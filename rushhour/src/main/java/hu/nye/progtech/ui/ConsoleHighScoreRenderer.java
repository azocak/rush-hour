package hu.nye.progtech.ui;

import hu.nye.progtech.model.PlayerScore;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class ConsoleHighScoreRenderer {

    private static final String TITLE = "                     HIGH SCORES";

    private final PrintStream output;

    public ConsoleHighScoreRenderer(PrintStream output) {
        this.output = Objects.requireNonNull(
                output,
                "Output stream cannot be null"
        );
    }

    public void render(List<PlayerScore> scores) {
        Objects.requireNonNull(scores, "Scores cannot be null");

        output.println();
        output.println(TITLE);
        output.println();

        if (scores.isEmpty()) {
            output.println("             No scores available yet.");
            output.println();
            return;
        }

        int rankWidth = calculateRankWidth(scores.size());
        int playerWidth = calculatePlayerWidth(scores);
        int winsWidth = calculateWinsWidth(scores);

        String border = createBorder(rankWidth, playerWidth, winsWidth);
        String rowFormat = createRowFormat(
                rankWidth,
                playerWidth,
                winsWidth
        );

        output.println(border);
        printRow(rowFormat, "RANK", "PLAYER", "WINS");
        output.println(border);

        for (int index = 0; index < scores.size(); index++) {
            PlayerScore score = scores.get(index);
            printRow(
                    rowFormat,
                    String.valueOf(index + 1),
                    score.playerName(),
                    String.valueOf(score.wins())
            );
        }

        output.println(border);
        output.println();
    }

    private int calculateRankWidth(int scoreCount) {
        return Math.max(
                "RANK".length(),
                String.valueOf(scoreCount).length()
        );
    }

    private int calculatePlayerWidth(List<PlayerScore> scores) {
        return Math.max(
                "PLAYER".length(),
                scores.stream()
                        .mapToInt(score -> score.playerName().length())
                        .max()
                        .orElse(0)
        );
    }

    private int calculateWinsWidth(List<PlayerScore> scores) {
        return Math.max(
                "WINS".length(),
                scores.stream()
                        .mapToInt(score -> String.valueOf(score.wins()).length())
                        .max()
                        .orElse(0)
        );
    }

    private String createBorder(
            int rankWidth,
            int playerWidth,
            int winsWidth
    ) {
        return "+"
                + "-".repeat(rankWidth + 2)
                + "+"
                + "-".repeat(playerWidth + 2)
                + "+"
                + "-".repeat(winsWidth + 2)
                + "+";
    }

    private String createRowFormat(
            int rankWidth,
            int playerWidth,
            int winsWidth
    ) {
        return "| %-" + rankWidth + "s "
                + "| %-" + playerWidth + "s "
                + "| %" + winsWidth + "s |%n";
    }

    private void printRow(String rowFormat, String rank, String player, String wins) {
        output.printf(Locale.ROOT, rowFormat, rank, player, wins);
    }
}
