package model.logic;

import model.data.Game;

import java.util.HashSet;
import java.util.Set;

public class Verifier {

    /**
     * Verifies the game state.
     * Returns:
     * - "valid" if the board is full and correct.
     * - "incomplete" if the board has zeros but no conflicts so far.
     * - "invalid <coords>" if there are conflicts.
     */
    //terminology:
    //dr = delta row, dc = delta column
    //dr and dc are used to determine the direction of traversal in the board
    //for example, dr=0 and dc=1 means we are traversing a row (same row, different columns)
    //dr=1 and dc=0 means we are traversing a column (different rows, same column)

    public String verify(Game game) {
        int[][] board = game.getBoard(); //getBoard is present in Game class
        Set<String> invalidCoords = new HashSet<>(); // to store invalid cell coordinates
        boolean hasEmpty = false;

        // 1. Check for Empty Cells
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) { //2D array traversal
                if (board[r][c] == 0) {
                    hasEmpty = true;
                }
            }
        }

        // 2. Check Rows for Duplicates
        for (int r = 0; r < 9; r++) {
            checkGroup(board, invalidCoords, r, 0, 0, 1); // increment column
        }

        // 3. Check Columns for Duplicates
        for (int c = 0; c < 9; c++) {
            checkGroup(board, invalidCoords, 0, c, 1, 0); // increment row
        }

        // 4. Check 3x3 Subgrids
        for (int boxRow = 0; boxRow < 9; boxRow += 3) { //increment by 3 to jump to next box
            for (int boxCol = 0; boxCol < 9; boxCol += 3) { //2 nested loops to cover all 9 boxes
                checkBox(board, invalidCoords, boxRow, boxCol);
            }
        }

        // 5. Construct Result String
        if (!invalidCoords.isEmpty()) {
            StringBuilder sb = new StringBuilder("invalid");
            //difference between string and stringbuilder is that string
            //can be changed without creating a new object (primitive vs reference) (similar to int vs Integer)
            for (String coord : invalidCoords) { // for each invalid coordinate
                sb.append(" ").append(coord); //append to result string (zawed 3aleh)
            }
            return sb.toString(); //return the invalid string with coordinates
        }

        if (hasEmpty) {
            return "incomplete";
        }

        return "valid";
    }

    /**
     * Helper to check a Row or Column (determined by dr/dc increments).
     * Adds coordinates of duplicates to the invalid set.
     */
    private void checkGroup(int[][] board, Set<String> invalidCoords, int startR, int startC, int dr, int dc) {
        // Map value (1-9) to a list of positions where it was found in this group
        for (int num = 1; num <= 9; num++) { //check for each number from 1 to 9
            int count = 0;
            // First pass: count occurrences
            for (int k = 0; k < 9; k++) { //k is the index within the row or column
                int r = startR + k * dr; //calculate the row index based on delta row, if dr=0, r=startR
                int c = startC + k * dc; //calculate the column index based on delta column, if dc=1, c=startC
                if (board[r][c] == num) {
                    count++;
                }
            }
            // Second pass: if count > 1, mark all as invalid
            if (count > 1) { //if duplicate found
                for (int k = 0; k < 9; k++) {
                    int r = startR + k * dr;
                    int c = startC + k * dc;
                    if (board[r][c] == num) {
                        invalidCoords.add(r + "," + c);
                    }
                }
            }
        }
    }

    /**
     * Helper to check 3x3 Box.
     */
    private void checkBox(int[][] board, Set<String> invalidCoords, int startRow, int startCol) {
        for (int num = 1; num <= 9; num++) {
            int count = 0;
            // Pass 1: Count
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (board[startRow + r][startCol + c] == num) {
                        count++;
                    }
                }
            }
            // Pass 2: Mark
            if (count > 1) {
                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 3; c++) {
                        if (board[startRow + r][startCol + c] == num) {
                            invalidCoords.add((startRow + r) + "," + (startCol + c));
                        }
                    }
                }
            }
        }
    }

    /**
     * Fast boolean check for the solver.
     * Stops immediately if a conflict is found.
     */
    public boolean isValid(int[][] board) {
        // Check Rows
        for (int r = 0; r < 9; r++) {
            if (hasDuplicate(board, r, 0, 0, 1)) return false;
        }
        // Check Cols
        for (int c = 0; c < 9; c++) {
            if (hasDuplicate(board, 0, c, 1, 0)) return false;
        }
        // Check Boxes
        for (int r = 0; r < 9; r += 3) {
            for (int c = 0; c < 9; c += 3) {
                if (hasBoxDuplicate(board, r, c)) return false;
            }
        }
        return true;
    }

    private boolean hasDuplicate(int[][] board, int startR, int startC, int dr, int dc) {
        boolean[] seen = new boolean[10]; // indices 1-9 // to track seen numbers
        for (int k = 0; k < 9; k++) {
            int val = board[startR + k * dr][startC + k * dc];
            if (val != 0) {
                if (seen[val]) return true; // Conflict found meaning duplicate
                seen[val] = true;
            }
        }
        return false;
    }

    private boolean hasBoxDuplicate(int[][] board, int startR, int startC) {
        boolean[] seen = new boolean[10];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                int val = board[startR + r][startC + c];
                if (val != 0) {
                    if (seen[val]) return true;
                    seen[val] = true;
                }
            }
        }
        return false;
    }
}