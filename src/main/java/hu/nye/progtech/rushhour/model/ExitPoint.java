package hu.nye.progtech.rushhour.model;
import java.util.Objects;

public record ExitPoint(Position position, char carId) {
    public ExitPoint {
        Objects.requireNonNull(position, "Exit position cannot be null.");
    }
}
