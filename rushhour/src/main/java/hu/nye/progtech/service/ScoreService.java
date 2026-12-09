
package hu.nye.progtech.service;

import hu.nye.progtech.model.Player;
import hu.nye.progtech.model.PlayerScore;
import hu.nye.progtech.repository.ScoreRepository;

import java.util.List;
import java.util.Objects;

public class ScoreService {

    private final ScoreRepository scoreRepository;

    public ScoreService(ScoreRepository scoreRepository) {
        this.scoreRepository = Objects.requireNonNull(
                scoreRepository,
                "Score repository cannot be null"
        );
    }

    public void recordVictory(Player player) {
        Objects.requireNonNull(
                player,
                "Player cannot be null"
        );

        scoreRepository.recordWin(player.name());
    }

    public List<PlayerScore> getHighScores() {
        return scoreRepository.findAllOrderByWinsDesc();
    }
}
