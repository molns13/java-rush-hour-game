package hu.nye.progtech.rushhour.ui;

import hu.nye.progtech.rushhour.model.Move;

import java.util.Objects;

public record Command(CommandType type, Move move, String argument) {
    public Command {
        Objects.requireNonNull(type, "Command type cannot be null.");
    }

    public static Command of(CommandType type) {
        return new Command(type, null, null);
    }

    public static Command move(Move move) {
        return new Command(CommandType.MOVE, Objects.requireNonNull(move), null);
    }

    public static Command save(String path) {
        return new Command(CommandType.SAVE, null, Objects.requireNonNull(path));
    }
}