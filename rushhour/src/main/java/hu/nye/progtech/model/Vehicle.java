
package hu.nye.progtech.model;

import java.util.Objects;

public record Vehicle(
        String id,
        VehicleType vehicleType,
        HeroCar heroCar,
        Position position,
        Orientation orientation,
        int length
) {

    public Vehicle {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                    "Vehicle id cannot be null or blank"
            );
        }

        Objects.requireNonNull(
                vehicleType,
                "Vehicle type cannot be null"
        );

        Objects.requireNonNull(
                position,
                "Position cannot be null"
        );

        Objects.requireNonNull(
                orientation,
                "Orientation cannot be null"
        );

        if (length != 2 && length != 3) {
            throw new IllegalArgumentException(
                    "Vehicle length must be 2 or 3"
            );
        }

        if (vehicleType == VehicleType.HERO && heroCar == null) {
            throw new IllegalArgumentException(
                    "Hero vehicle must have a HeroCar identity"
            );
        }

        if (vehicleType == VehicleType.OBSTACLE && heroCar != null) {
            throw new IllegalArgumentException(
                    "Obstacle cannot have a HeroCar identity"
            );
        }
    }


    public boolean occupies(Position target) {
        Objects.requireNonNull(
                target,
                "Target position cannot be null"
        );

        if (orientation == Orientation.HORIZONTAL) {
            return target.row() == position.row()
                    && target.column() >= position.column()
                    && target.column() < position.column() + length;
        }

        return target.column() == position.column()
                && target.row() >= position.row()
                && target.row() < position.row() + length;
    }
}
