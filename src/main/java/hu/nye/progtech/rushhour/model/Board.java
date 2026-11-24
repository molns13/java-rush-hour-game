package hu.nye.progtech.rushhour.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class Board {
    private final int rows;
    private final int cols;
    private final Map<Position, Vehicle> cellPossession;
    private final Map<Character, ExitPoint> exits;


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

    public Board(int rows, int cols, List<Vehicle> vehiclesList, List<ExitPoint> exitsList) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException();
        }

        this.rows = rows;
        this.cols = cols;

        Objects.requireNonNull(vehiclesList);
        Objects.requireNonNull(exitsList);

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

        Map<Character, ExitPoint> exitsMap = new HashMap<>();

        for (ExitPoint exitPoint : exitsList) {
            if (exitsMap.containsKey(exitPoint.carId())) {
                throw new IllegalArgumentException("Exits already exists!");
            }

            Position position = exitPoint.position();

            if (!isInBounds(position)) {
                throw new IllegalArgumentException("Exit is  out of bounds!");
            }

            boolean onEdge = position.row() == 0
                    || position.row() == rows - 1
                    || position.col() == 0
                    || position.col() == cols - 1;

            if (!onEdge) {
                throw new IllegalArgumentException("Exit must be on the board edge.");
            }

            exitsMap.put(exitPoint.carId(), exitPoint);
        }

        this.exits = Map.copyOf(exitsMap);
    }

    public Board(int rows, int cols, List<Vehicle> vehiclesList) {
        this(rows, cols, vehiclesList, List.of());
    }

    public Vehicle getVehicle(char id) {
        return vehicles.get(id);
    }

    public List<Character> getVehicleIds() {
        List<Character> ids = new ArrayList<>(vehicles.keySet());
        Collections.sort(ids);
        return List.copyOf(ids);
    }

    public Vehicle getVehicleAt(Position position) {
        return cellPossession.get(position);
    }

    public ExitPoint getExit(char carId) {
        return exits.get(carId);
    }

    public boolean isCellEmpty(Position position) {
        if (isInBounds(position) && !cellPossession.containsKey(position)) {
            return true;
        }
        return false;
    }

    public Board withMovedVehicle(Vehicle movedVehicle) {
        if (!vehicles.containsKey(movedVehicle.getId())) {
            throw new IllegalArgumentException("Unknown vehicle ID!");
        }

        Map<Character, Vehicle> updatedVehicle = new HashMap<>(vehicles);
        updatedVehicle.put(movedVehicle.getId(), movedVehicle);

        return new Board(
                rows,
                cols,
                new ArrayList<>(updatedVehicle.values()),
                new ArrayList<>(exits.values())
        );
    }

    public Board withoutVehicle(char id) {
        if (!vehicles.containsKey(id)) {
            throw new IllegalArgumentException("Unknown vehicle ID!");
        }
        Map<Character, Vehicle> updatedVehicle = new HashMap<>(vehicles);
        updatedVehicle.remove(id);

        return new Board(
                rows,
                cols,
                new ArrayList<>(updatedVehicle.values()),
                new ArrayList<>(exits.values())
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Board other)) {
            return false;
        }
        return rows == other.rows
                && cols == other.cols
                && vehicles.equals(other.vehicles)
                && exits.equals(other.exits);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rows, cols, vehicles, exits);
    }

    @Override
    public String toString() {
        return "Board{rows=" + rows
                + ", cols=" + cols
                + ", vehicles=" + vehicles.values()
                + ", exits=" + exits.values() + "}";
    }
}