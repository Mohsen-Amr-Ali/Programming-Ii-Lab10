package controller.impl;

import controller.api.DifficultyEnum;
import controller.api.Viewable;
import common.exceptions.*;
import model.data.Catalog;
import model.data.Game;
import model.logic.GameStorage;
import model.logic.RandomPairs;
import model.logic.Solver;
import model.logic.Verifier;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class GameDriver implements Viewable {
    private final GameStorage storage;
    private final Verifier verifier;
    private final Solver solver;
    private final RandomPairs rng;

    public GameDriver() {
        this.storage = new GameStorage();
        this.verifier = new Verifier();
        this.solver = new Solver();
        this.rng = new RandomPairs();
    }

    @Override
    public Catalog getCatalog() {
        boolean current = storage.hasUnfinishedGame();
        boolean allModes = storage.allModesExist();
        return new Catalog(current, allModes);
    }

    @Override
    public Game getGame(DifficultyEnum level) throws NotFoundException {
        try {
            // FIX: If a specific difficulty is requested (New Game), we must CLEAR the current game first.
            // GameStorage automatically prioritizes "current" if it exists, so we must remove it manually.
            // If level is null, it implies "Continue", so we skip deletion.
            if (level != null) {
                clearCurrentGame();
            }

            // Load the game (New or Current)
            Game game = storage.loadGame(level);

            if (game == null) {
                throw new NotFoundException("Game file not found.");
            }

            // Replay logs (if any exist for this game)
            applyLogsToGame(game);

            return game;
        } catch (IOException e) {
            throw new NotFoundException("IO Error loading game: " + e.getMessage());
        }
    }

    private void clearCurrentGame() {
        try {
            File currentDir = new File("storage/current");
            if (currentDir.exists()) {
                File[] files = currentDir.listFiles();
                if (files != null) {
                    for (File f : files) {
                        f.delete();
                    }
                }
            }
        } catch (Exception ignored) { }
    }

    private void applyLogsToGame(Game game) {
        Path logPath = Paths.get("storage/current/log.txt");
        if (!Files.exists(logPath)) return;

        try {
            List<String> lines = Files.readAllLines(logPath);
            int[][] board = game.getBoard();

            for (String line : lines) {
                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    try {
                        int x = Integer.parseInt(parts[0]);
                        int y = Integer.parseInt(parts[1]);
                        int val = Integer.parseInt(parts[2]);
                        board[x][y] = val;
                    } catch (NumberFormatException ignored) {}
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void driveGames(Game sourceGame) throws SolutionInvalidException {
        String status = verifier.verify(sourceGame);
        if (!status.equals("valid")) {
            throw new SolutionInvalidException("Source game is " + status);
        }

        try {
            saveVariant(sourceGame, 10, DifficultyEnum.EASY);
            saveVariant(sourceGame, 20, DifficultyEnum.MEDIUM);
            saveVariant(sourceGame, 25, DifficultyEnum.HARD);
        } catch (IOException e) {
            throw new SolutionInvalidException("Failed to save generated games: " + e.getMessage());
        }
    }

    private void saveVariant(Game source, int removeCount, DifficultyEnum level) throws IOException {
        int[][] board = deepCopyBoard(source.getBoard());
        List<int[]> pairs = rng.generateDistinctPairs(removeCount);

        for (int[] p : pairs) {
            board[p[0]][p[1]] = 0;
        }

        boolean[][] isFixed = new boolean[9][9];
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (board[r][c] != 0) isFixed[r][c] = true;
            }
        }

        Game variant = new Game(board, isFixed);
        storage.saveGame(variant, level);
    }

    @Override
    public String verifyGame(Game game) {
        return verifier.verify(game);
    }

    @Override
    public int[] solveGame(Game game) throws InvalidGame {
        return solver.solve(game);
    }

    @Override
    public void logUserAction(String userAction) throws IOException {
        storage.logAction(userAction);
    }

    @Override
    public void undo() throws IOException {
        storage.removeLastLogLine();
        // Board refresh is handled by GameAdapter calling getGame(null)
    }

    private int[][] deepCopyBoard(int[][] original) {
        int[][] copy = new int[9][9];
        for (int i = 0; i < 9; i++) {
            System.arraycopy(original[i], 0, copy[i], 0, 9);
        }
        return copy;
    }
}