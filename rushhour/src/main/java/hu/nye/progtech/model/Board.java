package hu.nye.progtech.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record Board(
        int rows,
        int columns,
        List<Vehicle> vehicles,
        List<Exit> exits
) {

    public Board {
        if (rows <= 0 || columns <= 0) {
            throw new IllegalArgumentException(
                    "A tabla mereteinek pozitivnak kell lenniuk."
            );
        }

        Objects.requireNonNull(
                vehicles,
                "A jarmulista nem lehet null."
        );

        Objects.requireNonNull(
                exits,
                "A kijaratlista nem lehet null."
        );

        vehicles = List.copyOf(vehicles);
        exits = List.copyOf(exits);

        BoardValidator.validate(rows, columns, vehicles, exits);
    }

    public boolean isInside(Position position) {
        Objects.requireNonNull(
                position,
                "A pozicio nem lehet null."
        );

        return position.row() >= 0
                && position.row() < rows
                && position.column() >= 0
                && position.column() < columns;
    }

    public boolean isOccupied(Position position) {
        return vehicleAt(position).isPresent();
    }

    public Optional<Vehicle> vehicleAt(Position position) {
        Objects.requireNonNull(
                position,
                "A pozicio nem lehet null."
        );

        return vehicles.stream()
                .filter(vehicle -> vehicle.occupies(position))
                .findFirst();
    }

    public Optional<Vehicle> findVehicleById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }

        return vehicles.stream()
                .filter(vehicle -> vehicle.id().equals(id))
                .findFirst();
    }

    public Board withUpdatedVehicle(Vehicle updatedVehicle) {
        Objects.requireNonNull(
                updatedVehicle,
                "Updated vehicle cannot be null"
        );

        List<Vehicle> updatedVehicles = new ArrayList<>(vehicles.size());
        boolean vehicleFound = false;

        for (Vehicle currentVehicle : vehicles) {
            if (currentVehicle.id().equals(updatedVehicle.id())) {
                updatedVehicles.add(updatedVehicle);
                vehicleFound = true;
            } else {
                updatedVehicles.add(currentVehicle);
            }
        }

        if (!vehicleFound) {
            throw new IllegalArgumentException(
                    "The vehicle to update does not exist: "
                            + updatedVehicle.id()
            );
        }

        return new Board(rows, columns, updatedVehicles, exits);
    }

    public boolean isValidPlacement(Vehicle candidate) {
        Objects.requireNonNull(
                candidate,
                "A vizsgalt jarmu nem lehet null."
        );

        if (!isVehicleInside(candidate)) {
            return false;
        }

        for (Vehicle existing : vehicles) {
            if (existing.id().equals(candidate.id())) {
                continue;
            }

            for (int i = 0; i < candidate.length(); i++) {
                Position occupiedPosition = candidate.occupiedPositionAt(i);

                if (existing.occupies(occupiedPosition)) {
                    return false;
                }
            }
        }

        return true;
    }

    private boolean isVehicleInside(Vehicle vehicle) {
        for (int i = 0; i < vehicle.length(); i++) {
            if (!isInside(vehicle.occupiedPositionAt(i))) {
                return false;
            }
        }

        return true;
    }
}
