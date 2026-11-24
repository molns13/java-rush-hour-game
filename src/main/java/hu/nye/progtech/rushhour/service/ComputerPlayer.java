package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.exception.GameException;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Move;

import java.util.List;
import java.util.Random;

public class ComputerPlayer {
    private final Random random;
    private final MoveGenerator generator;

    public ComputerPlayer(Random random) {
        this(random, new MoveGenerator());
    }

    public ComputerPlayer(Random random, MoveGenerator generator) {
        this.random = random;
        this.generator = generator;
    }

    public Move chooseMove(Board board) {
        if (!hasAnyLegalMove(board)) {
            throw new GameException("Computer has no legal move!");
        }

        List<Character> vehicleIds = board.getVehicleIds();

        while (true) {
            char vehicleId = vehicleIds.get(random.nextInt(vehicleIds.size()));
            List<Move> moves = generator.legalMovesFor(board, vehicleId);

            if (!moves.isEmpty()) {
                return moves.get(random.nextInt(moves.size()));
            }
        }
    }

    private boolean hasAnyLegalMove(Board board) {
        for (char vehicleId : board.getVehicleIds()) {
            if (!generator.legalMovesFor(board, vehicleId).isEmpty()) {
                return true;
            }
        }
        return false;
    }
}