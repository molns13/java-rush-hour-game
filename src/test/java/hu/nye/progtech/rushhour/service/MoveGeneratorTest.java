package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Move;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MoveGeneratorTest {
    @Test
    void legalMoveForFreeVehicle() {
        Vehicle vehicle = new Vehicle(
                'X',
                new Position(0, 0),
                2,
                Orientation.HORIZONTAL,
                PlayerType.NEUTRAL
        );

        Board board = new Board(1, 4, List.of(vehicle));

        MoveGenerator generator = new MoveGenerator();

        List<Move> expected = List.of(
                new Move('X', 1),
                new Move('X', 2)
        );

        List<Move> moves = generator.legalMovesFor(board, 'X');

        assertEquals(expected, moves);
    }

    @Test
    void legalMovesForLeftOnly() {
        Vehicle vehicle = new Vehicle(
                'X',
                new Position(0, 2),
                2,
                Orientation.HORIZONTAL,
                PlayerType.NEUTRAL
        );

        Board board = new Board(1, 4, List.of(vehicle));

        MoveGenerator generator = new MoveGenerator();

        List<Move> expected = List.of(
                new Move('X', -1),
                new Move('X', -2)
        );

        List<Move> moves = generator.legalMovesFor(board, 'X');

        assertEquals(expected, moves);
    }
}