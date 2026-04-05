package com.chess.model;

import java.util.Objects;

public class Piece {
    private final PieceType type;
    private final Color color;
    private boolean hasMoved;

    public Piece(PieceType type, Color color) {
        this.type = type;
        this.color = color;
        this.hasMoved = false;
    }

    public Piece(Piece other) {
        this.type = other.type;
        this.color = other.color;
        this.hasMoved = other.hasMoved;
    }

    public PieceType getType() { return type; }
    public Color getColor() { return color; }
    public boolean hasMoved() { return hasMoved; }
    public void setHasMoved(boolean moved) { this.hasMoved = moved; }

    public int getValue() {
        return switch (type) {
            case PAWN -> 100;
            case KNIGHT -> 320;
            case BISHOP -> 330;
            case ROOK -> 500;
            case QUEEN -> 900;
            case KING -> 20000;
        };
    }

    public String getSymbol() {
        return switch (type) {
            case KING -> color == Color.WHITE ? "♔" : "♚";
            case QUEEN -> color == Color.WHITE ? "♕" : "♛";
            case ROOK -> color == Color.WHITE ? "♖" : "♜";
            case BISHOP -> color == Color.WHITE ? "♗" : "♝";
            case KNIGHT -> color == Color.WHITE ? "♘" : "♞";
            case PAWN -> color == Color.WHITE ? "♙" : "♟";
        };
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Piece)) return false;
        Piece piece = (Piece) o;
        return type == piece.type && color == piece.color;
    }

    @Override
    public int hashCode() { return Objects.hash(type, color); }

    @Override
    public String toString() { return color + "_" + type; }
}