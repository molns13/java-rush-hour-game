package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.MoveResult;
import hu.nye.progtech.rushhour.model.GameStatus;
import hu.nye.progtech.rushhour.model.Vehicle;
import hu.nye.progtech.rushhour.model.ExitPoint;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.model.Position;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;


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

    @Test
    void executeHumanWinsOnExit() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(2, 4),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        ExitPoint exitPoint = new ExitPoint(new Position(2, 7), 'A');

        MoveResult moveResult = new MoveExecutor().execute(
                new Board(6, 8, List.of(vehicle), List.of(exitPoint)),
                new Move('A', 3)
        );

        assertEquals(GameStatus.HUMAN_WON, moveResult.gameStatus());
        assertNull(moveResult.board().getVehicle('A'));
    }

    @Test
    void executeComputerWinsOnExit() {
        Vehicle vehicle = new Vehicle(
                'B',
                new Position(2, 3),
                2,
                Orientation.VERTICAL,
                PlayerType.COMPUTER
        );

        ExitPoint exitPoint = new ExitPoint(new Position(5, 3), 'B');
        Board board = new Board(6, 8, List.of(vehicle), List.of(exitPoint));
        MoveResult moveResult = new MoveExecutor().execute(board, new Move('B', 3));

        assertNull(moveResult.board().getVehicle('B'));
        assertEquals(GameStatus.COMPUTER_WON, moveResult.gameStatus());
    }
}