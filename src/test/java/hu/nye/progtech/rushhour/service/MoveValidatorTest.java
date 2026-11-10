package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Vehicle;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.ExitPoint;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import hu.nye.progtech.rushhour.exception.InvalidMoveException;

import static org.junit.jupiter.api.Assertions.assertThrows;


import org.junit.jupiter.api.Test;

public class MoveValidatorTest {
    @Test
    void validHorizontalMoved() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(2, 1),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        Board board = new Board(6, 8, List.of(vehicle));

        Move move = new Move('A', 1);

        MoveValidator validator = new MoveValidator();

        assertDoesNotThrow(() -> validator.validate(board, move));
    }

    @Test
    void unknownVehicle() {
        Board board = new Board(6, 8);
        Move move = new Move('A', 1);
        MoveValidator validator = new MoveValidator();

        assertThrows(InvalidMoveException.class, () -> validator.validate(board, move));
    }

    @Test
    void validateThrowsWhenOffBoard() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(2, 5),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        Board board = new Board(6, 8, List.of(vehicle));

        Move move = new Move('A', 2);
        MoveValidator validator = new MoveValidator();

        assertThrows(InvalidMoveException.class, () -> validator.validate(board, move));
    }

    @Test
    void validateThrowsWhenMovingUpOffBoard() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(1, 3),
                2,
                Orientation.VERTICAL,
                PlayerType.HUMAN
        );

        Board board = new Board(6, 8, List.of(vehicle));
        Move move = new Move('A', -2);
        MoveValidator validator = new MoveValidator();

        assertThrows(InvalidMoveException.class, () -> validator.validate(board, move));
    }

    @Test
    void validateThrowsWhenPathBlocked() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(2, 0),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        Vehicle vehicle2 = new Vehicle(
                'B',
                new Position(2, 3),
                2,
                Orientation.VERTICAL,
                PlayerType.NEUTRAL
        );

        Board board = new Board(6, 8, List.of(vehicle, vehicle2));

        Move move = new Move('A', 4);

        assertThrows(InvalidMoveException.class, () -> new MoveValidator().validate(board, move));
    }

    @Test
    void validateAcceptsOwnExit() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(2, 4),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        ExitPoint exitPoint = new ExitPoint(new Position(2, 7), 'A');

        Board board = new Board(6, 8, List.of(vehicle), List.of(exitPoint));

        Move move = new Move('A', 3);

        assertDoesNotThrow(() -> new MoveValidator().validate(board, move));
    }

    @Test
    void validateThrowsWhenBlockedNearExit() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(2, 6),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        Vehicle vehicle2 = new Vehicle(
                'B',
                new Position(1, 3),
                2,
                Orientation.VERTICAL,
                PlayerType.NEUTRAL
        );

        ExitPoint exitPoint = new ExitPoint(new Position(2, 7), 'A');

        Board board = new Board(6, 8, List.of(vehicle, vehicle2), List.of(exitPoint));

        Move move = new Move('A', -5);

        assertThrows(InvalidMoveException.class, () -> new MoveValidator().validate(board, move));
    }

    @Test
    void validateAcceptsExitWithExtraDistance() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(2, 4),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        ExitPoint exitPoint = new ExitPoint(new Position(2, 7), 'A');

        Board board = new Board(6, 8, List.of(vehicle), List.of(exitPoint));

        Move move = new Move('A', 5);

        assertDoesNotThrow(() -> new MoveValidator().validate(board, move));
    }

    @Test
    void validateThrowsWhenForeignExit() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(2, 4),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        ExitPoint exitPoint = new ExitPoint(new Position(2, 7), 'B');
        ExitPoint exitPoint2 = new ExitPoint(new Position(4, 7), 'A');

        Board board = new Board(6, 8, List.of(vehicle), List.of(exitPoint, exitPoint2));

        Move move = new Move('A', 3);

        assertThrows(InvalidMoveException.class, () -> new MoveValidator().validate(board, move));
    }
}