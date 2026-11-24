package hu.nye.progtech.rushhour.ui;

import hu.nye.progtech.rushhour.exception.GameException;
import hu.nye.progtech.rushhour.model.PlayerScore;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ConsoleViewTest {
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    private ConsoleView viewWithInput(String input) {
        return new ConsoleView(
                new BufferedReader(new StringReader(input)),
                new PrintStream(output, true, StandardCharsets.UTF_8));
    }

    private String printed() {
        return output.toString(StandardCharsets.UTF_8);
    }

    @Test
    void readLinePrintsPromptAndReturnsLine() {
        ConsoleView view = viewWithInput("hello\n");

        String line = view.readLine("> ");

        assertEquals("hello", line);
        assertEquals("> ", printed());
    }

    @Test
    void emptyScoreTable() {
        viewWithInput("").showScores(List.of());

        assertTrue(printed().contains("No players yet."));
    }

    @Test
    void scoreTableIsNumbered() {
        viewWithInput("").showScores(List.of(new PlayerScore("Anna", 2), new PlayerScore("Bela", 0)));

        assertTrue(printed().contains("1. Anna - 2 win(s)"));
        assertTrue(printed().contains("2. Bela - 0 win(s)"));
    }

    @Test
    void readErrorThrowsGameException() {
        Reader broken = new Reader() {
            @Override
            public int read(char[] buffer, int offset, int length) throws IOException {
                throw new IOException("broken");
            }

            @Override
            public void close() {
            }
        };
        ConsoleView view = new ConsoleView(new BufferedReader(broken),
                new PrintStream(output, true, StandardCharsets.UTF_8));

        assertThrows(GameException.class, () -> view.readLine("> "));
    }
}