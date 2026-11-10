package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.exception.InvalidMoveException;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.ExitPoint;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;

public class MoveValidator {
    public void validate(Board board, Move move) {
        Vehicle vehicle = board.getVehicle(move.vehicleId());

        if (vehicle == null) {
            throw new InvalidMoveException("Unknown vehicle ID!");
        }

        int step = 0;

        if (move.distance() > 0) {
            step = 1;
        } else if (move.distance() < 0) {
            step = -1;
        }

        int steps = Math.abs(move.distance());

        int dRow = 0;
        int dCol = 0;

        if (vehicle.getOrientation().isHorizontal()) {
            dCol = step;
        } else {
            dRow = step;
        }

        for (int i = 1; i <= steps; i++) {
            Vehicle moved = vehicle.movedTo(vehicle.getPosition().translate(dRow * i, dCol * i));

            for (Position position : moved.getCoveredPositions()) {
                if (!board.isInBounds(position)) {
                    ExitPoint exit = board.getExit(vehicle.getId());
                    if (exit != null && position.equals(exit.position().translate(dRow, dCol))) {
                        return;
                    }

                    throw new InvalidMoveException("Move leaves the board!");
                }

                Vehicle occupant = board.getVehicleAt(position);

                if (occupant != null && occupant.getId() != vehicle.getId()) {
                    throw new InvalidMoveException("Path is blocked!");
                }
            }


        }
    }

}