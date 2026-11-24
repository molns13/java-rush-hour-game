package hu.nye.progtech.rushhour.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


public class BoardTest {
    @Test
    void rowsOutsied() {
        Board board = new Board(6, 8);

        assertFalse(board.isInBounds(new Position(6, 7)));
    }

    @Test
    void colsOutside() {
        Board board = new Board(6, 8);

        assertFalse(board.isInBounds(new Position(5, 8)));
    }

    @Test
    void topLeft() {
        Board board = new Board(6, 8);

        assertTrue(board.isInBounds(new Position(0, 0)));
    }

    @Test
    void bottomRight() {
        Board board = new Board(6, 8);

        assertTrue(board.isInBounds(new Position(5, 7)));
    }

    @Test
    void negativeRow() {
        Board board = new Board(6, 8);

        assertFalse(board.isInBounds(new Position(-1, 0)));
    }

    @Test
    void negativeCol() {
        Board board = new Board(6, 8);

        assertFalse(board.isInBounds(new Position(0, -1)));
    }

    @Test
    void zeroRows() {
        assertThrows(IllegalArgumentException.class, () -> new Board(0, 8));
    }

    @Test
    void negativeRows() {
        assertThrows(IllegalArgumentException.class, () -> new Board(-1, 8));
    }

    @Test
    void zeroCols() {
        assertThrows(IllegalArgumentException.class, () -> new Board(6, 0));
    }

    @Test
    void negativeCols() {
        assertThrows(IllegalArgumentException.class, () -> new Board(6, -1));
    }

    @Test
    void storesVehicle() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(2, 1),
                3,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        Board board = new Board(6, 8, List.of(vehicle));

        Vehicle actual = board.getVehicle('A');

