package hu.nye.progtech.game;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MoveExecutor {

    public Board execute(Board board, Move move) {

        Objects.requireNonNull(board, "Board cannot be null");
        Objects.requireNonNull(move, "Move cannot be null");

        Vehicle vehicle = board.findVehicleById(move.vehicleId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "A megadott jármű nem található."
                        )
                );

        Position newPosition = calculateNewPosition(vehicle, move);

        Vehicle movedVehicle = new Vehicle(
                vehicle.id(),
                vehicle.vehicleType(),
                vehicle.heroCar(),
                newPosition,
                vehicle.orientation(),
                vehicle.length()
        );

        List<Vehicle> updatedVehicles = new ArrayList<>();

        for (Vehicle currentVehicle : board.vehicles()) {
            if (currentVehicle.id().equals(move.vehicleId())) {
                updatedVehicles.add(movedVehicle);
            } else {
                updatedVehicles.add(currentVehicle);
            }
        }

        return new Board(
                board.rows(),
                board.columns(),
                updatedVehicles,
                board.exits()
        );
    }

    private Position calculateNewPosition(Vehicle vehicle, Move move) {

        int row = vehicle.position().row();
        int column = vehicle.position().column();

        switch (move.direction()) {
            case UP -> row -= move.distance();
            case DOWN -> row += move.distance();
            case LEFT -> column -= move.distance();
            case RIGHT -> column += move.distance();
            default -> throw new IllegalStateException(
                    "Unsupported direction: " + move.direction()
            );
        }

        return new Position(row, column);
    }
}
