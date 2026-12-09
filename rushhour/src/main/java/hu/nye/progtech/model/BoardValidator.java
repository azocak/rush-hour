package hu.nye.progtech.model;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;


final class BoardValidator {

    private BoardValidator() {
    }

    static void validate(
            int rows,
            int columns,
            List<Vehicle> vehicles,
            List<Exit> exits
    ) {
        validateExits(rows, columns, vehicles, exits);
        validateVehicles(rows, columns, vehicles, exits);
    }

    private static void validateVehicles(
            int rows,
            int columns,
            List<Vehicle> vehicles,
            List<Exit> exits
    ) {
        Set<String> vehicleIds = new HashSet<>();

        for (Vehicle vehicle : vehicles) {
            Objects.requireNonNull(
                    vehicle,
                    "A jarmulista nem tartalmazhat null elemet."
            );

            if (!vehicleIds.add(vehicle.id())) {
                throw new BoardValidationException(
                        "Duplicate vehicle ID: " + vehicle.id(),
                        vehicle.id(),
                        null
                );
            }

            if (!isVehicleInsideOrAtOwnExit(
                    vehicle, rows, columns, exits)) {
                throw new BoardValidationException(
                        "Invalid vehicle position: " + vehicle.id(),
                        vehicle.id(),
                        null
                );
            }
        }

        for (int i = 0; i < vehicles.size(); i++) {
            for (int j = i + 1; j < vehicles.size(); j++) {
                Vehicle first = vehicles.get(i);
                Vehicle second = vehicles.get(j);

                for (int k = 0; k < first.length(); k++) {
                    Position position = first.occupiedPositionAt(k);

                    if (second.occupies(position)) {
                        throw new BoardValidationException(
                                "A jarmuvek utkoznek: "
                                        + first.id() + " es " + second.id(),
                                first.id(),
                                second.id()
                        );
                    }
                }
            }
        }
    }

    private static void validateExits(
            int rows,
            int columns,
            List<Vehicle> vehicles,
            List<Exit> exits
    ) {
        if (exits.size() != 2) {
            throw new IllegalArgumentException(
                    "A táblának pontosan két kijárattal kell rendelkeznie."
            );
        }

        // A Map megőrzi, hogy az adott hőskocsi-identitáshoz
        // melyik járműazonosító tartozik.
        Map<HeroCar, String> heroCars = new HashMap<>();

        for (Vehicle vehicle : vehicles) {
            if (vehicle.vehicleType() == VehicleType.HERO) {
                String previousId = heroCars.putIfAbsent(
                        vehicle.heroCar(),
                        vehicle.id()
                );

                if (previousId != null) {
                    throw new BoardValidationException(
                            "Duplicate hero car identity: "
                                    + vehicle.heroCar(),
                            previousId,
                            vehicle.id()
                    );
                }
            }
        }

        if (heroCars.size() != 2
                || !heroCars.containsKey(HeroCar.A_CAR)
                || !heroCars.containsKey(HeroCar.B_CAR)) {
            throw new IllegalArgumentException(
                    "A táblán pontosan egy A és egy B hőskocsinak kell lennie."
            );
        }

        Set<HeroCar> targetCars = new HashSet<>();
        Set<Position> exitPositions = new HashSet<>();

        for (Exit exit : exits) {
            Objects.requireNonNull(
                    exit,
                    "A kijaratlista nem tartalmazhat null elemet."
            );

            if (!exitPositions.add(exit.position())) {
                throw new BoardValidationException(
                        "A két kijárat nem lehet ugyanazon a pozíción.",
                        exit.targetCar()
                );
            }

            if (!targetCars.add(exit.targetCar())) {
                throw new BoardValidationException(
                        "Egy hőskocsihoz nem tartozhat két kijárat.",
                        exit.targetCar()
                );
            }

            Vehicle targetVehicle = vehicles.stream()
                    .filter(vehicle ->
                            vehicle.vehicleType() == VehicleType.HERO
                                    && vehicle.heroCar() == exit.targetCar()
                    )
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(
                            "A kijárat céljárműve nem létezik: "
                                    + exit.targetCar()
                    ));

            if (!isExitOnCorrectEdge(exit, rows, columns)) {
                throw new BoardValidationException(
                        "A kijárat nem a megfelelő táblas szélen van.",
                        exit.targetCar()
                );
            }

            if (!matchesTargetVehicle(exit, targetVehicle)) {
                throw new BoardValidationException(
                        "A kijárat iránya vagy sávja nem egyezik "
                                + "a céljárművel.",
                        exit.targetCar()
                );
            }
        }

        if (targetCars.size() != 2
                || !targetCars.contains(HeroCar.A_CAR)
                || !targetCars.contains(HeroCar.B_CAR)) {
            throw new IllegalArgumentException(
                    "Egy A_CAR és egy B_CAR kijárat szükséges."
            );
        }
    }

    private static boolean isExitOnCorrectEdge(
            Exit exit,
            int rows,
            int columns
    ) {
        Position position = exit.position();

        return switch (exit.direction()) {
            case RIGHT ->
                    position.column() == columns
                            && position.row() >= 0
                            && position.row() < rows;
            case LEFT ->
                    position.column() == -1
                            && position.row() >= 0
                            && position.row() < rows;
            case DOWN ->
                    position.row() == rows
                            && position.column() >= 0
                            && position.column() < columns;
            case UP ->
                    position.row() == -1
                            && position.column() >= 0
                            && position.column() < columns;
        };
    }

    private static boolean matchesTargetVehicle(
            Exit exit,
            Vehicle vehicle
    ) {
        Position exitPosition = exit.position();
        Position vehiclePosition = vehicle.position();

        return switch (exit.direction()) {
            case RIGHT, LEFT ->
                    vehicle.orientation() == Orientation.HORIZONTAL
                            && vehiclePosition.row() == exitPosition.row();
            case UP, DOWN ->
                    vehicle.orientation() == Orientation.VERTICAL
                            && vehiclePosition.column() == exitPosition.column();
        };
    }

    private static boolean isVehicleInsideOrAtOwnExit(
            Vehicle vehicle,
            int rows,
            int columns,
            List<Exit> exits
    ) {
        int outsideCells = 0;
        Exit ownExit = null;

        if (vehicle.vehicleType() == VehicleType.HERO) {
            ownExit = exits.stream()
                    .filter(exit -> exit.targetCar() == vehicle.heroCar())
                    .findFirst()
                    .orElse(null);
        }

        for (int i = 0; i < vehicle.length(); i++) {
            Position occupied = vehicle.occupiedPositionAt(i);

            boolean inside =
                    occupied.row() >= 0
                            && occupied.row() < rows
                            && occupied.column() >= 0
                            && occupied.column() < columns;

            if (inside) {
                continue;
            }

            if (ownExit == null) {
                return false;
            }

            if (!occupied.equals(ownExit.position())) {
                return false;
            }

            outsideCells++;
        }

        return outsideCells <= 1;
    }
}
