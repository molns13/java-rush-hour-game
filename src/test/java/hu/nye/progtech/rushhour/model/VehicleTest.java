package hu.nye.progtech.rushhour.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class VehicleTest {
    @Test
    void horizontalPositions() {
        // előkészítjük a járműveket és az elvárt eredményt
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
    void zeroLength () {
        assertThrows(IllegalArgumentException.class, () -> new Vehicle(
                'D',
                new Position(1, 2),
                0,
                Orientation.HORIZONTAL,
                PlayerType.HUMAN
        ));
    }

    @Test
    void negativeLength () {
        assertThrows(IllegalArgumentException.class, () -> new Vehicle(
                'E',
                new Position(1,1),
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
 }