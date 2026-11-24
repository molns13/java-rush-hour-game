package hu.nye.progtech.rushhour;

import hu.nye.progtech.rushhour.controller.Game;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.persistence.JdbcScoreRepository;
import hu.nye.progtech.rushhour.persistence.LevelLoader;
import hu.nye.progtech.rushhour.persistence.LevelWriter;
import hu.nye.progtech.rushhour.persistence.ScoreRepository;
import hu.nye.progtech.rushhour.service.ComputerPlayer;
import hu.nye.progtech.rushhour.service.MoveExecutor;
import hu.nye.progtech.rushhour.ui.CommandParser;
import hu.nye.progtech.rushhour.ui.ConsoleView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Random;

public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);
    private static final String DEFAULT_LEVEL_FILE = "level.txt";
    private static final String DATABASE_URL = "jdbc:sqlite:rushhour.db";

    public static void main(String[] args) {
        LOGGER.info("Rush Hour started.");

        Path levelPath = Path.of(args.length > 0 ? args[0] : DEFAULT_LEVEL_FILE);
        Board board = new LevelLoader().loadOrDefault(levelPath);

        ConsoleView view = new ConsoleView(
                new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)),
                System.out);
        ScoreRepository scores = new JdbcScoreRepository(DATABASE_URL);

        Game game = new Game(board, view, new CommandParser(), new MoveExecutor(),
                new ComputerPlayer(new Random()), scores, new LevelWriter());
        game.start();

        LOGGER.info("Rush Hour finished.");
    }
}