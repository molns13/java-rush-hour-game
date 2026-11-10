package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.GameStatus;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.MoveResult;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;


public class MoveExecutor {
    private final MoveValidator validator = new MoveValidator();

    public MoveResult execute(Board board, Move move) {
        validator.validate(board, move);

        Vehicle moved = board.getVehicle(move.vehicleId()).movedBy(move.distance());

        for (Position position : moved.getCoveredPositions()) {
            if (!board.isInBounds(position)) {
                GameStatus status;

                if (moved.getOwner() == PlayerType.HUMAN) {
                    status = GameStatus.HUMAN_WON;
                } else {
                    status = GameStatus.COMPUTER_WON;
                }

                return new MoveResult(board.withoutVehicle(moved.getId()), status);
            }
        }

        Board newBoard = board.withMovedVehicle(moved);
        return new MoveResult(newBoard, GameStatus.IN_PROGRESS);
    }
}