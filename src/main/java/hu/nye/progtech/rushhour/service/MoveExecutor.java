package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.MoveResult;
import hu.nye.progtech.rushhour.model.GameStatus;
import hu.nye.progtech.rushhour.model.Vehicle;


public class MoveExecutor {
    private final MoveValidator validator = new MoveValidator();

    public MoveResult execute(Board board, Move move) {
        validator.validate(board, move);

        Vehicle moved = board.getVehicle(move.vehicleId()).movedBy(move.distance());
        Board newBoard = board.withMovedVehicle(moved);
        return new MoveResult(newBoard, GameStatus.IN_PROGRESS);
    }
}