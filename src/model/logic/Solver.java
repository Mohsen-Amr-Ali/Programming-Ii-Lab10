package model.logic;

import model.data.Game;
import common.exceptions.InvalidGame;
import java.util.ArrayList;
import java.util.List;

public class Solver {

    /**
     * Solves a game with exactly 5 missing cells using brute-force permutations.
     * MUST NOT use 'synchronized'.
     */
    public int[] solve(Game game) throws InvalidGame {
        int[][] board = game.getBoard();

        // 1. Identify the missing cells to map the iterator's values to the board
        List<int[]> emptyIndices = new ArrayList<>();
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (board[r][c] == 0) {
                    emptyIndices.add(new int[]{r, c});
                }
            }
        }

        // Constraint: The solver is bounded to cases where there are exactly 5 remaining empty cells
        if (emptyIndices.size() != 5) {
            throw new InvalidGame("Solver is restricted to exactly 5 empty cells. Current empty: " + emptyIndices.size());
        }

        // 2. Initialize Iterator and Verifier
        // We pass the board to the provided PermutationIterator as per its signature.
        PermutationIterator iterator = new PermutationIterator(board);
        Verifier verifier = new Verifier();

        // 3. Flyweight Loop
        // We modify the board in-place to avoid excessive memory usage from cloning.
        while (iterator.hasNext()) {
            int[] combination = iterator.next();

            // Apply the combination to the board temporarily
            for (int i = 0; i < 5; i++) {
                int[] pos = emptyIndices.get(i);
                board[pos[0]][pos[1]] = combination[i];
            }

            // Verify if the board is valid
            if (verifier.isValid(board)) {
                // Solution found. We stop and return the winning combination.
                // The board is left in the solved state (filled), which matches the requirement
                // to return the solution array.
                return combination;
            }
        }

        // If no solution is found, revert the changes to ensure the board remains consistent
        for (int[] pos : emptyIndices) {
            board[pos[0]][pos[1]] = 0;
        }

        throw new InvalidGame("No valid solution found for this board configuration.");
    }
}