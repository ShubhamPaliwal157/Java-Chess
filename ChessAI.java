package com.chess.ai;

import com.chess.model.*;
import java.util.*;

public class ChessAI {

    private final int depth;
    private int nodesEvaluated;

    // Piece-square tables for positional evaluation
    private static final int[] PAWN_TABLE = {
        0,  0,  0,  0,  0,  0,  0,  0,
       50, 50, 50, 50, 50, 50, 50, 50,
       10, 10, 20, 30, 30, 20, 10, 10,
        5,  5, 10, 25, 25, 10,  5,  5,
        0,  0,  0, 20, 20,  0,  0,  0,
        5, -5,-10,  0,  0,-10, -5,  5,
        5, 10, 10,-20,-20, 10, 10,  5,
        0,  0,  0,  0,  0,  0,  0,  0
    };

    private static final int[] KNIGHT_TABLE = {
       -50,-40,-30,-30,-30,-30,-40,-50,
       -40,-20,  0,  0,  0,  0,-20,-40,
       -30,  0, 10, 15, 15, 10,  0,-30,
       -30,  5, 15, 20, 20, 15,  5,-30,
       -30,  0, 15, 20, 20, 15,  0,-30,
       -30,  5, 10, 15, 15, 10,  5,-30,
       -40,-20,  0,  5,  5,  0,-20,-40,
       -50,-40,-30,-30,-30,-30,-40,-50
    };

    private static final int[] BISHOP_TABLE = {
       -20,-10,-10,-10,-10,-10,-10,-20,
       -10,  0,  0,  0,  0,  0,  0,-10,
       -10,  0,  5, 10, 10,  5,  0,-10,
       -10,  5,  5, 10, 10,  5,  5,-10,
       -10,  0, 10, 10, 10, 10,  0,-10,
       -10, 10, 10, 10, 10, 10, 10,-10,
       -10,  5,  0,  0,  0,  0,  5,-10,
       -20,-10,-10,-10,-10,-10,-10,-20
    };

    private static final int[] ROOK_TABLE = {
        0,  0,  0,  0,  0,  0,  0,  0,
        5, 10, 10, 10, 10, 10, 10,  5,
       -5,  0,  0,  0,  0,  0,  0, -5,
       -5,  0,  0,  0,  0,  0,  0, -5,
       -5,  0,  0,  0,  0,  0,  0, -5,
       -5,  0,  0,  0,  0,  0,  0, -5,
       -5,  0,  0,  0,  0,  0,  0, -5,
        0,  0,  0,  5,  5,  0,  0,  0
    };

    private static final int[] QUEEN_TABLE = {
       -20,-10,-10, -5, -5,-10,-10,-20,
       -10,  0,  0,  0,  0,  0,  0,-10,
       -10,  0,  5,  5,  5,  5,  0,-10,
        -5,  0,  5,  5,  5,  5,  0, -5,
         0,  0,  5,  5,  5,  5,  0, -5,
       -10,  5,  5,  5,  5,  5,  0,-10,
       -10,  0,  5,  0,  0,  0,  0,-10,
       -20,-10,-10, -5, -5,-10,-10,-20
    };

    private static final int[] KING_MIDDLE_TABLE = {
       -30,-40,-40,-50,-50,-40,-40,-30,
       -30,-40,-40,-50,-50,-40,-40,-30,
       -30,-40,-40,-50,-50,-40,-40,-30,
       -30,-40,-40,-50,-50,-40,-40,-30,
       -20,-30,-30,-40,-40,-30,-30,-20,
       -10,-20,-20,-20,-20,-20,-20,-10,
        20, 20,  0,  0,  0,  0, 20, 20,
        20, 30, 10,  0,  0, 10, 30, 20
    };

    public ChessAI(int depth) {
        this.depth = depth;
    }

    public Move getBestMove(Board board) {
        nodesEvaluated = 0;
        Color color = board.getCurrentTurn();
        List<Move> legalMoves = board.getAllLegalMoves(color);
        if (legalMoves.isEmpty()) return null;

        Move bestMove = null;
        int bestScore = Integer.MIN_VALUE;
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        // Order moves to improve alpha-beta cutoffs
        orderMoves(legalMoves);

        for (Move move : legalMoves) {
            Board copy = new Board(board);
            copy.applyMove(move);
            int score = -negamax(copy, depth - 1, -beta, -alpha, color.opposite());
            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
            alpha = Math.max(alpha, score);
        }
        return bestMove;
    }

    private int negamax(Board board, int depth, int alpha, int beta, Color color) {
        nodesEvaluated++;

        Board.GameState state = board.getGameState();
        if (state == Board.GameState.CHECKMATE) return -100000 - depth;
        if (state == Board.GameState.STALEMATE || state == Board.GameState.DRAW) return 0;
        if (depth == 0) return quiescenceSearch(board, alpha, beta, color);

        List<Move> moves = board.getAllLegalMoves(color);
        orderMoves(moves);

        for (Move move : moves) {
            Board copy = new Board(board);
            copy.applyMove(move);
            int score = -negamax(copy, depth - 1, -beta, -alpha, color.opposite());
            alpha = Math.max(alpha, score);
            if (alpha >= beta) break; // Beta cutoff
        }
        return alpha;
    }

    private int quiescenceSearch(Board board, int alpha, int beta, Color color) {
        int standPat = evaluate(board, color);
        if (standPat >= beta) return beta;
        alpha = Math.max(alpha, standPat);

        List<Move> moves = board.getAllLegalMoves(color);
        for (Move move : moves) {
            if (move.getCapturedPiece() == null) continue; // Only captures
            Board copy = new Board(board);
            copy.applyMove(move);
            int score = -quiescenceSearch(copy, -beta, -alpha, color.opposite());
            alpha = Math.max(alpha, score);
            if (alpha >= beta) break;
        }
        return alpha;
    }

    private void orderMoves(List<Move> moves) {
        moves.sort((a, b) -> {
            int scoreA = getMoveScore(a);
            int scoreB = getMoveScore(b);
            return Integer.compare(scoreB, scoreA);
        });
    }

    private int getMoveScore(Move move) {
        int score = 0;
        if (move.getCapturedPiece() != null)
            score += 10 * move.getCapturedPiece().getValue() - move.getPiece().getValue();
        if (move.getMoveType() == Move.MoveType.PROMOTION) score += 900;
        if (move.getMoveType() == Move.MoveType.CASTLE_KINGSIDE || move.getMoveType() == Move.MoveType.CASTLE_QUEENSIDE) score += 50;
        return score;
    }

    public int evaluate(Board board, Color color) {
        int score = 0;
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = board.getPiece(r, c);
                if (p == null) continue;
                int pieceScore = p.getValue() + getPositionalBonus(p, r, c);
                if (p.getColor() == color) score += pieceScore;
                else score -= pieceScore;
            }
        }
        return score;
    }

    private int getPositionalBonus(Piece piece, int row, int col) {
        int idx = piece.getColor() == Color.WHITE ? row * 8 + col : (7 - row) * 8 + col;
        return switch (piece.getType()) {
            case PAWN -> PAWN_TABLE[idx];
            case KNIGHT -> KNIGHT_TABLE[idx];
            case BISHOP -> BISHOP_TABLE[idx];
            case ROOK -> ROOK_TABLE[idx];
            case QUEEN -> QUEEN_TABLE[idx];
            case KING -> KING_MIDDLE_TABLE[idx];
        };
    }

    public int getNodesEvaluated() { return nodesEvaluated; }
}