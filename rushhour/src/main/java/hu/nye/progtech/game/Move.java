
package hu.nye.progtech.game;

import hu.nye.progtech.model.Direction;
import hu.nye.progtech.model.Position;

import java.util.Objects;

public record Move(
        String vehicleId,
        Direction direction,
        int distance
) {

    public Move {
        if (vehicleId == null || vehicleId.isBlank()) {
            throw new IllegalArgumentException(
                    "Vehicle ID cannot be null or blank"
            );
        }

        Objects.requireNonNull(
                direction,
                "Direction cannot be null"
        );

        if (distance <= 0) {
            throw new IllegalArgumentException(
                    "Move distance must be positive"
            );
        }
    }

    public Position destinationFrom(Position origin) {
        Objects.requireNonNull(
                origin,
                "Origin position cannot be null"
        );

        return switch (direction) {
            case UP -> new Position(
                    origin.row() - distance,
                    origin.column()
            );
            case DOWN -> new Position(
                    origin.row() + distance,
                    origin.column()
            );
            case LEFT -> new Position(
                    origin.row(),
                    origin.column() - distance
            );
            case RIGHT -> new Position(
                    origin.row(),
                    origin.column() + distance
            );
        };
    }
}
