package com.chess.model;

import java.util.ArrayList;
import java.util.List;

public class Board {
    private Piece[][] grid;
    private Color currentTurn;
    private Position enPassantTarget;
    private boolean whiteKingMoved, blackKingMoved;
    private boolean whiteRookAMoved, whiteRookHMoved;
    private boolean blackRookAMoved, blackRookHMoved;
    private List<Move> moveHistory;
    private GameState gameState;

    public enum GameState {
        PLAYING, CHECK, CHECKMATE, STALEMATE, DRAW
    }

    public Board() {
        grid = new Piece[8][8];
        moveHistory = new ArrayList<>();
        currentTurn = Color.WHITE;
        gameState = GameState.PLAYING;
        initializeBoard();
    }

    public Board(Board other) {
        this.grid = new Piece[8][8];
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                if (other.grid[r][c] != null)
                    this.grid[r][c] = new Piece(other.grid[r][c]);
        this.currentTurn = other.currentTurn;
        this.enPassantTarget = other.enPassantTarget;
        this.whiteKingMoved = other.whiteKingMoved;
        this.blackKingMoved = other.blackKingMoved;
        this.whiteRookAMoved = other.whiteRookAMoved;
        this.whiteRookHMoved = other.whiteRookHMoved;
        this.blackRookAMoved = other.blackRookAMoved;
        this.blackRookHMoved = other.blackRookHMoved;
        this.moveHistory = new ArrayList<>(other.moveHistory);
        this.gameState = other.gameState;
    }

    private void initializeBoard() {
        // Black pieces
        grid[0][0] = new Piece(PieceType.ROOK, Color.BLACK);
        grid[0][1] = new Piece(PieceType.KNIGHT, Color.BLACK);
        grid[0][2] = new Piece(PieceType.BISHOP, Color.BLACK);
        grid[0][3] = new Piece(PieceType.QUEEN, Color.BLACK);
        grid[0][4] = new Piece(PieceType.KING, Color.BLACK);
        grid[0][5] = new Piece(PieceType.BISHOP, Color.BLACK);
        grid[0][6] = new Piece(PieceType.KNIGHT, Color.BLACK);
        grid[0][7] = new Piece(PieceType.ROOK, Color.BLACK);
        for (int c = 0; c < 8; c++) grid[1][c] = new Piece(PieceType.PAWN, Color.BLACK);

        // White pieces
        grid[7][0] = new Piece(PieceType.ROOK, Color.WHITE);
        grid[7][1] = new Piece(PieceType.KNIGHT, Color.WHITE);
        grid[7][2] = new Piece(PieceType.BISHOP, Color.WHITE);
        grid[7][3] = new Piece(PieceType.QUEEN, Color.WHITE);
        grid[7][4] = new Piece(PieceType.KING, Color.WHITE);
        grid[7][5] = new Piece(PieceType.BISHOP, Color.WHITE);
        grid[7][6] = new Piece(PieceType.KNIGHT, Color.WHITE);
        grid[7][7] = new Piece(PieceType.ROOK, Color.WHITE);
        for (int c = 0; c < 8; c++) grid[6][c] = new Piece(PieceType.PAWN, Color.WHITE);
    }

    public Piece getPiece(Position pos) {
        return grid[pos.getRow()][pos.getCol()];
    }

    public Piece getPiece(int row, int col) {
        return grid[row][col];
    }

    public void setPiece(Position pos, Piece piece) {
        grid[pos.getRow()][pos.getCol()] = piece;
    }

    public Color getCurrentTurn() { return currentTurn; }
    public GameState getGameState() { return gameState; }
    public List<Move> getMoveHistory() { return moveHistory; }
    public Position getEnPassantTarget() { return enPassantTarget; }

