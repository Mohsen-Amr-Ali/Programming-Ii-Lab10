package model.logic;

import java.util.Iterator;

public class PermutationIterator implements Iterator<int[]> {
    private final int[] missingIndices; // e.g., the 5 positions that need filling

    // Internal state to track current permutation (00000 to 88888 base 9 effectively)

    public PermutationIterator(int[][] board) {
        // TODO: Backend Team - Identify the <=5 missing cells.
        this.missingIndices = new int[5];
    }

    @Override
    public boolean hasNext() {
        // Check if more permutations exist
        return false; // Placeholder
    }

    @Override
    public int[] next() {
        // Return the next combination of 5 numbers
        return new int[5]; // Placeholder
    }
}