package com.chess.controller;

import com.chess.ai.ChessAI;
import com.chess.db.DatabaseManager;
import com.chess.model.*;
import com.chess.view.ChessGUI;

import javax.swing.*;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GameController {
    private Board board;
    private ChessAI ai;
    private ChessGUI view;
    private String playerName;
    private int aiDepth;
    private boolean playerIsWhite;
    private boolean gameActive;
    private Position selectedPosition;
    private List<Move> highlightedMoves;
    private final ExecutorService aiExecutor = Executors.newSingleThreadExecutor();
    private final DatabaseManager db;
    private StringBuilder pgn;

    public GameController(String playerName, int aiDepth, boolean playerIsWhite) {
        this.playerName = playerName;
        this.aiDepth = aiDepth;
        this.playerIsWhite = playerIsWhite;
        this.db = DatabaseManager.getInstance();
        this.pgn = new StringBuilder();
        db.ensurePlayer(playerName);
    }

    public void setView(ChessGUI view) {
        this.view = view;
    }

    public void startNewGame() {
        board = new Board();
        ai = new ChessAI(aiDepth);
        gameActive = true;
        selectedPosition = null;
        highlightedMoves = null;
        pgn = new StringBuilder();
        view.updateBoard(board);
        view.setStatus("Game started! " + (playerIsWhite ? "You play White." : "You play Black."));
        view.updateMoveHistory(board.getMoveHistory());

        if (!playerIsWhite) {
            triggerAIMove();
        }
    }

    public void handleSquareClick(int row, int col) {
        if (!gameActive) return;
        boolean playerTurn = (playerIsWhite && board.getCurrentTurn() == Color.WHITE)
                          || (!playerIsWhite && board.getCurrentTurn() == Color.BLACK);
        if (!playerTurn) return;

        Position clicked = new Position(row, col);
        Piece clickedPiece = board.getPiece(clicked);

        if (selectedPosition == null) {
            // Select a piece
            if (clickedPiece != null && clickedPiece.getColor() == board.getCurrentTurn()) {
                selectedPosition = clicked;
                highlightedMoves = board.getLegalMoves(clicked);
                view.setSelected(selectedPosition, highlightedMoves);
            }
        } else {
            // Try to move
            Move chosenMove = findMove(selectedPosition, clicked);
            if (chosenMove != null) {
                executePlayerMove(chosenMove);
            } else {
                // Re-select if clicking own piece
                if (clickedPiece != null && clickedPiece.getColor() == board.getCurrentTurn()) {
                    selectedPosition = clicked;
                    highlightedMoves = board.getLegalMoves(clicked);
                    view.setSelected(selectedPosition, highlightedMoves);
                } else {
                    selectedPosition = null;
                    highlightedMoves = null;
                    view.clearSelection();
                }
            }
        }
    }

    private Move findMove(Position from, Position to) {
        if (highlightedMoves == null) return null;
        List<Move> candidates = highlightedMoves.stream()
            .filter(m -> m.getTo().equals(to)).toList();
        if (candidates.isEmpty()) return null;
        if (candidates.size() == 1) return candidates.get(0);
        // Multiple candidates = promotion; ask user
        PieceType chosen = view.askPromotion();
        return candidates.stream().filter(m -> m.getPromotionPiece() == chosen).findFirst().orElse(candidates.get(0));
    }

    private void executePlayerMove(Move move) {
        selectedPosition = null;
        highlightedMoves = null;
        view.clearSelection();

        appendPGN(move, board.getMoveHistory().size());
        board.applyMove(move);
        view.updateBoard(board);
        view.updateMoveHistory(board.getMoveHistory());
        view.animateMove(move);

        if (checkGameOver()) return;
        triggerAIMove();
    }

    private void triggerAIMove() {
        view.setStatus("AI is thinking...");
        view.setInputEnabled(false);
        aiExecutor.submit(() -> {
            long start = System.currentTimeMillis();
            Move aiMove = ai.getBestMove(board);
            long elapsed = System.currentTimeMillis() - start;

            SwingUtilities.invokeLater(() -> {
                if (aiMove != null) {
                    appendPGN(aiMove, board.getMoveHistory().size());
                    board.applyMove(aiMove);
                    view.updateBoard(board);
                    view.updateMoveHistory(board.getMoveHistory());
                    view.animateMove(aiMove);
                    view.setStatus("AI moved: " + aiMove.toAlgebraic() + " (" + elapsed + "ms, " + ai.getNodesEvaluated() + " nodes)");
                }
                view.setInputEnabled(true);
                if (!checkGameOver()) {
                    view.setStatus(view.getStatus() + " | Your turn (" + board.getCurrentTurn() + ")");
                }
            });
        });
    }

    private boolean checkGameOver() {
        Board.GameState state = board.getGameState();
        if (state == Board.GameState.CHECKMATE || state == Board.GameState.STALEMATE || state == Board.GameState.DRAW) {
            gameActive = false;
            String resultMsg;
            String dbResult;

            boolean playerWon = (state == Board.GameState.CHECKMATE) &&
                ((playerIsWhite && board.getCurrentTurn() == Color.BLACK) ||
                 (!playerIsWhite && board.getCurrentTurn() == Color.WHITE));

            if (state == Board.GameState.CHECKMATE) {
                resultMsg = playerWon ? "Checkmate! You win! 🎉" : "Checkmate! AI wins.";
                dbResult = playerWon ? "WIN" : "LOSS";
            } else {
                resultMsg = state == Board.GameState.STALEMATE ? "Stalemate! It's a draw." : "Draw!";
                dbResult = "DRAW";
            }

            db.saveGame(playerName, aiDepth, dbResult, board.getMoveHistory().size(), pgn.toString(), board.toFEN());
            db.updatePlayerStats(playerName, dbResult);

            view.setStatus(resultMsg);
            DatabaseManager.PlayerStats stats = db.getPlayerStats(playerName);
            view.showGameOver(resultMsg, stats);
            return true;
        }
        if (state == Board.GameState.CHECK) {
            view.setStatus("Check!");
        }
        return false;
    }

    private void appendPGN(Move move, int moveIndex) {
        if (moveIndex % 2 == 0) pgn.append((moveIndex / 2 + 1)).append(". ");
        pgn.append(move.toAlgebraic()).append(" ");
    }

    public DatabaseManager.PlayerStats getPlayerStats() {
        return db.getPlayerStats(playerName);
    }

    public String getPlayerName() { return playerName; }
    public int getAiDepth() { return aiDepth; }
    public Board getBoard() { return board; }
    public boolean isPlayerIsWhite() { return playerIsWhite; }

    public void shutdown() {
        aiExecutor.shutdown();
        db.close();
    }
}