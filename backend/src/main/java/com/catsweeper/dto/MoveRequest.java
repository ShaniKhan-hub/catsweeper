package com.catsweeper.dto;

public class MoveRequest {
    private String action;   // "REVEAL" | "FLAG" | "CHORD" | "HINT" | "CAT_TREAT" | "PAUSE" | "RESUME"
    private int row;
    private int col;

    public String getAction() { return action; }
    public void setAction(String a) { this.action = a; }
    public int getRow() { return row; }
    public void setRow(int r) { this.row = r; }
    public int getCol() { return col; }
    public void setCol(int c) { this.col = c; }
}
