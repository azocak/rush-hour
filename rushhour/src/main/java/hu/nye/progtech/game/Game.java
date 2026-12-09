package hu.nye.progtech.game;

import hu.nye.progtech.ai.MoveStrategy;
import hu.nye.progtech.ai.RandomAI;
import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.HeroCar;

import java.util.Objects;
import java.util.Optional;
import java.util.Random;

public class Game {

    private final hu.nye.progtech.game.GameEngine gameEngine;
    private final GameSetup gameSetup;
    private final MoveStrategy moveStrategy;

    private Board currentBoard;
    private GameState state;

    public Game(GameSetup setup, hu.nye.progtech.game.GameEngine gameEngine) {
        this(
                setup,
                gameEngine,
                new RandomAI(gameEngine, new Random())
        );
    }

    public Game(
            GameSetup setup,
            hu.nye.progtech.game.GameEngine gameEngine,
            MoveStrategy moveStrategy
    ) {
        this.gameSetup = Objects.requireNonNull(
                setup,
                "GameSetup cannot be null"
        );
        this.gameEngine = Objects.requireNonNull(
                gameEngine,
                "GameEngine cannot be null"
        );
        this.moveStrategy = Objects.requireNonNull(
                moveStrategy,
                "MoveStrategy cannot be null"
        );

        this.currentBoard = gameSetup.board();
        this.state = determineGameState(currentBoard);
    }

    public Board currentBoard() {
        return currentBoard;
    }

    public void loadBoard(Board board) {
        currentBoard = Objects.requireNonNull(
                board,
                "Board cannot be null"
        );
        state = determineGameState(currentBoard);
    }

    public GameState state() {
        return state;
    }

    public GameSetup gameSetup() {
        return gameSetup;
    }

    public MoveResult processMove(Move move) {
        Objects.requireNonNull(move, "Move cannot be null");

        if (state != GameState.IN_PROGRESS) {
            return MoveResult.failure(
                    move,
                    currentBoard,
                    "The game has already ended."
            );
        }

        MoveResult result = gameEngine.processMove(currentBoard, move);

        if (result.successful()) {
            currentBoard = result.board();
            state = determineGameState(currentBoard);
        }

        return result;
    }

    public Optional<MoveResult> processComputerMove() {
        if (state != GameState.IN_PROGRESS) {
            return Optional.empty();
        }

        Optional<Move> computerMove = moveStrategy.chooseMove(currentBoard);

        if (computerMove.isEmpty()) {
            state = GameState.STUCK;
            return Optional.empty();
        }

        return Optional.of(
                processMove(computerMove.orElseThrow())
        );
    }

    public Optional<Winner> winner() {
        if (state != GameState.WON) {
            return Optional.empty();
        }

        HeroCar winningHeroCar = gameEngine.findWinningHeroCar(currentBoard)
                .orElseThrow(() -> new IllegalStateException(
                        "Game is won, but the winning vehicle could not be found."
                ));

        PlayerType playerType = gameSetup.playerFor(winningHeroCar);

        return Optional.of(
                playerType == PlayerType.HUMAN
                        ? Winner.HUMAN
                        : Winner.COMPUTER
        );
    }

    private GameState determineGameState(Board board) {
        if (gameEngine.isGameWon(board)) {
            return GameState.WON;
        }

        if (!gameEngine.hasAnyPossibleMove(board)) {
            return GameState.STUCK;
        }

        return GameState.IN_PROGRESS;
    }
}
