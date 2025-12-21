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
import java.nio.file.StandardOpenOption;
import java.util.List;

public class GameDriver implements Viewable {
    private final GameStorage storage;
    private final Verifier verifier;
    private final Solver solver;
    private final RandomPairs rng;

    // Path to the log file as defined in GameStorage requirements
    private static final String LOG_PATH = "storage/current/log.txt";

    public GameDriver() {
        this.storage = new GameStorage();
        this.verifier = new Verifier();
        this.solver = new Solver();
        this.rng = new RandomPairs();
    }

    @Override
    public Catalog getCatalog() {
        // Check availability of games via Storage
        boolean current = storage.hasUnfinishedGame();
        boolean allModes = storage.allModesExist();
        return new Catalog(current, allModes);
    }

    @Override
    public Game getGame(DifficultyEnum level) throws NotFoundException {
        try {
            // Load the requested game from storage
            Game game = storage.loadGame(level);
            if (game == null) {
                throw new NotFoundException("Game file not found for difficulty: " + level);
            }
            return game;
        } catch (IOException e) {
            throw new NotFoundException("IO Error loading game: " + e.getMessage());
        }
    }

    @Override
    public void driveGames(Game sourceGame) throws SolutionInvalidException {
        // 1. Verify source solution
        // The driver must not assume that the source solution is valid
        String status = verifier.verify(sourceGame);

        // We expect a "valid" string for a complete, correct board.
        if (!status.equals("valid")) {
            throw new SolutionInvalidException("Source game is " + status);
        }

        // 2. Generate Difficulty Levels
        try {
            // Easy: remove 10 cells
            saveVariant(sourceGame, 10, DifficultyEnum.EASY);

            // Medium: remove 20 cells
            saveVariant(sourceGame, 20, DifficultyEnum.MEDIUM);

            // Hard: remove 25 cells
            saveVariant(sourceGame, 25, DifficultyEnum.HARD);

        } catch (IOException e) {
            throw new SolutionInvalidException("Failed to save generated games: " + e.getMessage());
        }
    }

    /**
     * Helper to create a variant of the source game and save it.
     */
    private void saveVariant(Game source, int removeCount, DifficultyEnum level) throws IOException {
        // Deep copy the board to avoid modifying the source for subsequent levels
        int[][] board = deepCopyBoard(source.getBoard());

        // Generate distinct random pairs for removal
        List<int[]> pairs = rng.generateDistinctPairs(removeCount);

        // Remove the cells (set to 0)
        for (int[] p : pairs) {
            board[p[0]][p[1]] = 0;
        }

        // Create Game object.
        // Logic: Cells that are NOT 0 are fixed (initial clues).
        boolean[][] isFixed = new boolean[9][9];
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (board[r][c] != 0) isFixed[r][c] = true;
            }
        }

        Game variant = new Game(board, isFixed);
        storage.saveGame(variant, level); // Save to specific folder
    }

    @Override
    public String verifyGame(Game game) {
        // Delegate verification to Verifier
        return verifier.verify(game);
    }

    @Override
    public int[] solveGame(Game game) throws InvalidGame {
        // Delegate solving to Solver logic
        return solver.solve(game);
    }

    @Override
    public void logUserAction(String userAction) throws IOException {
        storage.logAction(userAction);
    }

    @Override
    public void undo() throws IOException {
        File logFile = new File(LOG_PATH);
        if (!logFile.exists()) return;

        Path path = Paths.get(LOG_PATH);
        List<String> lines = Files.readAllLines(path);
        if (lines.isEmpty()) return;

        // 1. Remove the last line from the log file
        String lastEntry = lines.removeLast();

        // Rewrite the log file without the last action
        Files.write(path, lines, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE);

        // 2. Apply the inverse of that change to the board
        // Parse format: x,y,val,prev
        String[] parts = lastEntry.split(",");
        if (parts.length >= 4) {
            try {
                int x = Integer.parseInt(parts[0]);
                int y = Integer.parseInt(parts[1]);
                int prev = Integer.parseInt(parts[3]); // We need 'prev' to revert

                // We need to load the CURRENT game, apply the fix, and save it back.
                // We use null to indicate the "current" game folder/state in this context.
                Game currentGame = storage.loadGame(null);

                if (currentGame != null) {
                    currentGame.getBoard()[x][y] = prev;
                    storage.saveGame(currentGame, null); // Save updated state back to 'current'
                }
            } catch (NumberFormatException e) {
                // Ignore malformed log lines
            }
        }
    }

    private int[][] deepCopyBoard(int[][] original) {
        int[][] copy = new int[9][9];
        for (int i = 0; i < 9; i++) {
            System.arraycopy(original[i], 0, copy[i], 0, 9);
        }
        return copy;
    }
}