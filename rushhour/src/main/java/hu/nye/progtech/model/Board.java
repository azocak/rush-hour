package hu.nye.progtech.model;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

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

        validateExits(rows, columns, vehicles, exits);
        validateVehicles(rows, columns, vehicles, exits);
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
                Position occupiedPosition = occupiedPosition(candidate, i);

                if (existing.occupies(occupiedPosition)) {
                    return false;
                }
            }
        }

        return true;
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
                    Position position = occupiedPosition(first, k);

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

        // 1. A táblán található hőskocsik azonosítóinak ellenőrzése.
        // A Map megőrzi, hogy az adott hőskocsi-identitáshoz melyik
        // járműazonosító tartozik, így duplikáció esetén mindkettő ismert.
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

        // Pontosan egy A és egy B hőskocsinak kell lennie.
        if (heroCars.size() != 2
                || !heroCars.containsKey(HeroCar.A_CAR)
                || !heroCars.containsKey(HeroCar.B_CAR)) {
            throw new IllegalArgumentException(
                    "A táblán pontosan egy A és egy B hőskocsinak kell lennie."
            );
        }

        // 2. A kijáratok ellenőrzése.
        Set<HeroCar> targetCars = new HashSet<>();
        Set<Position> exitPositions = new HashSet<>();

        for (Exit exit : exits) {
            Objects.requireNonNull(
                    exit,
                    "A kijáratlista nem tartalmazhat null elemet."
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

            // Megkeressük a kijárathoz tartozó hőskocsit.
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

            // A kijáratnak a megfelelő táblaszélen kell lennie.
            if (!isExitOnCorrectEdge(exit, rows, columns)) {
                throw new BoardValidationException(
                        "A kijárat nem a megfelelő táblas szélen van.",
                        exit.targetCar()
                );
            }

            // A kijárat irányának és sávjának egyeznie kell.
            if (!matchesTargetVehicle(exit, targetVehicle)) {
                throw new BoardValidationException(
                        "A kijárat iránya vagy sávja nem egyezik "
                                + "a céljárművel.",
                        exit.targetCar()
                );
            }
        }

        // Mindkét hőskocsihoz pontosan egy kijárat kell.
        if (targetCars.size() != 2
                || !targetCars.contains(HeroCar.A_CAR)
                || !targetCars.contains(HeroCar.B_CAR)) {
            throw new IllegalArgumentException(
                    "Egy A_CAR és egy B_CAR kijárat szükséges."
            );
        }
    }


    /**
     * Ellenorzi, hogy a kijarat a megfelelo tablaszelen van-e.
     */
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

    /**
     * Ellenorzi a kijarat es a celjarmu tajolasanak,
     * valamint savjanak egyezeset.
     */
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

    /**
     * Ellenorzi, hogy a jarmu teljesen a tablan belul van-e,
     * vagy szabalyos gyoztes pozicioban a sajat kijaratara log-e ki.
     */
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
            Position occupied = occupiedPosition(vehicle, i);

            boolean inside =
                    occupied.row() >= 0
                            && occupied.row() < rows
                            && occupied.column() >= 0
                            && occupied.column() < columns;

            if (inside) {
                continue;
            }

            // Akadaly nem hagyhatja el a tablat.
            if (ownExit == null) {
                return false;
            }

            // Csak a sajat kijarat mezore lehet kilepni.
            if (!occupied.equals(ownExit.position())) {
                return false;
            }

            outsideCells++;
        }

        // Legfeljebb egy mező lehet a táblán kívül.
        return outsideCells <= 1;
    }

    /**
     * Ellenorzi, hogy a jarmu minden mezovel a tablan belul van-e.
     */
    private static boolean isVehicleInside(
            Vehicle vehicle,
            int rows,
            int columns
    ) {
        Position position = vehicle.position();

        for (int i = 0; i < vehicle.length(); i++) {
            Position occupied = occupiedPosition(vehicle, i);

            if (occupied.row() < 0 || occupied.row() >= rows
                    || occupied.column() < 0
                    || occupied.column() >= columns) {
                return false;
            }
        }

        return true;
    }

    /**
     * Ellenorzi, hogy a jarmu a jelenlegi tabla mereten belul van-e.
     */
    private boolean isVehicleInside(Vehicle vehicle) {
        return isVehicleInside(vehicle, rows, columns);
    }

    /**
     * Kiszamitja a jarmu egyik elfoglalt mezot.
     */
    private static Position occupiedPosition(Vehicle vehicle, int offset) {
        Position start = vehicle.position();

        if (vehicle.orientation() == Orientation.HORIZONTAL) {
            return new Position(
                    start.row(),
                    start.column() + offset
            );
        }

        return new Position(
                start.row() + offset,
                start.column()
        );
    }
}
