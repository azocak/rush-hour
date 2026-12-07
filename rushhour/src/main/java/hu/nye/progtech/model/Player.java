package hu.nye.progtech.model;

import java.util.Objects;

public record Player(String name, HeroCar heroCar) {

    public Player {
        Objects.requireNonNull(name, "Player name cannot be null");
        Objects.requireNonNull(heroCar, "Hero car cannot be null");

        name = name.trim();

        if (name.isEmpty()) {
            throw new IllegalArgumentException(
                    "Player name cannot be empty"
            );
        }
    }
}
