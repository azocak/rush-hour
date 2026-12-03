package hu.nye.progtech.game;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Direction;
import hu.nye.progtech.model.Exit;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class GameEngine {

    private final MoveValidator moveValidator;
    private final MoveExecutor moveExecutor;

    public GameEngine(
            MoveValidator moveValidator,
            MoveExecutor moveExecutor
    ) {
        this.moveValidator = Objects.requireNonNull(
                moveValidator,
                "MoveValidator cannot be null"
        );

        this.moveExecutor = Objects.requireNonNull(
                moveExecutor,
                "MoveExecutor cannot be null"
        );
    }

    public List<Move> getPossibleMoves(
            Board board,
            String vehicleId
    ) {
        Objects.requireNonNull(board, "Board cannot be null");
        Objects.requireNonNull(
                vehicleId,
                "Vehicle ID cannot be null"
        );

        Optional<Vehicle> vehicleOptional =
                board.findVehicleById(vehicleId);

        if (vehicleOptional.isEmpty()) {
            return List.of();
        }

        Vehicle vehicle = vehicleOptional.get();

        List<Direction> directions = getAllowedDirections(vehicle);

        List<Move> possibleMoves = new ArrayList<>();

        int maximumDistance = Math.max(
                board.rows(),
                board.columns()
        ) + 1;

        for (Direction direction : directions) {

            for (int distance = 1;
                 distance <= maximumDistance;
                 distance++) {

                Move move = new Move(
                        vehicle.id(),
                        direction,
                        distance
                );

                if (moveValidator.validate(board, move).isEmpty()) {
                    possibleMoves.add(move);
                }
            }
        }

        return List.copyOf(possibleMoves);
    }

    public List<Move> getAllPossibleMoves(Board board) {
        Objects.requireNonNull(board, "Board cannot be null");

        List<Move> allPossibleMoves = new ArrayList<>();

        for (Vehicle vehicle : board.vehicles()) {

            List<Move> vehicleMoves = getPossibleMoves(
                    board,
                    vehicle.id()
            );

            allPossibleMoves.addAll(vehicleMoves);
        }

        return List.copyOf(allPossibleMoves);
    }

    public MoveResult processMove(Board board, Move move) {
        Objects.requireNonNull(board, "Board cannot be null");
        Objects.requireNonNull(move, "Move cannot be null");

        Optional<String> validationResult =
                moveValidator.validate(board, move);

        if (validationResult.isPresent()) {
            return MoveResult.failure(
                    move,
                    board,
                    validationResult.get()
            );
        }

        Board updatedBoard = moveExecutor.execute(board, move);

        return MoveResult.success(
                move,
                updatedBoard
        );
    }

    public boolean isGameWon(Board board) {
        Objects.requireNonNull(board, "Board cannot be null");

        for (Exit exit : board.exits()) {

            for (Vehicle vehicle : board.vehicles()) {

                if (vehicle.heroCar() == exit.targetCar()
                        && vehicle.occupies(exit.position())) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean isGameStuck(Board board) {
        Objects.requireNonNull(board, "Board cannot be null");

        if (isGameWon(board)) {
            return false;
        }

        return getAllPossibleMoves(board).isEmpty();
    }

    private List<Direction> getAllowedDirections(Vehicle vehicle) {

        if (vehicle.orientation() == Orientation.HORIZONTAL) {
            return List.of(
                    Direction.LEFT,
                    Direction.RIGHT
            );
        }

        return List.of(
                Direction.UP,
                Direction.DOWN
        );
    }
}
