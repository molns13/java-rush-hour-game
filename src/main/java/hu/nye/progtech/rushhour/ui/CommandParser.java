package hu.nye.progtech.rushhour.ui;

import hu.nye.progtech.rushhour.exception.InvalidCommandException;
import hu.nye.progtech.rushhour.model.Move;

public class CommandParser {

    public Command parse(String line) {
        if (line == null || line.isBlank()) {
            throw new InvalidCommandException("Empty command! Type 'help' for the list of commands.");
        }

        String[] parts = line.trim().split("\\s+");
        String keyword = parts[0].toLowerCase();

        switch (keyword) {
            case "quit", "exit" -> {
                return Command.of(CommandType.QUIT);
            }
            case "help" -> {
                return Command.of(CommandType.HELP);
            }
            case "scores" -> {
                return Command.of(CommandType.SCORES);
            }
            case "save" -> {
                if (parts.length != 2) {
                    throw new InvalidCommandException("Usage: save <file>");
                }
                return Command.save(parts[1]);
            }
            default -> {
                return parseMove(parts);
            }
        }
    }

    private Command parseMove(String[] parts) {
        if (parts.length != 2 || parts[0].length() != 1) {
            throw new InvalidCommandException("Unknown command! Type 'help' for the list of commands.");
        }

        char vehicleId = Character.toUpperCase(parts[0].charAt(0));

        int distance;
        try {
            distance = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            throw new InvalidCommandException("Distance must be a whole number, e.g. 'A 2' or 'A -1'.");
        }

        if (distance == 0) {
            throw new InvalidCommandException("Distance cannot be zero!");
        }

        return Command.move(new Move(vehicleId, distance));
    }
}