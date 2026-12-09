
package hu.nye.progtech.service;

import hu.nye.progtech.game.Winner;
import hu.nye.progtech.model.Player;

import java.util.Objects;
import java.util.Optional;

public class GameResultService {

    private final ScoreService scoreService;

    private boolean resultProcessed;

    public GameResultService(ScoreService scoreService) {
        this.scoreService = Objects.requireNonNull(
                scoreService,
                "ScoreService cannot be null"
        );
    }

    public void processResult(
            Player player,
            Optional<Winner> winner
    ) {
        Objects.requireNonNull(player, "Player cannot be null");
        Objects.requireNonNull(winner, "Winner cannot be null");

        if (resultProcessed) {
            throw new IllegalStateException(
                    "The game result has already been processed."
            );
        }

        if (winner.orElse(null) == Winner.HUMAN) {
            scoreService.recordVictory(player);
        }

        resultProcessed = true;
    }
}