        assertSame(vehicle, actual);
    }

    @Test
    void duplicateId() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(3, 4),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        Vehicle vehicle2 = new Vehicle(
                'A',
                new Position(1, 2),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        assertThrows(IllegalArgumentException.class, () -> new Board(6, 8, List.of(vehicle, vehicle2)));
    }

    @Test
    void missingVehicle() {
        Board board = new Board(6, 8);

        Vehicle actual = board.getVehicle('Z');

        assertNull(actual);
    }

    @Test
    void nullVehicle() {
        assertThrows(NullPointerException.class, () -> new Board(6, 8, null));
    }

    @Test
    void outsideVehicle() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(5, 7),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        assertThrows(IllegalArgumentException.class, () -> new Board(6, 8, List.of(vehicle)));
    }

    @Test
    void conflict() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(2, 2),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        Vehicle vehicle2 = new Vehicle(
                'B',
                new Position(2, 2),
                2,
                Orientation.VERTICAL,
                PlayerType.HUMAN
        );

        assertThrows(IllegalArgumentException.class, () -> new Board(6, 8, List.of(vehicle, vehicle2)));
    }

    @Test
    void crossing() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(2, 1),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        Vehicle vehicle2 = new Vehicle(
                'B',
                new Position(1, 2),
                2,
                Orientation.VERTICAL,
                PlayerType.HUMAN
        );

        assertThrows(IllegalArgumentException.class, () -> new Board(6, 8, List.of(vehicle, vehicle2)));
    }

    @Test
    void separateVehicles() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(2, 1),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        Vehicle vehicle2 = new Vehicle(
                'B',
                new Position(1, 3),
                2,
                Orientation.VERTICAL,
                PlayerType.HUMAN
        );

        Board board = new Board(6, 8, List.of(vehicle, vehicle2));

        assertSame(vehicle, board.getVehicle('A'));
        assertSame(vehicle2, board.getVehicle('B'));
    }

    @Test
    void possesionedCell() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(2, 1),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );
        Board board = new Board(6, 8, List.of(vehicle));

        assertSame(vehicle, board.getVehicleAt(new Position(2, 2)));
        assertFalse(board.isCellEmpty(new Position(2, 2)));
    }

    @Test
    void freeCell() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(2, 1),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );
        Board board = new Board(6, 8, List.of(vehicle));

        assertNull(board.getVehicleAt(new Position(2, 3)));
        assertTrue(board.isCellEmpty(new Position(2, 3)));
    }

    @Test
    void outsideCell() {
        Board board = new Board(6, 8);

        assertFalse(board.isCellEmpty(new Position(6, 0)));
    }

    @Test
    void storesExits() {
        ExitPoint exitPoint = new ExitPoint(new Position(2, 7), 'A');

        Board board = new Board(6, 8, List.of(), List.of(exitPoint));

        assertSame(exitPoint, board.getExit('A'));
    }

    @Test
    void duplicateExits() {
        ExitPoint exitPoint = new ExitPoint(new Position(2, 7), 'A');
        ExitPoint exitPoint2 = new ExitPoint(new Position(3, 7), 'A');

        assertThrows(IllegalArgumentException.class, () -> new Board(6, 8, List.of(), List.of(exitPoint, exitPoint2)));
    }

    @Test
    void missingExits() {
        Board board = new Board(6, 8);

        ExitPoint exitPoint = board.getExit('A');

        assertNull(exitPoint);
    }

    @Test
    void nullExits() {
        Board board = new Board(6, 8);

        assertThrows(NullPointerException.class, () -> new Board(6, 8, List.of(), null));
    }

    @Test
    void outsideExits() {
        ExitPoint exitPoint = new ExitPoint(new Position(2, 8), 'A');

        assertThrows(IllegalArgumentException.class, () -> new Board(6, 8, List.of(), List.of(exitPoint)));
    }

    @Test
    void interiorExits() {
        ExitPoint exitPoint = new ExitPoint(new Position(2, 3), 'A');

        assertThrows(IllegalArgumentException.class, () -> new Board(6, 8, List.of(), List.of(exitPoint)));
    }

    @Test
    void topExits() {
        ExitPoint exitPoint = new ExitPoint(new Position(0, 3), 'A');
        Board board = new Board(6, 8, List.of(), List.of(exitPoint));

        assertSame(exitPoint, board.getExit('A'));
    }

    @Test
    void bottomExits() {
        ExitPoint exitPoint = new ExitPoint(new Position(5, 3), 'A');
        Board board = new Board(6, 8, List.of(), List.of(exitPoint));

        assertSame(exitPoint, board.getExit('A'));
    }

    @Test
    void leftExits() {
        ExitPoint exitPoint = new ExitPoint(new Position(2, 0), 'A');
        Board board = new Board(6, 8, List.of(), List.of(exitPoint));

        assertSame(exitPoint, board.getExit('A'));
    }

    @Test
    void movedBoard() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(2, 1),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        ExitPoint exitPoint = new ExitPoint(new Position(2, 7), 'A');
        Board original = new Board(6, 8, List.of(vehicle), List.of(exitPoint));
        Vehicle moved = vehicle.movedTo(new Position(2, 3));
        Board updated = original.withMovedVehicle(moved);

        assertSame(moved, updated.getVehicle('A'));
        assertSame(vehicle, original.getVehicle('A'));
        assertFalse(original.isCellEmpty(new Position(2, 1)));
        assertTrue(updated.isCellEmpty(new Position(2, 1)));
        assertSame(moved, updated.getVehicleAt(new Position(2, 4)));
        assertSame(exitPoint, updated.getExit('A'));
        assertNotSame(original, updated);
    }

    @Test
    void noMovedVehicle() {
        Board board = new Board(6, 8);

        assertThrows(NullPointerException.class, () -> board.withMovedVehicle(null));
    }

    @Test
    void unknownMovedVehicle() {
        Board board = new Board(6, 8);
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(2, 3),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        assertThrows(IllegalArgumentException.class, () -> board.withMovedVehicle(vehicle));
    }

    @Test
    void outsideMovedVehicle() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(2, 1),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        Board board = new Board(6, 8, List.of(vehicle));

        Vehicle moved = vehicle.movedTo(new Position(2, 7));

        assertThrows(IllegalArgumentException.class, () -> board.withMovedVehicle(moved));
    }

    @Test
    void overlappingMovedVehicle() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(2, 1),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        Vehicle vehicle2 = new Vehicle(
                'B',
                new Position(2, 4),
                2,
                Orientation.VERTICAL,
                PlayerType.HUMAN
        );

        Board board = new Board(6, 8, List.of(vehicle, vehicle2));

        Vehicle moved = vehicle.movedTo(new Position(2, 3));

        assertThrows(IllegalArgumentException.class, () -> board.withMovedVehicle(moved));
    }

    @Test
    void removedVehicle() {
        Vehicle original = new Vehicle(
                'A',
                new Position(2, 3),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        Vehicle other = new Vehicle(
                'B',
                new Position(4, 1),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        ExitPoint exitPoint = new ExitPoint(new Position(2, 7), 'A');
        Board board = new Board(6, 8, List.of(original, other), List.of(exitPoint));

        Board updated = board.withoutVehicle('A');


        assertNull(updated.getVehicle('A'));
        assertSame(original, board.getVehicle('A'));
        assertNotSame(board, updated);
        assertTrue(updated.isCellEmpty(new Position(2, 3)));
        assertTrue(updated.isCellEmpty(new Position(2, 4)));
        assertSame(other, updated.getVehicle('B'));
        assertSame(exitPoint, updated.getExit('A'));
    }

    @Test
    void unknownRemovedVehicle() {
        Board board = new Board(6, 8);
        assertThrows(IllegalArgumentException.class, () -> board.withoutVehicle('A'));
    }

    @Test
    void vehicleIdsSorted() {
        Vehicle vehicle1 = new Vehicle(
                'A',
                new Position(0, 1),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        Vehicle vehicle2 = new Vehicle(
                'B',
                new Position(1, 1),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        Vehicle vehicle3 = new Vehicle(
                'C',
                new Position(2, 1),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        Board board = new Board(6, 6, List.of(vehicle3, vehicle1, vehicle2));

        assertEquals(List.of('A', 'B', 'C'), board.getVehicleIds());
    }

    @Test
    void sameContentEquals() {
        Vehicle vehicle = new Vehicle('A', new Position(0, 0), 2, Orientation.HORIZONTAL, PlayerType.HUMAN);
        ExitPoint exit = new ExitPoint(new Position(0, 3), 'A');

        Board first = new Board(3, 4, List.of(vehicle), List.of(exit));
        Board second = new Board(3, 4, List.of(vehicle), List.of(exit));

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void movedBoardNotEquals() {
        Vehicle vehicle = new Vehicle('A', new Position(0, 0), 2, Orientation.HORIZONTAL, PlayerType.HUMAN);
        Board board = new Board(3, 4, List.of(vehicle));

        Board moved = board.withMovedVehicle(vehicle.movedBy(1));

        assertNotEquals(board, moved);
    }

    @Test
    void toStringContainsSize() {
        Board board = new Board(3, 4);

        String text = board.toString();

        assertTrue(text.contains("rows=3"));
        assertTrue(text.contains("cols=4"));
    }
}