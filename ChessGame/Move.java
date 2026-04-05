package com.chess.model;

public class Move {
    private final Position from;
    private final Position to;
    private final Piece piece;
    private final Piece capturedPiece;
    private final MoveType moveType;
    private PieceType promotionPiece;

    public enum MoveType {
        NORMAL, CAPTURE, EN_PASSANT, CASTLE_KINGSIDE, CASTLE_QUEENSIDE, PROMOTION
    }

    public Move(Position from, Position to, Piece piece, Piece capturedPiece, MoveType moveType) {
        this.from = from;
        this.to = to;
        this.piece = piece;
        this.capturedPiece = capturedPiece;
        this.moveType = moveType;
    }

    public Move(Position from, Position to, Piece piece, Piece capturedPiece) {
        this(from, to, piece, capturedPiece, capturedPiece != null ? MoveType.CAPTURE : MoveType.NORMAL);
    }

    public Position getFrom() { return from; }
    public Position getTo() { return to; }
    public Piece getPiece() { return piece; }
    public Piece getCapturedPiece() { return capturedPiece; }
    public MoveType getMoveType() { return moveType; }
    public PieceType getPromotionPiece() { return promotionPiece; }
    public void setPromotionPiece(PieceType promotionPiece) { this.promotionPiece = promotionPiece; }

    public String toAlgebraic() {
        StringBuilder sb = new StringBuilder();
        if (moveType == MoveType.CASTLE_KINGSIDE) return "O-O";
        if (moveType == MoveType.CASTLE_QUEENSIDE) return "O-O-O";
        if (piece.getType() != PieceType.PAWN) {
            sb.append(piece.getType().name().charAt(0));
        }
        sb.append(from.toAlgebraic());
        sb.append(capturedPiece != null ? "x" : "-");
        sb.append(to.toAlgebraic());
        if (moveType == MoveType.PROMOTION && promotionPiece != null) {
            sb.append("=").append(promotionPiece.name().charAt(0));
        }
        return sb.toString();
    }

    @Override
    public String toString() { return toAlgebraic(); }
}