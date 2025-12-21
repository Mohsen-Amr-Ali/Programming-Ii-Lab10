package model.logic;

import model.data.Game;
import common.exceptions.InvalidGame;

public class Solver {

    /**
     * Solves a game with exactly 5 missing cells using brute-force permutations.
     * MUST NOT use 'synchronized'.
     */
    public int[] solve(Game game) throws InvalidGame {
        int[][] board = game.getBoard();
        PermutationIterator iterator = new PermutationIterator(board);
        Verifier verifier = new Verifier();

        // TODO: Backend Team - Implement Flyweight pattern here.
        // DO NOT clone the board for every check.
        // Insert values -> Check Verifier -> If valid return, else continue.

        while(iterator.hasNext()) {
            int[] combination = iterator.next();
            // apply combination temporarily...
            // if (verifier.isValid(board)) return combination;
        }

        throw new InvalidGame("No solution found.");
    }
}