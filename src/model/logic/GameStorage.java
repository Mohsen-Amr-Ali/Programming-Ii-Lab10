package model.logic;

import model.data.Game;
import controller.api.DifficultyEnum;
import java.io.*;
import java.nio.file.*;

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

    public Game loadGame(DifficultyEnum level) throws IOException {
        // TODO: Backend Team - Implement logic to pick a file from the correct folder,
        // read it into a Game object, and move/copy it to DIR_CURRENT if needed.
        return null; // Placeholder
    }

    public void saveGame(Game game, DifficultyEnum level) throws IOException {
        // TODO: Backend Team - Implement logic to save a generated game to the specific folder.
    }

    public void logAction(String actionLine) throws IOException {
        // Append to LOG_FILE in DIR_CURRENT
        Files.write(Paths.get(LOG_FILE), (actionLine + System.lineSeparator()).getBytes(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}