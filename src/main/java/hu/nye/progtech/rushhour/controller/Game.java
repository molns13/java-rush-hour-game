package hu.nye.progtech.rushhour.controller;

import hu.nye.progtech.rushhour.exception.GameException;
import hu.nye.progtech.rushhour.exception.PersistenceException;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.GameStatus;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.MoveResult;
import hu.nye.progtech.rushhour.persistence.LevelWriter;
import hu.nye.progtech.rushhour.persistence.ScoreRepository;
import hu.nye.progtech.rushhour.service.ComputerPlayer;
import hu.nye.progtech.rushhour.service.MoveExecutor;
import hu.nye.progtech.rushhour.ui.Command;
import hu.nye.progtech.rushhour.ui.CommandParser;
import hu.nye.progtech.rushhour.ui.ConsoleView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;

public class Game {
    private static final Logger LOGGER = LoggerFactory.getLogger(Game.class);

    private final ConsoleView view;
    private final CommandParser parser;
    private final MoveExecutor executor;
    private final ComputerPlayer computer;
    private final ScoreRepository scores;
    private final LevelWriter writer;

    private Board board;
    private GameStatus status = GameStatus.IN_PROGRESS;
    private String playerName;

    public Game(Board board, ConsoleView view, CommandParser parser, MoveExecutor executor,
                ComputerPlayer computer, ScoreRepository scores, LevelWriter writer) {
        this.board = board;
        this.view = view;
        this.parser = parser;
        this.executor = executor;
        this.computer = computer;
        this.scores = scores;
        this.writer = writer;
    }

    public void start() {
        view.showMessage("=== Rush Hour ===");

        playerName = askPlayerName();
        if (playerName == null) {
            view.showMessage("Goodbye!");
            return;
        }
        registerPlayer();
        view.showMessage("Hello " + playerName + "! Your car is A, the computer's car is B.");
        view.showMessage("Type 'help' for the list of commands.");

        while (status == GameStatus.IN_PROGRESS) {
            view.showBoard(board);

            if (!playHumanTurn()) {
                view.showMessage("Game abandoned. Goodbye!");
                return;
            }

            if (status == GameStatus.IN_PROGRESS) {
                playComputerTurn();
            }
        }

        finishGame();
    }

    private String askPlayerName() {
        while (true) {
            String line = view.readLine("Your name: ");
            if (line == null) {
                return null;
            }
            String name = line.strip();
            if (!name.isEmpty()) {
                return name;
            }
            view.showError("Name cannot be empty!");
        }
    }

    private boolean playHumanTurn() {
        while (true) {
            String line = view.readLine(playerName + "> ");
            if (line == null) {
                return false;
            }

            try {
                Command command = parser.parse(line);
                switch (command.type()) {
                    case HELP -> view.showHelp();
                    case SCORES -> showScores();
                    case SAVE -> saveGame(command.argument());
                    case QUIT -> {
                        return false;
                    }
                    case MOVE -> {
                        applyMove(command.move());
                        return true;
                    }
                }
            } catch (GameException e) {
                view.showError(e.getMessage());
            }
        }
    }

    private void playComputerTurn() {
        try {
            Move move = computer.chooseMove(board);
            view.showMessage("Computer moves: " + move.vehicleId() + " " + move.distance());
            applyMove(move);
        } catch (GameException e) {
            view.showMessage("The computer cannot move and passes.");
        }
    }

    private void applyMove(Move move) {
        MoveResult result = executor.execute(board, move);
        board = result.board();
        status = result.gameStatus();
        LOGGER.info("Move {} {} applied, status: {}", move.vehicleId(), move.distance(), status);
    }

    private void saveGame(String fileName) {
        try {
            writer.write(board, Path.of(fileName));
        } catch (InvalidPathException e) {
            throw new PersistenceException("Invalid file name: " + fileName, e);
        }
        view.showMessage("Game saved to " + fileName);
    }

    private void finishGame() {
        view.showBoard(board);
        if (status == GameStatus.HUMAN_WON) {
            view.showMessage("Congratulations " + playerName + ", you won!");
            recordWin();
        } else {
            view.showMessage("The computer won. Better luck next time!");
        }
        showScores();
    }

    private void registerPlayer() {
        try {
            scores.registerPlayer(playerName);
        } catch (PersistenceException e) {
            view.showError(e.getMessage());
        }
    }

    private void recordWin() {
        try {
            scores.addWin(playerName);
        } catch (PersistenceException e) {
            view.showError(e.getMessage());
        }
    }

    private void showScores() {
        try {
            view.showScores(scores.findAll());
        } catch (PersistenceException e) {
            view.showError(e.getMessage());
        }
    }
}