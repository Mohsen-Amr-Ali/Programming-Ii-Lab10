package model.logic;

import model.data.Game;
import controller.api.DifficultyEnum;
import java.io.*;
import java.nio.file.*;
import java.util.List;

public class GameStorage {
    private static final String ROOT_DIR = "storage";
    private static final String DIR_EASY = ROOT_DIR + "/easy";
    private static final String DIR_MEDIUM = ROOT_DIR + "/medium";
    private static final String DIR_HARD = ROOT_DIR + "/hard";
    private static final String DIR_CURRENT = ROOT_DIR + "/current";
    private static final String LOG_FILE = DIR_CURRENT + "/log.txt";

    public GameStorage() {
        // Ensure directories exist on initialization
        createDirectories();
    }

    private void createDirectories() {
        try {
            Files.createDirectories(Paths.get(DIR_EASY));
            Files.createDirectories(Paths.get(DIR_MEDIUM));
            Files.createDirectories(Paths.get(DIR_HARD));
            Files.createDirectories(Paths.get(DIR_CURRENT));
        } catch (IOException e) {
            e.printStackTrace(); // In a real app, log this
        }
    }

    /**
     * Checks if there is an unfinished game in the current folder.
     */
    public boolean hasUnfinishedGame() {
        File folder = new File(DIR_CURRENT);
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".txt") && !name.equals("log.txt"));
        return files != null && files.length > 0;
    }

    /**
     * Checks if there is at least one game available for every difficulty level.
     */
    public boolean allModesExist() {
        return hasGameIn(DIR_EASY) && hasGameIn(DIR_MEDIUM) && hasGameIn(DIR_HARD);
    }

    private boolean hasGameIn(String path) {
        File folder = new File(path);
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".txt"));
        return files != null && files.length > 0;
    }

    // loads a game, if unfinished game exists in DIR_CURRENT, it's prioritized
    // else, picks the first available game in the specified difficulty folder
    public Game loadGame(DifficultyEnum level) throws IOException {
        Path path;

        if (hasUnfinishedGame()) {
            path = findFirstTxt(DIR_CURRENT);
        }
        else {
            String dir = switch (level) {
                case EASY -> DIR_EASY;
                case MEDIUM -> DIR_MEDIUM;
                case HARD -> DIR_HARD;
            };
            path = findFirstTxt(dir);

            // if loading a new game, clear old logs and move it to current
            prepareCurrentFolder(path);
            path = findFirstTxt(DIR_CURRENT);
        }

        if (path == null) { return null; }
        return readGameFromFile(path);
    }

    public void saveGame(Game game, DifficultyEnum level) throws IOException {
        String dir = switch (level) {
            case EASY -> DIR_EASY;
            case MEDIUM -> DIR_MEDIUM;
            case HARD -> DIR_HARD;
        };
        String fileName = "game_" + System.currentTimeMillis() + ".txt";
        writeGameToFile(game, Paths.get(dir, fileName));
    }

    public void logAction(String actionLine) throws IOException {
        // append to LOG_FILE in DIR_CURRENT
        Files.write(Paths.get(LOG_FILE), (actionLine + System.lineSeparator()).getBytes(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public String removeLastLogLine() throws IOException {
        Path path = Paths.get(LOG_FILE);
        if (!Files.exists(path)) return null;

        List<String> lines = Files.readAllLines(path);
        if (lines.isEmpty()) return null;

        String lastLine = lines.remove(lines.size() - 1);
        Files.write(path, lines); // Truncate file [cite: 259]
        return lastLine;
    }

    // private helper methods //

    private Path findFirstTxt(String dir) throws IOException {
        try (var stream = Files.list(Paths.get(dir))) {
            return stream.filter(p -> p.toString().endsWith(".txt")
                            && !p.getFileName().toString().equals("log.txt"))
                    .findFirst()
                    .orElse(null);
        }
    }

    private void prepareCurrentFolder(Path source) throws IOException {
        // clear old files in "current" to maintain state
        try (var stream = Files.list(Paths.get(DIR_CURRENT))) {
            stream.forEach(p -> {
                try { Files.delete(p); } catch (IOException ignored) {}
            });
        }
        // copy the source puzzle to the "current" folder
        Files.copy(source, Paths.get(DIR_CURRENT, source.getFileName().toString()));
    }

    private Game readGameFromFile(Path path) throws IOException {
        int[][] board = new int[9][9];
        boolean[][] isFixed = new boolean[9][9];
        List<String> lines = Files.readAllLines(path);

        for (int i = 0; i < 9; i++) {
            String[] parts = lines.get(i).trim().split("\\s+");
            for (int j = 0; j < 9; j++) {
                board[i][j] = Integer.parseInt(parts[j]);
                // if the digit is not 0, it is a starting fixed cell
                if (board[i][j] != 0) isFixed[i][j] = true;
            }
        }
        return new Game(board, isFixed);
    }

    private void writeGameToFile(Game game, Path path) throws IOException {
        StringBuilder sb = new StringBuilder();
        int[][] b = game.getBoard();
        for (int[] row : b) {
            for (int j = 0; j < 9; j++) {
                sb.append(row[j]).append(j == 8 ? "" : " ");
            }
            sb.append(System.lineSeparator());
        }
        Files.write(path, sb.toString().getBytes());
    }
}