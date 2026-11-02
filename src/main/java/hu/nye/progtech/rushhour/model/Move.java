package hu.nye.progtech.rushhour.model;

public record Move(char vehicleId, int distance) {
    public Move {
        if (distance == 0) {
            throw new IllegalArgumentException("Move distance cannot be zero.");
        }
    }
}
