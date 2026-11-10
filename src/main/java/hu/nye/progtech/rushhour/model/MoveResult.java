package hu.nye.progtech.rushhour.model;

import java.util.Objects;

public record MoveResult(Board board, GameStatus gameStatus) {
    public MoveResult {
        Objects.requireNonNull(board, "Board cannot be null.");
        Objects.requireNonNull(gameStatus, "GameStatus cannot be null.");
    }
}