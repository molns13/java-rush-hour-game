package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.exception.GameException;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ComputerPlayerTest {
    @Test
    void onlyMoveChosen() {
        Vehicle vehicle = new Vehicle('X', new Position(0, 0), 2, Orientation.HORIZONTAL, PlayerType.NEUTRAL);
        Board board = new Board(1, 3, List.of(vehicle));
        ComputerPlayer player = new ComputerPlayer(new Random(42));

        Move move = player.chooseMove(board);

        assertEquals(new Move('X', 1), move);
    }

    @Test
    void skipsStuckVehicle() {
        Vehicle x = new Vehicle('X', new Position(0, 0), 2, Orientation.HORIZONTAL, PlayerType.NEUTRAL);
        Vehicle y = new Vehicle('Y', new Position(0, 2), 2, Orientation.VERTICAL, PlayerType.NEUTRAL);
        Vehicle z = new Vehicle('Z', new Position(1, 0), 1, Orientation.HORIZONTAL, PlayerType.NEUTRAL);
        Board board = new Board(2, 3, List.of(x, y, z));
        ComputerPlayer player = new ComputerPlayer(new Random(7));

        for (int i = 0; i < 20; i++) {
            Move move = player.chooseMove(board);
            assertEquals('Z', move.vehicleId());
        }
    }

    @Test
    void chosenMoveIsLegal() {
        Vehicle a = new Vehicle('A', new Position(0, 0), 2, Orientation.HORIZONTAL, PlayerType.HUMAN);
        Vehicle b = new Vehicle('B', new Position(1, 3), 2, Orientation.VERTICAL, PlayerType.COMPUTER);
        Board board = new Board(4, 5, List.of(a, b));
        ComputerPlayer player = new ComputerPlayer(new Random(1));
        MoveGenerator generator = new MoveGenerator();

        Move move = player.chooseMove(board);

        assertTrue(generator.legalMovesFor(board, move.vehicleId()).contains(move));
    }

    @Test
    void noMoveThrows() {
        Vehicle vehicle = new Vehicle('X', new Position(0, 0), 2, Orientation.HORIZONTAL, PlayerType.NEUTRAL);
        Board board = new Board(1, 2, List.of(vehicle));
        ComputerPlayer player = new ComputerPlayer(new Random(42));

        assertThrows(GameException.class, () -> player.chooseMove(board));
    }
}