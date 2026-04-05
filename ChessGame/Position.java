package com.chess.model;

import java.util.Objects;

public class Position {
    private final int row;
    private final int col;

    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }

    public boolean isValid() {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }

    public String toAlgebraic() {
        return "" + (char)('a' + col) + (8 - row);
    }

    public static Position fromAlgebraic(String algebraic) {
        int col = algebraic.charAt(0) - 'a';
        int row = 8 - Character.getNumericValue(algebraic.charAt(1));
        return new Position(row, col);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position)) return false;
        Position pos = (Position) o;
        return row == pos.row && col == pos.col;
    }

    @Override
    public int hashCode() { return Objects.hash(row, col); }

    @Override
    public String toString() { return toAlgebraic(); }
}