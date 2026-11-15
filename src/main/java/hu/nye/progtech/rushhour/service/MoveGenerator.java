package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.exception.InvalidMoveException;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Move;

import java.util.ArrayList;
import java.util.List;

public class MoveGenerator {
    private final MoveValidator validator = new MoveValidator();

    public List<Move> legalMovesFor(Board board, char vehicleId) {
        List<Move> moves = new ArrayList<>();

        int maxDistance = Math.max(board.getRows(), board.getCols());

        for (int distance = 1; distance <= maxDistance; distance++) {
            try {
                Move move = new Move(vehicleId, distance);
                validator.validate(board, move);
                moves.add(move);
            } catch (InvalidMoveException e) {
                break;
            }
        }
        return moves;
    }
}