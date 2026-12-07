package hu.nye.progtech.ai;

import hu.nye.progtech.game.GameEngine;
import hu.nye.progtech.game.Move;
import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Vehicle;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class RandomAI implements MoveStrategy {

    private final GameEngine gameEngine;
    private final RandomGenerator random;

    public RandomAI(
            GameEngine gameEngine,
            RandomGenerator random
    ) {
        this.gameEngine = Objects.requireNonNull(
                gameEngine,
                "GameEngine cannot be null"
        );

        this.random = Objects.requireNonNull(
                random,
                "RandomGenerator cannot be null"
        );
    }

    @Override
    public Optional<Move> chooseMove(Board board) {

        Objects.requireNonNull(board, "Board cannot be null");

        List<List<Move>> movableVehicles = new ArrayList<>();

        for (Vehicle vehicle : board.vehicles()) {

            List<Move> possibleMoves = gameEngine.getPossibleMoves(
                    board,
                    vehicle.id()
            );

            if (!possibleMoves.isEmpty()) {
                movableVehicles.add(possibleMoves);
            }
        }

        if (movableVehicles.isEmpty()) {
            return Optional.empty();
        }

        int vehicleIndex = random.nextInt(movableVehicles.size());

        List<Move> selectedVehicleMoves =
                movableVehicles.get(vehicleIndex);

        int moveIndex = random.nextInt(selectedVehicleMoves.size());

        return Optional.of(selectedVehicleMoves.get(moveIndex));
    }
}
