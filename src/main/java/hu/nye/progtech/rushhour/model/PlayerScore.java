package hu.nye.progtech.rushhour.model;

import java.util.Objects;

public record PlayerScore(String playerName, int wins)
        implements Comparable<PlayerScore> {
    public PlayerScore {
        Objects.requireNonNull(playerName, "PlayerName cannot be null.");
        if (wins < 0) {
            throw new IllegalArgumentException("Wins cannot be negative.");
        }
    }
    @Override
    public int compareTo(PlayerScore other) {               // sorrend beállítása score szerint
        int result = Integer.compare(other.wins(), this.wins());

        if (result != 0) {
            return result;
        }

        return this.playerName().compareTo(other.playerName());
    }

}
