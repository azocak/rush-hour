package hu.nye.progtech.game;

import hu.nye.progtech.ai.MoveStrategy;
import hu.nye.progtech.ai.RandomAI;
import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.HeroCar;

import java.util.Objects;
import java.util.Optional;
import java.util.Random;

public class Game {

    private final GameEngine gameEngine;
    private final GameSetup gameSetup;
    private final MoveStrategy moveStrategy;

    private Board currentBoard;
    private GameState state;

    public Game(GameSetup setup, GameEngine gameEngine) {
        this(
                setup,
                gameEngine,
                new RandomAI(gameEngine, new Random())
        );
    }

    public Game(
            GameSetup setup,
            GameEngine gameEngine,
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

        Board initialBoard = gameSetup.board();
        this.state = determineBoardState(initialBoard);
        this.currentBoard = initialBoard;
    }

    public Board currentBoard() {
        return currentBoard;
    }

    public void loadBoard(Board board) {
        Board candidateBoard = Objects.requireNonNull(
                board,
                "Board cannot be null"
        );
        GameState candidateState = determineBoardState(candidateBoard);

        currentBoard = candidateBoard;
        state = candidateState;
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
            Board updatedBoard = result.board();
            GameState updatedState = gameEngine.isGameWon(updatedBoard)
                    ? GameState.WON
                    : GameState.IN_PROGRESS;

            currentBoard = updatedBoard;
            state = updatedState;
        }

        return result;
    }

    public Optional<MoveResult> processComputerMove() {
        if (state != GameState.IN_PROGRESS) {
            return Optional.empty();
        }

        Move computerMove = moveStrategy.chooseMove(currentBoard)
                .orElseThrow(() -> new IllegalStateException(
                        "Move strategy returned no move for a playable board."
                ));

        return Optional.of(processMove(computerMove));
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

    private GameState determineBoardState(Board board) {
        if (gameEngine.isGameWon(board)) {
            return GameState.WON;
        }

        if (!gameEngine.hasAnyPossibleMove(board)) {
            throw new IllegalArgumentException(
                    "The board is not playable: no legal moves are available."
            );
        }

        return GameState.IN_PROGRESS;
    }
}
