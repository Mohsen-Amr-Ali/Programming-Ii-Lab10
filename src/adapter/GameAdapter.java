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
        return new boolean[]{ cat.isCurrent(), cat.isAllModesExist() };
    }

    @Override
    public int[][] getGame(char level) throws NotFoundException {
        // FIX: Handle 'c' for Continue by passing null
        DifficultyEnum diff = switch (Character.toLowerCase(level)) {
            case 'e' -> DifficultyEnum.EASY;
            case 'm' -> DifficultyEnum.MEDIUM;
            case 'h' -> DifficultyEnum.HARD;
            case 'c' -> null; // Special signal for "Current Game"
            default -> throw new IllegalArgumentException("Invalid difficulty char: " + level);
        };

        Game game = controller.getGame(diff);

        if (observer != null) {
            observer.updateBoard(game.getBoard(), game.getIsFixed());
        }

        return game.getBoard();
    }

    @Override
    public void driveGames(String sourcePath) throws SolutionInvalidException {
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
        Game tempGame = new Game(board);
        String result = controller.verifyGame(tempGame);

        boolean[][] status = new boolean[9][9];
        for(int i=0; i<9; i++) for(int j=0; j<9; j++) status[i][j] = true;

        if (result != null && result.startsWith("invalid")) {
            String coordsPart = result.substring(7).trim();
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
                                status[r][c] = false;
                            }
                        } catch (NumberFormatException ignored) {}
                    }
                }
            }
        }
        return status;
    }

    @Override
    public int[][] solveGame(int[][] board) throws InvalidGame {
        Game tempGame = new Game(board);
        int[] solution = controller.solveGame(tempGame);

        int[][] solvedBoard = new int[9][9];
        int solIndex = 0;

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                solvedBoard[i][j] = board[i][j];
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
        controller.logUserAction(action.toString());
    }

    private int[][] loadBoardFromFile(String path) throws IOException {
        int[][] board = new int[9][9];
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            int row = 0;
            while ((line = br.readLine()) != null && row < 9) {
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
        controller.undo();
        try {
            // RELOAD using null to signify "Continue/Refresh" so we don't wipe the game
            Game updatedGame = controller.getGame(null);

            if (observer != null) {
                observer.updateBoard(updatedGame.getBoard(), updatedGame.getIsFixed());
            }
        } catch (NotFoundException e) {
            throw new IOException("Failed to reload game after undo.");
        }
    }
}