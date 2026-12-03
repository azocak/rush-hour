package hu.nye.progtech.game;

import hu.nye.progtech.model.Board;

import java.util.Objects;

public record MoveResult(
        Move move,
        Board board,
        boolean successful,
        String message
) {

    public MoveResult {
        Objects.requireNonNull(
                move,
                "Move cannot be null"
        );

        Objects.requireNonNull(
                board,
                "Board cannot be null"
        );

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                    "Message cannot be null or blank"
            );
        }
    }

    public static MoveResult success(Move move, Board board) {
        return new MoveResult(
                move,
                board,
                true,
                "Move completed successfully."
        );
    }

    public static MoveResult failure(
            Move move,
            Board originalBoard,
            String reason
    ) {
        return new MoveResult(
                move,
                originalBoard,
                false,
                reason
        );
    }
}
