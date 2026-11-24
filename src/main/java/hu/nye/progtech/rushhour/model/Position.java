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

    public static Position fromDisplayCoordinate(String text) {
        if (text == null || text.length() < 2) {
            throw new IllegalArgumentException("Invalid coordinate: " + text);
        }

        char columnLetter = Character.toLowerCase(text.charAt(0));
        if (columnLetter < 'a' || columnLetter > 'z') {
            throw new IllegalArgumentException("Invalid coordinate: " + text);
        }

        int rowNumber;
        try {
            rowNumber = Integer.parseInt(text.substring(1));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid coordinate: " + text, e);
        }

        if (rowNumber < 1) {
            throw new IllegalArgumentException("Invalid coordinate: " + text);
        }

        return new Position(rowNumber - 1, columnLetter - 'a');
    }
}