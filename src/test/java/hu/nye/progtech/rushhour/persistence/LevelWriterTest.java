package hu.nye.progtech.rushhour.persistence;

import hu.nye.progtech.rushhour.exception.PersistenceException;
import hu.nye.progtech.rushhour.model.Board;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class LevelWriterTest {
    private final LevelWriter writer = new LevelWriter();
    private final LevelLoader loader = new LevelLoader();

    @Test
    void toLinesWritesGridAndExits() {
        Board board = loader.parse(List.of("2 3", "AA.", ".BB", "exit A c1"));

        List<String> lines = writer.toLines(board);

        assertEquals(List.of("2 3", "AA.", ".BB", "exit A c1"), lines);
    }

    @Test
    void writtenFileLoadsBack() throws IOException {
        Path file = Files.createTempFile("state", ".txt");
        file.toFile().deleteOnExit();
        Board original = loader.defaultBoard();

        writer.write(original, file);
        Board loaded = loader.load(file);

        assertEquals(original, loaded);
    }

    @Test
    void unwritablePathThrows() throws IOException {
        Path directory = Files.createTempDirectory("dir");
        directory.toFile().deleteOnExit();

        assertThrows(PersistenceException.class, () -> writer.write(loader.defaultBoard(), directory));
    }
}