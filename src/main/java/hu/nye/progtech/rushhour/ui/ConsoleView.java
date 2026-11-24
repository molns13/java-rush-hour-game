package hu.nye.progtech.rushhour.ui;

import hu.nye.progtech.rushhour.exception.GameException;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.PlayerScore;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.List;

public class ConsoleView {
    private final BufferedReader input;
    private final PrintStream output;
    private final BoardRenderer renderer;

    public ConsoleView(BufferedReader input, PrintStream output) {
        this(input, output, new BoardRenderer());
    }

    public ConsoleView(BufferedReader input, PrintStream output, BoardRenderer renderer) {
        this.input = input;
        this.output = output;
        this.renderer = renderer;
    }

    public String readLine(String prompt) {
        output.print(prompt);
        output.flush();
        try {
            return input.readLine();
        } catch (IOException e) {
            throw new GameException("Cannot read input!", e);
        }
    }

    public void showMessage(String message) {
        output.println(message);
    }

    public void showError(String message) {
        output.println("Error: " + message);
    }

    public void showBoard(Board board) {
        output.println();
        output.println(renderer.render(board));
        output.println();
    }

    public void showScores(List<PlayerScore> scores) {
        output.println("=== High scores ===");
        if (scores.isEmpty()) {
            output.println("No players yet.");
            return;
        }
        for (int i = 0; i < scores.size(); i++) {
            PlayerScore score = scores.get(i);
            output.println((i + 1) + ". " + score.playerName() + " - " + score.wins() + " win(s)");
        }
    }

    public void showHelp() {
        output.println("Commands:");
        output.println("  <car> <distance>  move a car, e.g. 'A 2' or 'C -1'");
        output.println("                    horizontal car: + right, - left");
        output.println("                    vertical car:   + down,  - up");
        output.println("  save <file>       save the current board to a text file");
        output.println("  scores            show the high score table");
        output.println("  help              show this help");
        output.println("  quit              leave the game");
    }
}