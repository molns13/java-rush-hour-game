package hu.nye.progtech.rushhour.controller;

import hu.nye.progtech.rushhour.exception.PersistenceException;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.PlayerScore;
import hu.nye.progtech.rushhour.persistence.LevelLoader;
import hu.nye.progtech.rushhour.persistence.LevelWriter;
import hu.nye.progtech.rushhour.persistence.ScoreRepository;
import hu.nye.progtech.rushhour.service.ComputerPlayer;
import hu.nye.progtech.rushhour.service.MoveExecutor;
import hu.nye.progtech.rushhour.ui.CommandParser;
import hu.nye.progtech.rushhour.ui.ConsoleView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class GameTest {
    private final LevelLoader loader = new LevelLoader();
    private ScoreRepository scores;
    private ByteArrayOutputStream output;

    @BeforeEach
    void setUp() {
        scores = mock(ScoreRepository.class);
        output = new ByteArrayOutputStream();
    }

    private String play(Board board, String input) {
        return play(board, input, scores);
    }

    private String play(Board board, String input, ScoreRepository repository) {
        ConsoleView view = new ConsoleView(
                new BufferedReader(new StringReader(input)),
                new PrintStream(output, true, StandardCharsets.UTF_8));
        Game game = new Game(board, view, new CommandParser(), new MoveExecutor(),
                new ComputerPlayer(new Random(42)), repository, new LevelWriter());

        game.start();

        return output.toString(StandardCharsets.UTF_8);
    }

    @Test
    void humanWinsAndWinIsSaved() {
        // 1x4:  A A . .   exit A d1  ->  'A 3' kicsúsztatja az A-t
        Board board = loader.parse(List.of("1 4", "AA..", "exit A d1"));

        String text = play(board, "Peti\nA 3\n");

        assertTrue(text.contains("Congratulations Peti, you won!"));
        verify(scores).registerPlayer("Peti");
        verify(scores).addWin("Peti");
    }

    @Test
    void computerWinsWhenHumanPushesB() {
        // 1x4:  . . B B   exit B d1  ->  ha a humán kitolja a B-t, a gép nyer
        Board board = loader.parse(List.of("1 4", "..BB", "exit B d1"));

        String text = play(board, "Peti\nB 1\n");

        assertTrue(text.contains("The computer won."));
        verify(scores, never()).addWin("Peti");
    }

    @Test
    void computerMovesAfterHuman() {
        // 1x4:  A A . .   csak az A van a táblán -> a gép is az A-t mozgatja
        Board board = loader.parse(List.of("1 4", "AA.."));

        String text = play(board, "Peti\nA 1\nquit\n");

        assertTrue(text.contains("Computer moves: A"));
        assertTrue(text.contains("Game abandoned."));
    }

    @Test
    void invalidInputsShowErrors() {
        Board board = loader.parse(List.of("1 4", "AA.."));

        String text = play(board, "Peti\nxyz\nA 0\nZ 1\nA 5\nquit\n");

        assertTrue(text.contains("Error: Unknown command!"));
        assertTrue(text.contains("Error: Distance cannot be zero!"));
        assertTrue(text.contains("Error: Unknown vehicle ID!"));
        assertTrue(text.contains("Error: Move leaves the board!"));
        verify(scores, never()).addWin("Peti");
    }

    @Test
    void emptyNameAsksAgain() {
        Board board = loader.parse(List.of("1 4", "AA.."));

        String text = play(board, "\n   \nPeti\nquit\n");

        assertTrue(text.contains("Error: Name cannot be empty!"));
        verify(scores).registerPlayer("Peti");
    }

    @Test
    void endOfInputBeforeName() {
        Board board = loader.parse(List.of("1 4", "AA.."));

        String text = play(board, "");

        assertTrue(text.contains("Goodbye!"));
    }

    @Test
    void endOfInputDuringTurn() {
        Board board = loader.parse(List.of("1 4", "AA.."));

        String text = play(board, "Peti\n");

        assertTrue(text.contains("Game abandoned."));
    }

    @Test
    void helpAndScoresCommands() {
        when(scores.findAll()).thenReturn(List.of(new PlayerScore("Anna", 3)));
        Board board = loader.parse(List.of("1 4", "AA.."));

        String text = play(board, "Peti\nhelp\nscores\nquit\n");

        assertTrue(text.contains("Commands:"));
        assertTrue(text.contains("1. Anna - 3 win(s)"));
    }

    @Test
    void saveCommandWritesFile() throws IOException {
        Path file = Files.createTempFile("saved", ".txt");
        file.toFile().deleteOnExit();
        Board board = loader.parse(List.of("1 4", "AA.."));

        String text = play(board, "Peti\nsave " + file + "\nquit\n");

        assertTrue(text.contains("Game saved to"));
        assertEquals(board, loader.load(file));
    }

    @Test
    void saveErrorIsShown() throws IOException {
        Path directory = Files.createTempDirectory("dir");
        directory.toFile().deleteOnExit();
        Board board = loader.parse(List.of("1 4", "AA.."));

        String text = play(board, "Peti\nsave " + directory + "\nquit\n");

        assertTrue(text.contains("Error: Cannot write file"));
    }

    @Test
    void databaseErrorDoesNotStopGame() {
        ScoreRepository broken = new ScoreRepository() {
            @Override
            public void registerPlayer(String name) {
                throw new PersistenceException("Database is down!");
            }

            @Override
            public void addWin(String name) {
                throw new PersistenceException("Database is down!");
            }

            @Override
            public List<PlayerScore> findAll() {
                throw new PersistenceException("Database is down!");
            }
        };
        Board board = loader.parse(List.of("1 4", "AA..", "exit A d1"));

        String text = play(board, "Peti\nA 3\n", broken);

        assertTrue(text.contains("Error: Database is down!"));
        assertTrue(text.contains("Congratulations Peti, you won!"));
    }
}