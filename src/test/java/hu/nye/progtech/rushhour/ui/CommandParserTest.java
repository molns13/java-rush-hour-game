package hu.nye.progtech.rushhour.ui;

import hu.nye.progtech.rushhour.exception.InvalidCommandException;
import hu.nye.progtech.rushhour.model.Move;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CommandParserTest {
    private final CommandParser parser = new CommandParser();

    @Test
    void parsesMove() {
        Command command = parser.parse("A 2");

        assertEquals(CommandType.MOVE, command.type());
        assertEquals(new Move('A', 2), command.move());
    }

    @Test
    void parsesNegativeMoveLowercase() {
        Command command = parser.parse("  b   -3 ");

        assertEquals(new Move('B', -3), command.move());
    }

    @Test
    void parsesPlusSign() {
        assertEquals(new Move('C', 1), parser.parse("C +1").move());
    }

    @Test
    void parsesSave() {
        Command command = parser.parse("save state.txt");

        assertEquals(CommandType.SAVE, command.type());
        assertEquals("state.txt", command.argument());
    }

    @Test
    void parsesKeywords() {
        assertEquals(CommandType.QUIT, parser.parse("quit").type());
        assertEquals(CommandType.QUIT, parser.parse("EXIT").type());
        assertEquals(CommandType.HELP, parser.parse("help").type());
        assertEquals(CommandType.SCORES, parser.parse("Scores").type());
    }

    @Test
    void emptyThrows() {
        assertThrows(InvalidCommandException.class, () -> parser.parse("   "));
        assertThrows(InvalidCommandException.class, () -> parser.parse(null));
    }

    @Test
    void notNumberThrows() {
        assertThrows(InvalidCommandException.class, () -> parser.parse("A abc"));
    }

    @Test
    void zeroThrows() {
        assertThrows(InvalidCommandException.class, () -> parser.parse("A 0"));
    }

    @Test
    void unknownThrows() {
        assertThrows(InvalidCommandException.class, () -> parser.parse("jump"));
        assertThrows(InvalidCommandException.class, () -> parser.parse("A 1 2"));
    }

    @Test
    void saveWithoutFileThrows() {
        assertThrows(InvalidCommandException.class, () -> parser.parse("save"));
    }
}