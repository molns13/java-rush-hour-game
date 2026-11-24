package hu.nye.progtech.rushhour.ui;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.ExitPoint;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BoardRenderer {
    private static final char EMPTY = '.';

    public String render(Board board) {
        int rows = board.getRows();
        int cols = board.getCols();
        int labelWidth = String.valueOf(rows).length();

        char[] leftMarks = new char[rows];
        char[] rightMarks = new char[rows];
        char[] topMarks = new char[cols];
        char[] bottomMarks = new char[cols];
        fillExitMarks(board, leftMarks, rightMarks, topMarks, bottomMarks);

        String prefix = " ".repeat(labelWidth + 3);
        List<String> lines = new ArrayList<>();

        StringBuilder header = new StringBuilder(prefix);
        for (int col = 0; col < cols; col++) {
            header.append(' ').append((char) ('a' + col));
        }
        lines.add(header.toString());

        addMarkLine(lines, prefix, topMarks);

        String border = " ".repeat(labelWidth + 2) + "+" + "-".repeat(cols * 2 + 1) + "+";
        lines.add(border);

        for (int row = 0; row < rows; row++) {
            StringBuilder line = new StringBuilder();
            line.append(String.format("%" + labelWidth + "d ", row + 1));
            line.append(leftMarks[row]).append('|');
            for (int col = 0; col < cols; col++) {
                line.append(' ').append(symbolAt(board, new Position(row, col)));
            }
            line.append(" |");
            if (rightMarks[row] != ' ') {
                line.append(rightMarks[row]);
            }
            lines.add(line.toString());
        }

        lines.add(border);
        addMarkLine(lines, prefix, bottomMarks);

        return String.join("\n", lines);
    }

    private char symbolAt(Board board, Position position) {
        Vehicle vehicle = board.getVehicleAt(position);
        if (vehicle == null) {
            return EMPTY;
        }
        return vehicle.getId();
    }

    private void fillExitMarks(Board board, char[] left, char[] right, char[] top, char[] bottom) {
        Arrays.fill(left, ' ');
        Arrays.fill(right, ' ');
        Arrays.fill(top, ' ');
        Arrays.fill(bottom, ' ');

        for (char vehicleId : board.getVehicleIds()) {
            ExitPoint exit = board.getExit(vehicleId);
            if (exit == null) {
                continue;
            }
            Vehicle vehicle = board.getVehicle(vehicleId);
            Position position = exit.position();

            if (vehicle.getOrientation().isHorizontal()) {
                if (position.col() == 0) {
                    left[position.row()] = '<';
                } else if (position.col() == board.getCols() - 1) {
                    right[position.row()] = '>';
                }
            } else {
                if (position.row() == 0) {
                    top[position.col()] = '^';
                } else if (position.row() == board.getRows() - 1) {
                    bottom[position.col()] = 'v';
                }
            }
        }
    }

    private void addMarkLine(List<String> lines, String prefix, char[] marks) {
        StringBuilder line = new StringBuilder(prefix);
        boolean hasMark = false;
        for (char mark : marks) {
            line.append(' ').append(mark);
            if (mark != ' ') {
                hasMark = true;
            }
        }
        if (hasMark) {
            lines.add(line.toString().stripTrailing());
        }
    }
}