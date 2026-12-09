package hu.nye.progtech.game;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;

import java.util.Objects;
import java.util.Optional;

public class MoveValidator {

    public Optional<String> validate(Board board, Move move) {
        Objects.requireNonNull(board, "Board cannot be null");
        Objects.requireNonNull(move, "Move cannot be null");

        Optional<Vehicle> vehicleOptional =
                board.findVehicleById(move.vehicleId());

        if (vehicleOptional.isEmpty()) {
            return Optional.of("A megadott jármű nem található.");
        }

        Vehicle vehicle = vehicleOptional.get();

        if (!vehicle.orientation().allows(move.direction())) {
            return Optional.of(
                    "A járművet csak a tájolásának megfelelő irányban "
                            + "lehet mozgatni."
            );
        }

        /*
         * Egy szabályos lépés legfeljebb a tábla méretével
         * és egy további kijárati mezővel lehet hosszabb.
         * Ez megakadályozza a szükségtelenül hosszú ciklust is.
         */
        if (move.distance() > maximumAllowedDistance(board)) {
            return Optional.of(
                    "A mozgatás távolsága meghaladja a megengedett értéket."
            );
        }

        if (!isPathClear(board, vehicle, move)) {
            return Optional.of(
                    "A jármű útját egy másik jármű akadályozza."
            );
        }

        Position newPosition = move.destinationFrom(vehicle.position());
        Vehicle movedVehicle = vehicle.withPosition(newPosition);

        if (!isValidFinalBoard(board, movedVehicle)) {
            return Optional.of(
                    "A jármű új pozíciója nem szabályos, "
                            + "vagy nem a saját kijáratára vezet."
            );
        }

        return Optional.empty();
    }

    static int maximumAllowedDistance(Board board) {
        Objects.requireNonNull(board, "Board cannot be null");
        return Math.max(board.rows(), board.columns()) + 1;
    }

    private boolean isPathClear(
            Board board,
            Vehicle vehicle,
            Move move
    ) {
        int startRow = vehicle.position().row();
        int startColumn = vehicle.position().column();

        for (int step = 1; step <= move.distance(); step++) {
            Position nextPosition;

            switch (move.direction()) {
                case LEFT -> nextPosition = new Position(
                        startRow,
                        startColumn - step
                );

                case RIGHT -> nextPosition = new Position(
                        startRow,
                        startColumn + vehicle.length() - 1 + step
                );

                case UP -> nextPosition = new Position(
                        startRow - step,
                        startColumn
                );

                case DOWN -> nextPosition = new Position(
                        startRow + vehicle.length() - 1 + step,
                        startColumn
                );

                default -> throw new IllegalStateException(
                        "Ismeretlen mozgatási irány."
                );
            }

            if (board.isOccupied(nextPosition)) {
                return false;
            }
        }

        return true;
    }

    private boolean isValidFinalBoard(
            Board board,
            Vehicle movedVehicle
    ) {
        try {
            board.withUpdatedVehicle(movedVehicle);
            return true;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}