package hu.nye.progtech.rushhour.persistence;

import hu.nye.progtech.rushhour.exception.LevelLoadException;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class LevelLoaderTest {
    private final LevelLoader loader = new LevelLoader();

    @Test
    void parsesSimpleLevel() {
        // 3x4:  A A . .    exit A d1
        //       . . . B
        //       C C . B
        Board board = loader.parse(List.of(
                "# comment line",
                "3 4",
                "AA..",
                "...B",
                "CC.B",
                "",
                "exit A d1"
        ));

        assertEquals(3, board.getRows());
        assertEquals(4, board.getCols());

        Vehicle a = board.getVehicle('A');
        assertEquals(new Position(0, 0), a.getPosition());
        assertEquals(2, a.getLength());
        assertEquals(Orientation.HORIZONTAL, a.getOrientation());
        assertEquals(PlayerType.HUMAN, a.getOwner());

        Vehicle b = board.getVehicle('B');
        assertEquals(new Position(1, 3), b.getPosition());
        assertEquals(Orientation.VERTICAL, b.getOrientation());
        assertEquals(PlayerType.COMPUTER, b.getOwner());

        assertEquals(PlayerType.NEUTRAL, board.getVehicle('C').getOwner());
        assertEquals(new Position(0, 3), board.getExit('A').position());
        assertNull(board.getExit('B'));
    }

    @Test
    void defaultBoardIsValid() {
        Board board = loader.defaultBoard();

        assertEquals(6, board.getRows());
        assertEquals(12, board.getCols());
        assertEquals(PlayerType.HUMAN, board.getVehicle('A').getOwner());
        assertEquals(PlayerType.COMPUTER, board.getVehicle('B').getOwner());
        assertEquals(new Position(2, 11), board.getExit('A').position());
        assertEquals(new Position(3, 0), board.getExit('B').position());
    }

    @Test
    void loadsFromFile() throws IOException {
        Path file = Files.createTempFile("level", ".txt");
        file.toFile().deleteOnExit();
        Files.write(file, List.of("2 3", "AA.", "...", "exit A c1"));

        Board board = loader.load(file);

        assertEquals(new Position(0, 0), board.getVehicle('A').getPosition());
    }

    @Test
    void missingFileUsesDefault() {
        Board board = loader.loadOrDefault(Path.of("no-such-level-file.txt"));

        assertEquals(loader.defaultBoard(), board);
    }

    @Test
    void invalidFileUsesDefault() throws IOException {
        Path file = Files.createTempFile("level", ".txt");
        file.toFile().deleteOnExit();
        Files.write(file, List.of("this is not a level"));

        Board board = loader.loadOrDefault(file);

        assertEquals(loader.defaultBoard(), board);
    }

    @Test
    void validFileIsUsed() throws IOException {
        Path file = Files.createTempFile("level", ".txt");
        file.toFile().deleteOnExit();
        Files.write(file, List.of("2 3", "AA.", "..."));

        Board board = loader.loadOrDefault(file);

        assertEquals(2, board.getRows());
    }

    @Test
    void unreadableFileThrows() {
        assertThrows(LevelLoadException.class, () -> loader.load(Path.of("no-such-level-file.txt")));
    }

    @Test
    void emptyLevelThrows() {
        assertThrows(LevelLoadException.class, () -> loader.parse(List.of("# only comment", "")));
    }

    @Test
    void badSizeThrows() {
        assertThrows(LevelLoadException.class, () -> loader.parse(List.of("3", "...")));
        assertThrows(LevelLoadException.class, () -> loader.parse(List.of("x y", "...")));
        assertThrows(LevelLoadException.class, () -> loader.parse(List.of("0 3")));
        assertThrows(LevelLoadException.class, () -> loader.parse(List.of("2 27")));
    }

    @Test
    void missingRowsThrows() {
        assertThrows(LevelLoadException.class, () -> loader.parse(List.of("3 3", "...")));
    }

    @Test
    void wrongRowLengthThrows() {
        assertThrows(LevelLoadException.class, () -> loader.parse(List.of("2 3", "....", "...")));
    }

    @Test
    void invalidCharacterThrows() {
        assertThrows(LevelLoadException.class, () -> loader.parse(List.of("1 3", "a.?")));
    }

    @Test
    void shortVehicleThrows() {
        assertThrows(LevelLoadException.class, () -> loader.parse(List.of("1 3", "C..")));
    }

    @Test
    void bentVehicleThrows() {
        assertThrows(LevelLoadException.class, () -> loader.parse(List.of("2 2", "CC", "C.")));
    }

    @Test
    void splitVehicleThrows() {
        assertThrows(LevelLoadException.class, () -> loader.parse(List.of("1 4", "C.C.")));
    }

    @Test
    void badExitLineThrows() {
        assertThrows(LevelLoadException.class, () -> loader.parse(List.of("1 3", "AA.", "exit A")));
        assertThrows(LevelLoadException.class, () -> loader.parse(List.of("1 3", "AA.", "door A c1")));
        assertThrows(LevelLoadException.class, () -> loader.parse(List.of("1 3", "AA.", "exit A zz")));
    }

    @Test
    void exitNotOnEdgeThrows() {
        assertThrows(LevelLoadException.class, () -> loader.parse(List.of("3 3", "AA.", "...", "...", "exit A b2")));
    }
}