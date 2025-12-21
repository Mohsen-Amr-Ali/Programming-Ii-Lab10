package app;

import adapter.GameAdapter;
import common.exceptions.InvalidGame;
import common.exceptions.NotFoundException;
import common.exceptions.SolutionInvalidException;
import controller.api.DifficultyEnum;
import controller.api.Viewable;
import model.data.Catalog;
import model.data.Game;
import view.impl.MainFrame;

import javax.swing.*;
import java.io.IOException;

/**
 * A standalone runner to preview the UI with dummy data.
 * BYPASSES the real Logic/Storage layers.
 */
public class ViewPreview {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // 1. Create a Mock Controller (Fakes the Backend)
            Viewable mockController = new MockGameDriver();

            // 2. Wrap it in the Real Adapter (Tests the Adapter logic too)
            GameAdapter adapter = new GameAdapter(mockController);

            // 3. Launch UI
            MainFrame gui = new MainFrame(adapter);
            adapter.setObserver(gui); // Connect Observer
            gui.setVisible(true);

            System.out.println("Preview Launched! Try clicking 'New Game' -> 'Easy'.");
        });
    }

    // --- The Mock Backend ---
    static class MockGameDriver implements Viewable {

        @Override
        public Catalog getCatalog() {
            // Fake that we have an unfinished game AND all modes ready
            // This enables the "Continue" button and "New Game" flow
            return new Catalog(true, true);
        }

        @Override
        public Game getGame(DifficultyEnum level) throws NotFoundException {
            // Return a dummy board to visualize styling
            int[][] board = new int[][] {
                    {5, 3, 0, 0, 7, 0, 0, 0, 0},
                    {6, 0, 0, 1, 9, 5, 0, 0, 0},
                    {0, 9, 8, 0, 0, 0, 0, 6, 0},
                    {8, 0, 0, 0, 6, 0, 0, 0, 3},
                    {4, 0, 0, 8, 0, 3, 0, 0, 1},
                    {7, 0, 0, 0, 2, 0, 0, 0, 6},
                    {0, 6, 0, 0, 0, 0, 2, 8, 0},
                    {0, 0, 0, 4, 1, 9, 0, 0, 5},
                    {0, 0, 0, 0, 8, 0, 0, 7, 9}
            };

            // Create a mask where non-zero numbers are "Fixed" (Gray)
            // and zeros are "Editable" (White)
            boolean[][] isFixed = new boolean[9][9];
            for(int i=0; i<9; i++) {
                for(int j=0; j<9; j++) {
                    if(board[i][j] != 0) isFixed[i][j] = true;
                }
            }

            return new Game(board, isFixed);
        }

        @Override
        public String verifyGame(Game game) {
            // Mock Validation Logic to test Red Highlighting
            // Let's pretend there's always a duplicate at (0,0) and (0,1)
            // if the user clicks verify, just to see the error state.
            // Or return "incomplete" to simulate a clean board.

            // UNCOMMENT THIS TO TEST ERROR RED PAINTING:
            // return "invalid 0,0 0,1";

            return "incomplete"; // Default: Board is clean
        }

        @Override
        public int[] solveGame(Game game) throws InvalidGame {
            // Mock Solver: Just fill the first row with 9s to show it does something
            return new int[] {9, 9, 9, 9, 9};
        }

        @Override
        public void undo() throws IOException {
            System.out.println("MOCK: Undo called!");
            // In a real mock, you might reset the board here to test updates
        }

        @Override
        public void driveGames(Game sourceGame) throws SolutionInvalidException {
            System.out.println("MOCK: Generated games from source.");
        }

        @Override
        public void logUserAction(String userAction) throws IOException {
            System.out.println("MOCK LOG: " + userAction);
        }
    }
}