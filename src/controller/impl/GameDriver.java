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

import java.io.IOException;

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
            // Logic: Load from specific folder or "current" if unfinished exists
            // For now, delegate to storage
            Game game = storage.loadGame(level);
            if (game == null) throw new NotFoundException("Game not found for level: " + level);
            return game;
        } catch (IOException e) {
            throw new NotFoundException("Error loading game: " + e.getMessage());
        }
    }

    @Override
    public void driveGames(Game sourceGame) throws SolutionInvalidException {
        // 1. Verify source solution
        String status = verifier.verify(sourceGame);
        if (!status.equals("valid")) {
            throw new SolutionInvalidException("Source game is " + status);
        }

        // 2. Generate Easy (remove 10), Medium (20), Hard (25) using RandomPairs
        // 3. Save to storage

        // TODO: Backend Team - Implement the generation and save calls here.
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
        // TODO: Member B - Implement Undo Logic
        // 1. Remove last line from log
        // 2. Revert board state
        // 3. Notify Observer with new board
        System.out.println("Controller: Undo requested (Not yet implemented by Member B)");
    }
}