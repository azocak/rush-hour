package hu.nye.progtech.game;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Vehicle;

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

        Vehicle movedVehicle = vehicle.withPosition(
                move.destinationFrom(vehicle.position())
        );

        return board.withUpdatedVehicle(movedVehicle);
    }
}
