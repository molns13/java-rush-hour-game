package hu.nye.progtech.rushhour.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MoveTest {
    @Test
    void storesVehicleAndDistance() {
        Move move = new Move('A', -2);

        assertEquals('A', move.vehicleId());
        assertEquals(-2, move.distance());
    }

    @Test
    void zeroDistanceThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Move('A', 0));
    }

    @Test
    void orientationChecks() {
        assertTrue(Orientation.HORIZONTAL.isHorizontal());
        assertFalse(Orientation.HORIZONTAL.isVertical());
        assertTrue(Orientation.VERTICAL.isVertical());
    }
}