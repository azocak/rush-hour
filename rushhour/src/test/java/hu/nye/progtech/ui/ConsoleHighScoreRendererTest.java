package hu.nye.progtech.ui;

import hu.nye.progtech.model.PlayerScore;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsoleHighScoreRendererTest {

    @Test
    void shouldDisplayMessageWhenNoScoresAreAvailable() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ConsoleHighScoreRenderer renderer = new ConsoleHighScoreRenderer(
                new PrintStream(output)
        );

        renderer.render(List.of());

        assertTrue(output.toString().contains("HIGH SCORES"));
        assertTrue(output.toString().contains("No scores available yet."));
    }

    @Test
    void shouldRenderRankedHighScoreTable() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ConsoleHighScoreRenderer renderer = new ConsoleHighScoreRenderer(
                new PrintStream(output)
        );
        List<PlayerScore> scores = List.of(
                new PlayerScore("Alex", 12),
                new PlayerScore("Christopher", 3)
        );

        renderer.render(scores);

        String renderedScores = output.toString();
        assertTrue(renderedScores.contains("RANK"));
        assertTrue(renderedScores.contains("PLAYER"));
        assertTrue(renderedScores.contains("WINS"));
        assertTrue(renderedScores.contains("Alex"));
        assertTrue(renderedScores.contains("Christopher"));
        assertTrue(renderedScores.contains("12"));
        assertTrue(renderedScores.contains("3"));
        assertTrue(renderedScores.contains("| 1 "));
        assertTrue(renderedScores.contains("| 2 "));
    }

    @Test
    void shouldRejectNullScores() {
        ConsoleHighScoreRenderer renderer = new ConsoleHighScoreRenderer(
                new PrintStream(new ByteArrayOutputStream())
        );

        assertThrows(NullPointerException.class, () -> renderer.render(null));
    }

    @Test
    void shouldRejectNullOutputStream() {
        assertThrows(
                NullPointerException.class,
                () -> new ConsoleHighScoreRenderer(null)
        );
    }
}
