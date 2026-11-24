package hu.nye.progtech.rushhour.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PlayerScoreTest {
    @Test
    void moreWinsComesFirst() {
        PlayerScore anna = new PlayerScore("Anna", 3);
        PlayerScore bela = new PlayerScore("Bela", 1);

        assertTrue(anna.compareTo(bela) < 0);
        assertTrue(bela.compareTo(anna) > 0);
    }

    @Test
    void sameWinsOrderedByName() {
        PlayerScore anna = new PlayerScore("Anna", 2);
        PlayerScore bela = new PlayerScore("Bela", 2);

        assertTrue(anna.compareTo(bela) < 0);
    }

    @Test
    void negativeWinsThrows() {
        assertThrows(IllegalArgumentException.class, () -> new PlayerScore("Anna", -1));
    }

    @Test
    void nullNameThrows() {
        assertThrows(NullPointerException.class, () -> new PlayerScore(null, 0));
    }
}