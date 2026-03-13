package sk.tuke.gamestudio.game.core;

public class Player {
    private int row;
    private int col;
    private String symbol;
    private int moves;

    public Player(int row, int col, String symbol) {
        this.row = row;
        this.col = col;
        this.symbol = symbol;
        this.moves = 0;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public String getSymbol() { return symbol; }
    public int getMoves() { return moves; }

    public void setPosition(int row, int col) {
        this.row = row;
        this.col = col;
        this.moves++;
    }

    @Override
    public String toString() { return symbol; }
}