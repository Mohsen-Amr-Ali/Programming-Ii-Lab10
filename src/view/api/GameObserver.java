package view.api;

public interface GameObserver {
    void updateBoard(int[][] board, boolean[][] isFixed);
    void showMessage(String message);
    void showError(String error);
}