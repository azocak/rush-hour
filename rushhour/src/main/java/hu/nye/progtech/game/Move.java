package hu.nye.progtech.game;

import hu.nye.progtech.model.Direction;

import java.util.Objects;

public record Move(
        String vehicleId,
        Direction direction,
        int distance
) {

    public Move {
        if (vehicleId == null || vehicleId.isBlank()) {
            throw new IllegalArgumentException(
                    "Vehicle ID must not be blank."
            );
        }

        Objects.requireNonNull(
                direction,
                "Move direction must not be null."
        );

        if (distance <= 0) {
            throw new IllegalArgumentException(
                    "Move distance must be positive."
            );
        }
    }
}