    public boolean applyMove(Move move) {
        Position from = move.getFrom();
        Position to = move.getTo();
        Piece piece = move.getPiece();

        // Handle castling
        if (move.getMoveType() == Move.MoveType.CASTLE_KINGSIDE) {
            int row = piece.getColor() == Color.WHITE ? 7 : 0;
            grid[row][6] = grid[row][4];
            grid[row][4] = null;
            grid[row][5] = grid[row][7];
            grid[row][7] = null;
            grid[row][6].setHasMoved(true);
            grid[row][5].setHasMoved(true);
        } else if (move.getMoveType() == Move.MoveType.CASTLE_QUEENSIDE) {
            int row = piece.getColor() == Color.WHITE ? 7 : 0;
            grid[row][2] = grid[row][4];
            grid[row][4] = null;
            grid[row][3] = grid[row][0];
            grid[row][0] = null;
            grid[row][2].setHasMoved(true);
            grid[row][3].setHasMoved(true);
        } else {
            // En passant capture
            if (move.getMoveType() == Move.MoveType.EN_PASSANT) {
                int captureRow = piece.getColor() == Color.WHITE ? to.getRow() + 1 : to.getRow() - 1;
                grid[captureRow][to.getCol()] = null;
            }

            grid[to.getRow()][to.getCol()] = grid[from.getRow()][from.getCol()];
            grid[from.getRow()][from.getCol()] = null;
            grid[to.getRow()][to.getCol()].setHasMoved(true);

            // Promotion
            if (move.getMoveType() == Move.MoveType.PROMOTION) {
                PieceType promType = move.getPromotionPiece() != null ? move.getPromotionPiece() : PieceType.QUEEN;
                grid[to.getRow()][to.getCol()] = new Piece(promType, piece.getColor());
                grid[to.getRow()][to.getCol()].setHasMoved(true);
            }
        }

        // Track moved flags
        updateMovedFlags(piece, from);

        // Update en passant target
        enPassantTarget = null;
        if (piece.getType() == PieceType.PAWN && Math.abs(from.getRow() - to.getRow()) == 2) {
            enPassantTarget = new Position((from.getRow() + to.getRow()) / 2, from.getCol());
        }

        moveHistory.add(move);
        currentTurn = currentTurn.opposite();
        updateGameState();
        return true;
    }

    private void updateMovedFlags(Piece piece, Position from) {
        if (piece.getType() == PieceType.KING) {
            if (piece.getColor() == Color.WHITE) whiteKingMoved = true;
            else blackKingMoved = true;
        }
        if (piece.getType() == PieceType.ROOK) {
            if (piece.getColor() == Color.WHITE) {
                if (from.getCol() == 0) whiteRookAMoved = true;
                if (from.getCol() == 7) whiteRookHMoved = true;
            } else {
                if (from.getCol() == 0) blackRookAMoved = true;
                if (from.getCol() == 7) blackRookHMoved = true;
            }
        }
    }

    public void updateGameState() {
        List<Move> legal = getAllLegalMoves(currentTurn);
        boolean inCheck = isKingInCheck(currentTurn);
        if (legal.isEmpty()) {
            gameState = inCheck ? GameState.CHECKMATE : GameState.STALEMATE;
        } else {
            gameState = inCheck ? GameState.CHECK : GameState.PLAYING;
        }
    }

    public boolean isKingInCheck(Color color) {
        Position kingPos = findKing(color);
        if (kingPos == null) return false;
        return isSquareAttacked(kingPos, color.opposite());
    }

    public Position findKing(Color color) {
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                if (grid[r][c] != null && grid[r][c].getType() == PieceType.KING && grid[r][c].getColor() == color)
                    return new Position(r, c);
        return null;
    }

