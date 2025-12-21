package model.data;

public class Game {
    private int[][] board;
    private boolean[][] isFixed;

    public Game(int[][] board) {
        this.board = board;
        // Default fixed mask if not provided
        this.isFixed = new boolean[9][9];
    }

    public Game(int[][] board, boolean[][] isFixed) {
        this.board = board;
        this.isFixed = isFixed;
    }

    public int[][] getBoard() { return board; }
    public boolean[][] getIsFixed() { return isFixed; }
}