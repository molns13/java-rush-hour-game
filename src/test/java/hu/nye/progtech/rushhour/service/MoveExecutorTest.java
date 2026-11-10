package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Vehicle;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.MoveResult;
import hu.nye.progtech.rushhour.model.GameStatus;

import java.util.List;


import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class MoveExecutorTest {
    @Test
    void executeMovesVehicle() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(2, 1),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        Board board = new Board(6, 8, List.of(vehicle));

        MoveResult moveResult = new MoveExecutor().execute(board, new Move('A', 2));

        assertEquals(GameStatus.IN_PROGRESS, moveResult.gameStatus());
        assertEquals(new Position(2, 3), moveResult.board().getVehicle('A').getPosition());
    }

}