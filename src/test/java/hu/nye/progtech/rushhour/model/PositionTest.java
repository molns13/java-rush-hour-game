package hu.nye.progtech.rushhour.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PositionTest {
    @Test
    void toDisplayCoordinate() {
        assertEquals("a1", new Position(0, 0).toDisplayCoordinate());
        assertEquals("l3", new Position(2, 11).toDisplayCoordinate());
    }

    @Test
    void fromDisplayCoordinate() {
        assertEquals(new Position(0, 0), Position.fromDisplayCoordinate("a1"));
        assertEquals(new Position(2, 11), Position.fromDisplayCoordinate("L3"));
        assertEquals(new Position(9, 1), Position.fromDisplayCoordinate("b10"));
    }

    @Test
    void roundTrip() {
        Position position = new Position(4, 7);

        assertEquals(position, Position.fromDisplayCoordinate(position.toDisplayCoordinate()));
    }

    @Test
    void invalidCoordinateThrows() {
        assertThrows(IllegalArgumentException.class, () -> Position.fromDisplayCoordinate(null));
        assertThrows(IllegalArgumentException.class, () -> Position.fromDisplayCoordinate("a"));
        assertThrows(IllegalArgumentException.class, () -> Position.fromDisplayCoordinate("1a"));
        assertThrows(IllegalArgumentException.class, () -> Position.fromDisplayCoordinate("ax"));
        assertThrows(IllegalArgumentException.class, () -> Position.fromDisplayCoordinate("a0"));
    }
}