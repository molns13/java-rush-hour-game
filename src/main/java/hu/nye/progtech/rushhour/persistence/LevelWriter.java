package hu.nye.progtech.rushhour.persistence;

import hu.nye.progtech.rushhour.exception.PersistenceException;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.ExitPoint;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class LevelWriter {

    public void write(Board board, Path path) {
        try {
            Files.write(path, toLines(board), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenceException("Cannot write file: " + path, e);
        }
    }

    public List<String> toLines(Board board) {
        List<String> lines = new ArrayList<>();
        lines.add(board.getRows() + " " + board.getCols());

        for (int row = 0; row < board.getRows(); row++) {
            StringBuilder line = new StringBuilder();
            for (int col = 0; col < board.getCols(); col++) {
                Vehicle vehicle = board.getVehicleAt(new Position(row, col));
                if (vehicle == null) {
                    line.append('.');
                } else {
                    line.append(vehicle.getId());
                }
            }
            lines.add(line.toString());
        }

        for (char vehicleId : board.getVehicleIds()) {
            ExitPoint exit = board.getExit(vehicleId);
            if (exit != null) {
                lines.add("exit " + vehicleId + " " + exit.position().toDisplayCoordinate());
            }
        }
        return lines;
    }
}