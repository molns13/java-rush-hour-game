package hu.nye.progtech.rushhour.persistence;

import hu.nye.progtech.rushhour.exception.PersistenceException;
import hu.nye.progtech.rushhour.model.PlayerScore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class JdbcScoreRepositoryTest {
    private String url;
    private JdbcScoreRepository repository;

    @BeforeEach
    void setUp() throws IOException {
        Path file = Files.createTempFile("scores", ".db");
        file.toFile().deleteOnExit();
        url = "jdbc:sqlite:" + file;
        repository = new JdbcScoreRepository(url);
    }

    @Test
    void emptyAtStart() {
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void newPlayerHasZeroWins() {
        repository.registerPlayer("Peti");

        assertEquals(List.of(new PlayerScore("Peti", 0)), repository.findAll());
    }

    @Test
    void addWinIncrements() {
        repository.registerPlayer("Peti");

        repository.addWin("Peti");
        repository.addWin("Peti");

        assertEquals(List.of(new PlayerScore("Peti", 2)), repository.findAll());
    }

    @Test
    void registerAgainKeepsWins() {
        repository.addWin("Peti");

        repository.registerPlayer("Peti");

        assertEquals(List.of(new PlayerScore("Peti", 1)), repository.findAll());
    }

    @Test
    void sortedByWinsThenName() {
        repository.registerPlayer("Cili");
        repository.addWin("Bela");
        repository.addWin("Anna");
        repository.addWin("Anna");

        List<PlayerScore> expected = List.of(
                new PlayerScore("Anna", 2),
                new PlayerScore("Bela", 1),
                new PlayerScore("Cili", 0)
        );

        assertEquals(expected, repository.findAll());
    }

    @Test
    void dataSurvivesNewInstance() {
        repository.addWin("Peti");

        JdbcScoreRepository reopened = new JdbcScoreRepository(url);

        assertEquals(List.of(new PlayerScore("Peti", 1)), reopened.findAll());
    }

    @Test
    void nameWithQuoteIsSafe() {
        repository.addWin("O'Brien");

        assertEquals(List.of(new PlayerScore("O'Brien", 1)), repository.findAll());
    }

    @Test
    void invalidDatabaseThrows() {
        assertThrows(PersistenceException.class,
                () -> new JdbcScoreRepository("jdbc:sqlite:/no/such/directory/scores.db"));
    }
}