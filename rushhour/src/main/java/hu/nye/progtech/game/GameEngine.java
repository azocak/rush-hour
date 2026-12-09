package hu.nye.progtech.game;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Direction;
import hu.nye.progtech.model.Exit;
import hu.nye.progtech.model.HeroCar;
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

        return board.findVehicleById(vehicleId)
                .map(vehicle -> getPossibleMoves(board, vehicle))
                .orElseGet(List::of);
    }

    public List<Move> getAllPossibleMoves(Board board) {
        Objects.requireNonNull(board, "Board cannot be null");

        List<Move> allPossibleMoves = new ArrayList<>();

        for (Vehicle vehicle : board.vehicles()) {
            allPossibleMoves.addAll(getPossibleMoves(board, vehicle));
        }

        return List.copyOf(allPossibleMoves);
    }

    public boolean hasAnyPossibleMove(Board board) {
        Objects.requireNonNull(board, "Board cannot be null");

        return board.vehicles().stream()
                .anyMatch(vehicle -> !getPossibleMoves(board, vehicle).isEmpty());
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

    public Optional<HeroCar> findWinningHeroCar(Board board) {
        Objects.requireNonNull(board, "Board cannot be null");

        for (Exit exit : board.exits()) {
            for (Vehicle vehicle : board.vehicles()) {
                if (vehicle.heroCar() == exit.targetCar()
                        && vehicle.occupies(exit.position())) {
                    return Optional.of(vehicle.heroCar());
                }
            }
        }

        return Optional.empty();
    }

    public boolean isGameWon(Board board) {
        return findWinningHeroCar(board).isPresent();
    }

    public boolean isGameStuck(Board board) {
        Objects.requireNonNull(board, "Board cannot be null");

        return !isGameWon(board) && !hasAnyPossibleMove(board);
    }

    private List<Move> getPossibleMoves(Board board, Vehicle vehicle) {
        List<Move> possibleMoves = new ArrayList<>();
        int maximumDistance = MoveValidator.maximumAllowedDistance(board);

        for (Direction direction : vehicle.orientation().allowedDirections()) {
            for (int distance = 1;
                 distance <= maximumDistance;
                 distance++) {

                Move move = new Move(
                        vehicle.id(),
                        direction,
                        distance
                );

                if (moveValidator.validate(board, move).isPresent()) {
                    break;
                }

                possibleMoves.add(move);
            }
        }

        return List.copyOf(possibleMoves);
    }
}
