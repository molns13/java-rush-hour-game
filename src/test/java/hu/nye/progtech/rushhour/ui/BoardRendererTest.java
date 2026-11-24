package hu.nye.progtech.rushhour.ui;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.ExitPoint;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BoardRendererTest {
    private final BoardRenderer renderer = new BoardRenderer();

    @Test
    void rendersEmptyBoard() {
        Board board = new Board(2, 3);

        String expected = String.join("\n",
                "     a b c",
                "   +-------+",
                "1  | . . . |",
                "2  | . . . |",
                "   +-------+");

        assertEquals(expected, renderer.render(board));
    }

    @Test
    void rendersVehiclesAndExits() {
        // A: vízszintes, kijárat jobbra a 2. sorban  -> '>'
        // B: függőleges, kijárat lefelé a d oszlopban -> 'v'
        Vehicle a = new Vehicle('A', new Position(1, 0), 2, Orientation.HORIZONTAL, PlayerType.HUMAN);
        Vehicle b = new Vehicle('B', new Position(0, 3), 2, Orientation.VERTICAL, PlayerType.COMPUTER);
        Board board = new Board(3, 4, List.of(a, b), List.of(
                new ExitPoint(new Position(1, 3), 'A'),
                new ExitPoint(new Position(2, 3), 'B')));

        String expected = String.join("\n",
                "     a b c d",
                "   +---------+",
                "1  | . . . B |",
                "2  | A A . B |>",
                "3  | . . . . |",
                "   +---------+",
                "           v",
                "Exits: A > d2 (you), B v d3 (computer)");

        assertEquals(expected, renderer.render(board));
    }

    @Test
    void rendersLeftAndTopExits() {
        // B: vízszintes, kijárat balra -> '<' ; C: függőleges, kijárat felfelé -> '^'
        Vehicle b = new Vehicle('B', new Position(1, 1), 2, Orientation.HORIZONTAL, PlayerType.COMPUTER);
        Vehicle c = new Vehicle('C', new Position(1, 3), 2, Orientation.VERTICAL, PlayerType.NEUTRAL);
        Board board = new Board(3, 4, List.of(b, c), List.of(
                new ExitPoint(new Position(1, 0), 'B'),
                new ExitPoint(new Position(0, 3), 'C')));

        String expected = String.join("\n",
                "     a b c d",
                "           ^",
                "   +---------+",
                "1  | . . . . |",
                "2 <| . B B C |",
                "3  | . . . C |",
                "   +---------+",
                "Exits: B < a2 (computer), C ^ d1");

        assertEquals(expected, renderer.render(board));
    }

    @Test
    void wideRowLabels() {
        Board board = new Board(10, 1);

        String[] lines = renderer.render(board).split("\n");

        assertEquals("      a", lines[0]);
        assertEquals(" 1  | . |", lines[2]);
        assertEquals("10  | . |", lines[11]);
    }
}