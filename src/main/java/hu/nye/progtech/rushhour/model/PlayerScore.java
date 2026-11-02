package hu.nye.progtech.rushhour.model;
import java.util.Objects;

public record PlayerScore(String playerName, int wins) {
    public PlayerScore {
        Objects.requireNonNull(playerName, "PlayerName cannot be null.");
        if (wins < 0) {
            throw new IllegalArgumentException("Wins cannot be negative.");
        }
    }
}