    public boolean isSquareAttacked(Position pos, Color byColor) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = grid[r][c];
                if (p != null && p.getColor() == byColor) {
                    List<Move> moves = generatePseudoLegalMoves(new Position(r, c));
                    for (Move m : moves) {
                        if (m.getTo().equals(pos)) return true;
                    }
                }
            }
        }
        return false;
    }

    public List<Move> getAllLegalMoves(Color color) {
        List<Move> legal = new ArrayList<>();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = grid[r][c];
                if (p != null && p.getColor() == color) {
                    legal.addAll(getLegalMoves(new Position(r, c)));
                }
            }
        }
        return legal;
    }

    public List<Move> getLegalMoves(Position from) {
        List<Move> pseudo = generatePseudoLegalMoves(from);
        List<Move> legal = new ArrayList<>();
        for (Move m : pseudo) {
            Board copy = new Board(this);
            copy.applyMoveUnchecked(m);
            if (!copy.isKingInCheck(getPiece(from).getColor())) {
                legal.add(m);
            }
        }
        // Add castling
        Piece piece = getPiece(from);
        if (piece != null && piece.getType() == PieceType.KING) {
            legal.addAll(getCastlingMoves(from, piece.getColor()));
        }
        return legal;
    }

    private void applyMoveUnchecked(Move move) {
        Position from = move.getFrom();
        Position to = move.getTo();
        if (move.getMoveType() == Move.MoveType.EN_PASSANT) {
            Piece pawn = grid[from.getRow()][from.getCol()];
            int captureRow = pawn.getColor() == Color.WHITE ? to.getRow() + 1 : to.getRow() - 1;
            grid[captureRow][to.getCol()] = null;
        }
        grid[to.getRow()][to.getCol()] = grid[from.getRow()][from.getCol()];
        grid[from.getRow()][from.getCol()] = null;
        if (move.getMoveType() == Move.MoveType.PROMOTION) {
            PieceType promType = move.getPromotionPiece() != null ? move.getPromotionPiece() : PieceType.QUEEN;
            grid[to.getRow()][to.getCol()] = new Piece(promType, move.getPiece().getColor());
        }
    }

    private List<Move> getCastlingMoves(Position kingPos, Color color) {
        List<Move> castles = new ArrayList<>();
        boolean kingMoved = color == Color.WHITE ? whiteKingMoved : blackKingMoved;
        boolean rookAMoved = color == Color.WHITE ? whiteRookAMoved : blackRookAMoved;
        boolean rookHMoved = color == Color.WHITE ? whiteRookHMoved : blackRookHMoved;
        if (kingMoved || isKingInCheck(color)) return castles;

        int row = color == Color.WHITE ? 7 : 0;
        Piece king = grid[row][4];
        if (king == null) return castles;

        // Kingside
        if (!rookHMoved && grid[row][7] != null && grid[row][5] == null && grid[row][6] == null) {
            if (!isSquareAttacked(new Position(row, 5), color.opposite()) &&
                !isSquareAttacked(new Position(row, 6), color.opposite())) {
                castles.add(new Move(kingPos, new Position(row, 6), king, null, Move.MoveType.CASTLE_KINGSIDE));
            }
        }
        // Queenside
        if (!rookAMoved && grid[row][0] != null && grid[row][1] == null && grid[row][2] == null && grid[row][3] == null) {
            if (!isSquareAttacked(new Position(row, 3), color.opposite()) &&
                !isSquareAttacked(new Position(row, 2), color.opposite())) {
                castles.add(new Move(kingPos, new Position(row, 2), king, null, Move.MoveType.CASTLE_QUEENSIDE));
            }
        }
        return castles;
    }

    public List<Move> generatePseudoLegalMoves(Position from) {
        List<Move> moves = new ArrayList<>();
        Piece piece = getPiece(from);
        if (piece == null) return moves;

        switch (piece.getType()) {
            case PAWN -> generatePawnMoves(from, piece, moves);
            case ROOK -> generateSlidingMoves(from, piece, moves, new int[][]{{1,0},{-1,0},{0,1},{0,-1}});
            case BISHOP -> generateSlidingMoves(from, piece, moves, new int[][]{{1,1},{1,-1},{-1,1},{-1,-1}});
            case QUEEN -> generateSlidingMoves(from, piece, moves, new int[][]{{1,0},{-1,0},{0,1},{0,-1},{1,1},{1,-1},{-1,1},{-1,-1}});
            case KNIGHT -> generateKnightMoves(from, piece, moves);
            case KING -> generateKingMoves(from, piece, moves);
        }
        return moves;
    }

    private void generatePawnMoves(Position from, Piece piece, List<Move> moves) {
        int dir = piece.getColor() == Color.WHITE ? -1 : 1;
        int startRow = piece.getColor() == Color.WHITE ? 6 : 1;
        int promRow = piece.getColor() == Color.WHITE ? 0 : 7;

        // Single push
        Position one = new Position(from.getRow() + dir, from.getCol());
        if (one.isValid() && getPiece(one) == null) {
            if (one.getRow() == promRow) {
                for (PieceType pt : new PieceType[]{PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT}) {
                    Move m = new Move(from, one, piece, null, Move.MoveType.PROMOTION);
                    m.setPromotionPiece(pt);
                    moves.add(m);
                }
            } else {
                moves.add(new Move(from, one, piece, null));
            }
            // Double push
            if (from.getRow() == startRow) {
                Position two = new Position(from.getRow() + 2 * dir, from.getCol());
                if (getPiece(two) == null) moves.add(new Move(from, two, piece, null));
            }
        }

        // Captures
        for (int dc : new int[]{-1, 1}) {
            Position cap = new Position(from.getRow() + dir, from.getCol() + dc);
            if (!cap.isValid()) continue;
            Piece target = getPiece(cap);
            if (target != null && target.getColor() != piece.getColor()) {
                if (cap.getRow() == promRow) {
                    for (PieceType pt : new PieceType[]{PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT}) {
                        Move m = new Move(from, cap, piece, target, Move.MoveType.PROMOTION);
                        m.setPromotionPiece(pt);
                        moves.add(m);
                    }
                } else {
                    moves.add(new Move(from, cap, piece, target, Move.MoveType.CAPTURE));
                }
            }
            // En passant
            if (enPassantTarget != null && cap.equals(enPassantTarget)) {
                moves.add(new Move(from, cap, piece, null, Move.MoveType.EN_PASSANT));
            }
        }
    }

    private void generateSlidingMoves(Position from, Piece piece, List<Move> moves, int[][] dirs) {
        for (int[] dir : dirs) {
            int r = from.getRow() + dir[0];
            int c = from.getCol() + dir[1];
            while (r >= 0 && r < 8 && c >= 0 && c < 8) {
                Position to = new Position(r, c);
                Piece target = getPiece(to);
                if (target == null) {
                    moves.add(new Move(from, to, piece, null));
                } else {
                    if (target.getColor() != piece.getColor())
                        moves.add(new Move(from, to, piece, target, Move.MoveType.CAPTURE));
                    break;
                }
                r += dir[0]; c += dir[1];
            }
        }
    }

    private void generateKnightMoves(Position from, Piece piece, List<Move> moves) {
        int[][] jumps = {{-2,-1},{-2,1},{-1,-2},{-1,2},{1,-2},{1,2},{2,-1},{2,1}};
        for (int[] j : jumps) {
            Position to = new Position(from.getRow() + j[0], from.getCol() + j[1]);
            if (!to.isValid()) continue;
            Piece target = getPiece(to);
            if (target == null) moves.add(new Move(from, to, piece, null));
            else if (target.getColor() != piece.getColor()) moves.add(new Move(from, to, piece, target, Move.MoveType.CAPTURE));
        }
    }

    private void generateKingMoves(Position from, Piece piece, List<Move> moves) {
        int[][] dirs = {{-1,-1},{-1,0},{-1,1},{0,-1},{0,1},{1,-1},{1,0},{1,1}};
        for (int[] d : dirs) {
            Position to = new Position(from.getRow() + d[0], from.getCol() + d[1]);
            if (!to.isValid()) continue;
            Piece target = getPiece(to);
            if (target == null) moves.add(new Move(from, to, piece, null));
            else if (target.getColor() != piece.getColor()) moves.add(new Move(from, to, piece, target, Move.MoveType.CAPTURE));
        }
    }

    public String toFEN() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < 8; r++) {
            int empty = 0;
            for (int c = 0; c < 8; c++) {
                Piece p = grid[r][c];
                if (p == null) { empty++; }
                else {
                    if (empty > 0) { sb.append(empty); empty = 0; }
                    String sym = switch (p.getType()) {
                        case KING -> "k"; case QUEEN -> "q"; case ROOK -> "r";
                        case BISHOP -> "b"; case KNIGHT -> "n"; case PAWN -> "p";
                    };
                    sb.append(p.getColor() == Color.WHITE ? sym.toUpperCase() : sym);
                }
            }
            if (empty > 0) sb.append(empty);
            if (r < 7) sb.append("/");
        }
        return sb.toString();
    }
}