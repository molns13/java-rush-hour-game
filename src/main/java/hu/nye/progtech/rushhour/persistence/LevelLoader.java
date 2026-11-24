package hu.nye.progtech.rushhour.persistence;

import hu.nye.progtech.rushhour.exception.LevelLoadException;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.ExitPoint;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class LevelLoader {
    private static final Logger LOGGER = LoggerFactory.getLogger(LevelLoader.class);
    private static final char EMPTY = '.';

    public static final List<String> DEFAULT_LEVEL = List.of(
            "6 12",
            "..C....D....",
            "..C.EE.D.F..",
            "AAC....D.F..",
            "...G..H...BB",
            "...G..HII...",
            "JJ.G....KKK.",
            "exit A l3",
            "exit B a4"
    );

    public Board loadOrDefault(Path path) {
        if (!Files.exists(path)) {
            LOGGER.warn("Level file {} not found, using the default level.", path);
            return defaultBoard();
        }

        try {
            Board board = load(path);
            LOGGER.info("Level loaded from {}.", path);
            return board;
        } catch (LevelLoadException e) {
            LOGGER.warn("Invalid level file {}: {} Using the default level.", path, e.getMessage());
            return defaultBoard();
        }
    }

    public Board defaultBoard() {
        return parse(DEFAULT_LEVEL);
    }

    public Board load(Path path) {
        try {
            return parse(Files.readAllLines(path, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new LevelLoadException("Cannot read level file: " + path, e);
        }
    }

    public Board parse(List<String> rawLines) {
        List<String> lines = new ArrayList<>();
        for (String rawLine : rawLines) {
            String line = rawLine.strip();
            if (!line.isEmpty() && !line.startsWith("#")) {
                lines.add(line);
            }
        }

        if (lines.isEmpty()) {
            throw new LevelLoadException("Level is empty!");
        }

        int[] size = parseSize(lines.get(0));
        int rows = size[0];
        int cols = size[1];

        if (lines.size() < rows + 1) {
            throw new LevelLoadException("Level must contain " + rows + " grid rows!");
        }

        Map<Character, List<Position>> cellsById = new TreeMap<>();
        for (int row = 0; row < rows; row++) {
            String gridLine = lines.get(row + 1);
            if (gridLine.length() != cols) {
                throw new LevelLoadException("Row " + (row + 1) + " must be " + cols + " characters long!");
            }

            for (int col = 0; col < cols; col++) {
                char symbol = gridLine.charAt(col);
                if (symbol == EMPTY) {
                    continue;
                }
                if (symbol < 'A' || symbol > 'Z') {
                    throw new LevelLoadException("Invalid character '" + symbol + "' in row " + (row + 1) + "!");
                }
                cellsById.computeIfAbsent(symbol, id -> new ArrayList<>()).add(new Position(row, col));
            }
        }

        List<Vehicle> vehicles = new ArrayList<>();
        for (Map.Entry<Character, List<Position>> entry : cellsById.entrySet()) {
            vehicles.add(toVehicle(entry.getKey(), entry.getValue()));
        }

        List<ExitPoint> exits = new ArrayList<>();
        for (int i = rows + 1; i < lines.size(); i++) {
            exits.add(parseExit(lines.get(i)));
        }

        try {
            return new Board(rows, cols, vehicles, exits);
        } catch (IllegalArgumentException e) {
            throw new LevelLoadException("Invalid level: " + e.getMessage(), e);
        }
    }

    private int[] parseSize(String line) {
        String[] parts = line.split("\\s+");
        if (parts.length != 2) {
            throw new LevelLoadException("First line must be '<rows> <cols>'!");
        }

        int rows;
        int cols;
        try {
            rows = Integer.parseInt(parts[0]);
            cols = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            throw new LevelLoadException("Board size must be numbers!", e);
        }

        if (rows <= 0 || cols <= 0 || cols > 26) {
            throw new LevelLoadException("Board size out of range: " + rows + "x" + cols);
        }
        return new int[]{rows, cols};
    }

    private Vehicle toVehicle(char id, List<Position> positions) {
        if (positions.size() < 2) {
            throw new LevelLoadException("Vehicle " + id + " must be at least 2 cells long!");
        }

        Position first = positions.get(0);
        boolean sameRow = true;
        boolean sameCol = true;
        for (Position position : positions) {
            if (position.row() != first.row()) {
                sameRow = false;
            }
            if (position.col() != first.col()) {
                sameCol = false;
            }
        }

        Orientation orientation;
        if (sameRow) {
            orientation = Orientation.HORIZONTAL;
        } else if (sameCol) {
            orientation = Orientation.VERTICAL;
        } else {
            throw new LevelLoadException("Vehicle " + id + " must be in one row or one column!");
        }

        Vehicle vehicle = new Vehicle(id, first, positions.size(), orientation, ownerOf(id));
        if (!vehicle.getCoveredPositions().equals(positions)) {
            throw new LevelLoadException("Vehicle " + id + " must be contiguous!");
        }
        return vehicle;
    }

    private PlayerType ownerOf(char id) {
        if (id == 'A') {
            return PlayerType.HUMAN;
        }
        if (id == 'B') {
            return PlayerType.COMPUTER;
        }
        return PlayerType.NEUTRAL;
    }

    private ExitPoint parseExit(String line) {
        String[] parts = line.split("\\s+");
        if (parts.length != 3 || !parts[0].equalsIgnoreCase("exit") || parts[1].length() != 1) {
            throw new LevelLoadException("Invalid exit line: '" + line + "' (expected e.g. 'exit A l3')");
        }

        try {
            return new ExitPoint(Position.fromDisplayCoordinate(parts[2]), parts[1].charAt(0));
        } catch (IllegalArgumentException e) {
            throw new LevelLoadException("Invalid exit line: '" + line + "'", e);
        }
    }
}