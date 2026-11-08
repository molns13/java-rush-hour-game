package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.exception.InvalidMoveException;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Vehicle;
import hu.nye.progtech.rushhour.model.Position;

public class MoveValidator {
    public void validate(Board board, Move move) {
        Vehicle vehicle = board.getVehicle(move.vehicleId());

        if (vehicle == null) {
            throw new InvalidMoveException("Unknown vehicle ID!");
        }

        int dRow = 0;
        int dCol = 0;

        if (vehicle.getOrientation().isHorizontal()) {
            dCol = move.distance();
        } else {
            dRow = move.distance();
        }

        Vehicle moved = vehicle.movedTo(vehicle.getPosition().translate(dRow, dCol));

        for (Position position : moved.getCoveredPositions()) {
            if (!board.isInBounds(position)) {
                throw new InvalidMoveException("Move leaves the board!");
            }
        }
    }

}