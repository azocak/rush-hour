package hu.nye.progtech.game;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Direction;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.Orientation;

import java.util.ArrayList;
import java.util.List;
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

        if (!isDirectionValid(vehicle, move.direction())) {
            return Optional.of(
                    "A járművet csak a tájolásának megfelelő irányban "
                            + "lehet mozgatni."
            );
        }

        /*
         * Egy szabályos lépés legfeljebb a tábla méretével
         * és egy további kijárati mezővel lehet hosszabb.
         */
        int maximumDistance = Math.max(
                board.rows(),
                board.columns()
        ) + 1;

        if (move.distance() > maximumDistance) {
            return Optional.of(
                    "A mozgatás távolsága meghaladja a megengedett értéket."
            );
        }

        if (!isPathClear(board, vehicle, move)) {
            return Optional.of(
                    "A jármű útját egy másik jármű akadályozza."
            );
        }

        Position newPosition = calculateNewPosition(vehicle, move);

        Vehicle movedVehicle = new Vehicle(
                vehicle.id(),
                vehicle.vehicleType(),
                vehicle.heroCar(),
                newPosition,
                vehicle.orientation(),
                vehicle.length()
        );

        if (!isValidFinalBoard(board, movedVehicle)) {
            return Optional.of(
                    "A jármű új pozíciója nem szabályos, "
                            + "vagy nem a saját kijáratára vezet."
            );
        }

        return Optional.empty();
    }


    private boolean isDirectionValid(
            Vehicle vehicle,
            Direction direction
    ) {
        if (vehicle.orientation() == Orientation.HORIZONTAL) {
            return direction == Direction.LEFT
                    || direction == Direction.RIGHT;
        }

        return direction == Direction.UP
                || direction == Direction.DOWN;
    }

    private Position calculateNewPosition(
            Vehicle vehicle,
            Move move
    ) {
        int row = vehicle.position().row();
        int column = vehicle.position().column();

        switch (move.direction()) {
            case UP -> row -= move.distance();
            case DOWN -> row += move.distance();
            case LEFT -> column -= move.distance();
            case RIGHT -> column += move.distance();
            default -> throw new IllegalStateException(
                    "Ismeretlen mozgatási irány."
            );
        }

        return new Position(row, column);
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
        List<Vehicle> updatedVehicles = new ArrayList<>();

        for (Vehicle vehicle : board.vehicles()) {
            if (vehicle.id().equals(movedVehicle.id())) {
                updatedVehicles.add(movedVehicle);
            } else {
                updatedVehicles.add(vehicle);
            }
        }

        try {
            new Board(
                    board.rows(),
                    board.columns(),
                    updatedVehicles,
                    board.exits()
            );
            return true;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}