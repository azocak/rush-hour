package hu.nye.progtech.model;

import java.util.Objects;

public record Exit(
        Position position,
        Direction direction,
        HeroCar targetCar
) {

    public Exit {
        Objects.requireNonNull(position, "Position cannot be null");
        Objects.requireNonNull(direction, "Direction cannot be null");
        Objects.requireNonNull(targetCar, "Target car cannot be null");
    }
}
