package hu.nye.progtech.model;

import java.util.Objects;

public record PlayerScore(String playerName, int wins) {

    public PlayerScore {
        Objects.requireNonNull(
                playerName,
                "Player name cannot be null"
        );

        playerName = playerName.trim();

        if (playerName.isEmpty()) {
            throw new IllegalArgumentException(
                    "Player name cannot be empty"
            );
        }

        if (wins < 0) {
            throw new IllegalArgumentException(
                    "Wins cannot be negative"
            );
        }
    }
}
