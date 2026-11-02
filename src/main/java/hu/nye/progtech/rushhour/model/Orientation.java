package hu.nye.progtech.rushhour.model;

public enum Orientation {
    HORIZONTAL,
    VERTICAL;

    public boolean isHorizontal() {
        return this == HORIZONTAL;
    }
    public boolean isVertical() {
        return this == VERTICAL;
    }
}
