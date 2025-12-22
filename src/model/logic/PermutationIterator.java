package model.logic;

import java.util.Iterator;
import java.util.NoSuchElementException;

//terminology:
//"permutation" here refers to the 5-tuple of values (1-9) to fill the 5 missing cells
//"missingCoords" refers to the coordinates of the 5 missing cells in the Sudoku board
/**
 * PERMUTATION GENERATOR (Iterator Pattern)
 * ----------------------------------------
 * Purpose:
 * Generates every possible combination of numbers (1-9) for exactly 5 missing cells
 * [cite_start]to allow a brute-force solution[cite: 264, 265].
 *
 * Memory Optimization:
 * uses the Iterator pattern to generate combinations "on-the-fly" (lazy evaluation)
 * instead of pre-calculating and storing all ~60,000 permutations in a list, which
 * [cite_start]prevents excessive memory usage[cite: 274, 286].
 *
 * Logic:
 * Acts effectively as a 5-digit counter in Base-9 (incrementing from 11111 to 99999),
 * [cite_start]ensuring every possible configuration is tested exactly once[cite: 267].
 */

public class PermutationIterator implements Iterator<int[]> {
    private final int[][] missingCoords; // Stores [row, col] for the 5 missing spots
    private final int[] currentValues;   // Stores current permutation (e.g. [1, 1, 1, 1, 1])
    private boolean hasNext;

    public PermutationIterator(int[][] board) {
        this.missingCoords = new int[5][2]; // 5 missing cells with (row, col)
        this.currentValues = new int[5]; // Current permutation values
        this.hasNext = true;

        // 1. Identify the 5 missing cells
        int count = 0;
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (board[r][c] == 0) {
                    if (count < 5) { // Safety check
                        missingCoords[count][0] = r;
                        missingCoords[count][1] = c;
                    }
                    count++;
                }
            }
        }

        // Safety check: The requirements state exactly 5 missing cells.
        if (count != 5) {
            this.hasNext = false;
        }

        // Initialize permutation state to [1, 1, 1, 1, 1]
        for (int i = 0; i < 5; i++) {
            currentValues[i] = 1;
        }
    }

    public int[][] getMissingCoords() {
        return missingCoords;
    }

    @Override
    public boolean hasNext() {
        return hasNext;
    }

    @Override
    public int[] next() { // Returns the next permutation of 5 values
        if (!hasNext) {
            throw new NoSuchElementException();
        }

        // 1. Capture the current state to return
        int[] result = new int[5];
        System.arraycopy(currentValues, 0, result, 0, 5); //arraycopy is built-in method to copy arrays
        //it takes (source array, source start index, destination array, destination start index, length)
        //similar to prototype cloning but for arrays
        //we could have done it with prototype cloning, but this is more efficient for primitive arrays

        // 2. Prepare the NEXT state (Increment logic)
        // Similar to adding 1 in base-9 arithmetic
        int i = 4; // Start from the last digit
        while (i >= 0) {
            if (currentValues[i] < 9) { // Can increment without carry
                currentValues[i]++;
                // Successfully incremented, so we are done
                return result;
            } else {
                // Digit wraps from 9 -> 1, carry over to the left
                currentValues[i] = 1;
                i--;
            }
        }

        // If loop finishes, we wrapped around the first digit (99999 -> 11111)
        hasNext = false;

        return result;
    }
}