package hu.nye.progtech.rushhour.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class Board {
    private final int rows;
    private final int cols;
    private final Map<Position, Vehicle> cellPossession;


    public Board(int rows, int cols) {
        this(rows, cols, List.of());
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public boolean isInBounds(Position position) {
        return position.row() >= 0 && position.row() < rows
                && position.col() >= 0 && position.col() < cols;
    }

    private final Map<Character, Vehicle> vehicles;
    public Board(int rows, int cols, List<Vehicle> vehiclesList) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException();
        }

        this.rows = rows;
        this.cols = cols;

        Objects.requireNonNull(vehiclesList);

        Map<Character, Vehicle> vehiclesMap = new HashMap<>();

        Map<Position, Vehicle> possession = new HashMap<>();


        for (Vehicle vehicle : vehiclesList) {
            if (vehiclesMap.containsKey(vehicle.getId())) {
                throw new IllegalArgumentException("Vehicle already exists!");
            }

            for (Position position : vehicle.getCoveredPositions()) {
                if (!isInBounds(position)) {
                    throw new IllegalArgumentException("Vehicle is out of bounds!");
                }

                if (possession.containsKey(position)) {
                    throw new IllegalArgumentException("Vehicles overlap!");
                }

                possession.put(position, vehicle);
            }

            vehiclesMap.put(vehicle.getId(), vehicle);
        }

        this.vehicles = Map.copyOf(vehiclesMap);
        this.cellPossession = Map.copyOf(possession);
    }

    public Vehicle getVehicle(char id) {
        return vehicles.get(id);
    }

    public Vehicle getVehicleAt(Position position) {
        return cellPossession.get(position);
    }

    public boolean isCellEmpty(Position position) {
        if (isInBounds(position) && !cellPossession.containsKey(position)) {
            return true;
        }
        return false;
    }
}