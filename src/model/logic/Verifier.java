package model.logic;

import model.data.Game;

public class Verifier {

    /**
     * Verifies the game state.
     * Returns:
     * - "valid" if the board is full and correct.
     * - "incomplete" if the board has zeros but no conflicts so far.
     * - "invalid <coords>" if there are conflicts.
     */
    public String verify(Game game) {
        int[][] board = game.getBoard();

        // TODO: Backend Team - Implement the Sudoku validation logic.
        // Check rows, cols, and 3x3 subgrids.
        // Remember to return specific string formats as per PDF Page 7.

        return "incomplete"; // Placeholder
    }

    /**
     * Fast boolean check for the solver/generator.
     */
    public boolean isValid(int[][] board) {
        // Used by the Flyweight Solver to check permutations quickly.
        return true; // Placeholder
    }
}