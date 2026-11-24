package hu.nye.progtech.rushhour.model;

import java.util.Objects;
import java.util.List;
import java.util.ArrayList;

public final class Vehicle {
    private final char id;
    private final Position position;
    private final int length;
    private final Orientation orientation;
    private final PlayerType owner;

    public Vehicle(char id, Position position, int length, Orientation orientation, PlayerType owner) {
        if (length <= 0) {
            throw new IllegalArgumentException("Length must be positive.");
        }

        this.id = id;
        this.position = Objects.requireNonNull(position, "Position cannot be null.");
        this.length = length;
        this.orientation = Objects.requireNonNull(orientation, "Orientation cannot be null.");
        this.owner = Objects.requireNonNull(owner, "Owner cannot be null.");
    }

    //Getters
    public char getId() {
        return id;
    }

    public int getLength() {
        return length;
    }

    public Position getPosition() {
        return position;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    public PlayerType getOwner() {
        return owner;
    }

    public List<Position> getCoveredPositions() {
        List<Position> positions = new ArrayList<>();

        for (int i = 0; i < length; i++) {
            if (orientation.isHorizontal()) {
                positions.add(position.translate(0, i));
            } else {
                positions.add(position.translate(i, 0));
            }
        }

        return positions;
    }

    public Vehicle movedTo(Position newPosition) {
        Vehicle vehicle = new Vehicle(id, newPosition, length, orientation, owner);

        return vehicle;
    }

    public Vehicle movedBy(int distance) {
        Position newPosition;

        if (orientation.isHorizontal()) {
            newPosition = position.translate(0, distance);
        } else {
            newPosition = position.translate(distance, 0);
        }

        return movedTo(newPosition);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Vehicle other)) {
            return false;
        }
        return id == other.id
                && length == other.length
                && position.equals(other.position)
                && orientation == other.orientation
                && owner == other.owner;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, position, length, orientation, owner);
    }

    @Override
    public String toString() {
        return "Vehicle{id=" + id
                + ", position=" + position
                + ", length=" + length
                + ", orientation=" + orientation
                + ", owner=" + owner + "}";
    }
}