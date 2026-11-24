package hu.nye.progtech.rushhour.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class VehicleTest {
    @Test
    void horizontalPositions() {
        Vehicle vehicle = new Vehicle(
                'A',
                new Position(2, 1),
                3,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        List<Position> expected = List.of(
                new Position(2, 1),
                new Position(2, 2),
                new Position(2, 3)
        );

        List<Position> actual = vehicle.getCoveredPositions();

        assertEquals(expected, actual);
    }

    @Test
    void verticalPositions() {
        Vehicle vehicle = new Vehicle(
                'B',
                new Position(1, 3),
                2,
                Orientation.VERTICAL,
                PlayerType.HUMAN
        );

        List<Position> expected = List.of(
                new Position(1, 3),
                new Position(2, 3)
        );

        List<Position> actual = vehicle.getCoveredPositions();

        assertEquals(expected, actual);
    }

    @Test
    void singlePosition() {
        Vehicle vehicle = new Vehicle(
                'C',
                new Position(4, 2),
                1,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        List<Position> expected = List.of(
                new Position(4, 2)
        );

        List<Position> actual = vehicle.getCoveredPositions();

        assertEquals(expected, actual);


    }

    @Test
    void zeroLength() {
        assertThrows(IllegalArgumentException.class, () -> new Vehicle(
                'D',
                new Position(1, 2),
                0,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        ));
    }

    @Test
    void negativeLength() {
        assertThrows(IllegalArgumentException.class, () -> new Vehicle(
                'E',
                new Position(1, 1),
                -1,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        ));
    }

    @Test
    void nullPosition() {
        assertThrows(NullPointerException.class, () -> new Vehicle(
                'F',
                null,
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        ));
    }

    @Test
    void nullOrientation() {
        assertThrows(NullPointerException.class, () -> new Vehicle(
                'G',
                new Position(1, 1),
                2,
                null,
                PlayerType.HUMAN
        ));
    }

    @Test
    void nullOwner() {
        assertThrows(NullPointerException.class, () -> new Vehicle(
                'H',
                new Position(1, 2),
                2,
                Orientation.HORIZONTAL,
                null
        ));
    }

    @Test
    void movedVehicle() {
        Vehicle original = new Vehicle(
                'A',
                new Position(2, 1),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        Vehicle moved = original.movedTo(new Position(2, 3));

        assertEquals(new Position(2, 3), moved.getPosition());
        assertEquals(new Position(2, 1), original.getPosition());
        assertEquals(original.getId(), moved.getId());
        assertEquals(original.getOrientation(), moved.getOrientation());
        assertEquals(original.getOwner(), moved.getOwner());
        assertEquals(original.getLength(), moved.getLength());

        assertNotSame(original, moved);
    }

    @Test
    void nullMovePosition() {
        Vehicle original = new Vehicle(
                'A',
                new Position(2, 3),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        assertThrows(NullPointerException.class, () -> original.movedTo(null));
    }

    @Test
    void movedByShiftsHorizontalVehicle() {
        Vehicle original = new Vehicle(
                'A',
                new Position(2, 1),
                2,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        );

        Vehicle moved = original.movedBy(3);

        assertEquals(new Position(2, 4), moved.getPosition());
    }

    @Test
    void movedByShiftsVerticalVehicle() {
        Vehicle original = new Vehicle(
                'A',
                new Position(1, 3),
                2,
                Orientation.VERTICAL,
                PlayerType.HUMAN
        );

        Vehicle moved = original.movedBy(2);

        assertEquals(new Position(3, 3), moved.getPosition());
    }

    @Test
    void sameDataEquals() {
        Vehicle first = new Vehicle('A', new Position(2, 1), 2, Orientation.HORIZONTAL, PlayerType.HUMAN);
        Vehicle second = new Vehicle('A', new Position(2, 1), 2, Orientation.HORIZONTAL, PlayerType.HUMAN);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void differentPositionNotEquals() {
        Vehicle first = new Vehicle('A', new Position(2, 1), 2, Orientation.HORIZONTAL, PlayerType.HUMAN);
        Vehicle second = first.movedBy(1);

        assertNotEquals(first, second);
    }

    @Test
    void toStringContainsData() {
        Vehicle vehicle = new Vehicle('A', new Position(2, 1), 2, Orientation.HORIZONTAL, PlayerType.HUMAN);

        String text = vehicle.toString();

        assertTrue(text.contains("id=A"));
        assertTrue(text.contains("HUMAN"));
    }
}