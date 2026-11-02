package hu.nye.progtech.rushhour.model;

public record Position(int row, int col) {
    public Position translate(int dRow, int dCol) {
        return new Position(row + dRow, col + dCol);    // kiszámítja azeltolt koordinátákat
    }

    public String toDisplayCoordinate() {           // átalakítjuk a koordinátát, pl. a1, c6
        char columnLetter = (char) ('a' + col);
        int rowNumber = row + 1;
        return String.valueOf(columnLetter) + rowNumber;
    }
}
