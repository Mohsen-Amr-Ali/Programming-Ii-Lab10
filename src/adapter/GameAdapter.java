package adapter;

import common.exceptions.InvalidGame;
import common.exceptions.NotFoundException;
import common.exceptions.SolutionInvalidException;
import controller.api.DifficultyEnum;
import controller.api.Viewable;
import model.data.Catalog;
import model.data.Game;
import view.api.Controllable;
import view.api.GameObserver;
import view.api.UserAction;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class GameAdapter implements Controllable {
    private final Viewable controller;
    private GameObserver observer;

    public GameAdapter(Viewable controller) {
        this.controller = controller;
    }

    @Override
    public void setObserver(GameObserver observer) {
        this.observer = observer;
    }

    @Override
    public boolean[] getCatalog() {
        Catalog cat = controller.getCatalog();
        // Index 0: Has Unfinished Game?
        // Index 1: All modes (easy, med, hard) exist?
        return new boolean[]{ cat.isCurrent(), cat.isAllModesExist() };
    }

    @Override
    public int[][] getGame(char level) throws NotFoundException {
        // 1. Map Frontend 'char' to Backend 'Enum'
        DifficultyEnum diff = switch (Character.toLowerCase(level)) {
            case 'e' -> DifficultyEnum.EASY;
            case 'm' -> DifficultyEnum.MEDIUM;
            case 'h' -> DifficultyEnum.HARD;
            default -> throw new IllegalArgumentException("Invalid difficulty char: " + level);
        };

        // 2. Fetch Object from Controller
        Game game = controller.getGame(diff);

        // 3. Side-channel: Notify Observer about metadata (Fixed Cells)
        // This is crucial because the return type is only int[][]
        if (observer != null) {
            observer.updateBoard(game.getBoard(), game.getIsFixed());
        }

        // 4. Return primitives to View
        return game.getBoard();
    }

    @Override
    public void driveGames(String sourcePath) throws SolutionInvalidException {
        // The View sends a Path, but Controller expects a Game object.
        // We must load the file here temporarily to create the wrapper.
        try {
            int[][] tempBoard = loadBoardFromFile(sourcePath);
            Game sourceGame = new Game(tempBoard);
            controller.driveGames(sourceGame);
        } catch (IOException e) {
            throw new SolutionInvalidException("Could not read file at: " + sourcePath);
        }
    }

    @Override
    public boolean[][] verifyGame(int[][] board) {
        // 1. Wrap primitive board in Game object
        Game tempGame = new Game(board);

        // 2. Get verification string from Controller (e.g., "invalid 1,2 5,5")
        String result = controller.verifyGame(tempGame);

        // 3. Parse result into boolean mask (true = valid, false = error)
        boolean[][] status = new boolean[9][9];
        // Initialize all as valid
        for(int i=0; i<9; i++) for(int j=0; j<9; j++) status[i][j] = true;

        if (result != null && result.startsWith("invalid")) {
            // Parse "invalid r,c r,c"
            String coordsPart = result.substring(7).trim(); // Remove "invalid"
            if (!coordsPart.isEmpty()) {
                String[] pairs = coordsPart.split(" ");
                for (String p : pairs) {
                    if(p.isEmpty()) continue;
                    String[] xy = p.split(",");
                    if (xy.length == 2) {
                        try {
                            int r = Integer.parseInt(xy[0]);
                            int c = Integer.parseInt(xy[1]);
                            if(r >=0 && r<9 && c>=0 && c<9) {
                                status[r][c] = false; // Mark as invalid
                            }
                        } catch (NumberFormatException ignored) {}
                    }
                }
            }
        }

        // Note: We treat "incomplete" as valid (true) in the mask,
        // as the PDF implies we only flag conflicts (duplicates).
        return status;
    }

    @Override
    public int[][] solveGame(int[][] board) throws InvalidGame {
        // 1. Wrap
        Game tempGame = new Game(board);

        // 2. Solve (Returns the 5 missing numbers usually)
        int[] solution = controller.solveGame(tempGame);

        // 3. Merge solution into board
        // Logic: Find 0s in original board and fill them with solution array values in order
        // NOTE: This assumes 'solution' contains just the missing numbers in order of appearance (row-major)
        int[][] solvedBoard = new int[9][9];
        int solIndex = 0;

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                solvedBoard[i][j] = board[i][j]; // Copy original
                if (solvedBoard[i][j] == 0) {
                    if (solIndex < solution.length) {
                        solvedBoard[i][j] = solution[solIndex++];
                    }
                }
            }
        }

        return solvedBoard;
    }

    @Override
    public void logUserAction(UserAction action) throws IOException {
        // Convert Object to CSV String
        controller.logUserAction(action.toString());
    }

    /**
     * Helper to parse a simple Sudoku file (9 lines of space/comma separated numbers)
     */
    private int[][] loadBoardFromFile(String path) throws IOException {
        int[][] board = new int[9][9];
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            int row = 0;
            while ((line = br.readLine()) != null && row < 9) {
                // Split by comma or whitespace
                String[] parts = line.trim().split("[,\\s]+");
                if (parts.length >= 9) {
                    for (int col = 0; col < 9; col++) {
                        board[row][col] = Integer.parseInt(parts[col]);
                    }
                    row++;
                }
            }
        } catch (NumberFormatException e) {
            throw new IOException("File format invalid. Expected integers.");
        }
        return board;
    }

    @Override
    public void undo() throws IOException {
        // Delegate to Controller
        controller.undo();

        // After undoing, the board state in the backend has changed.
        // We must fetch the updated game to refresh the View.
        // We can reuse the "current" game logic or rely on the Observer.
        // Ideally, the Controller's undo() should trigger the Observer update.
        // If not, we might need to manually fetch, but let's assume Controller notifies.
    }
}