package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.exception.InvalidMoveException;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Vehicle;

public class MoveValidator {
    public void validate(Board board, Move move) {
        Vehicle vehicle = board.getVehicle(move.vehicleId());

        if (vehicle == null) {
            throw new InvalidMoveException("Unknown vehicle ID!");
        }
    }

}