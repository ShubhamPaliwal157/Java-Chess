package com.chess.view;

import com.chess.controller.GameController;
import com.chess.model.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class BoardPanel extends JPanel {
    private static final int SQUARE_SIZE = 72;
    private static final Color LIGHT_COLOR = new Color(240, 217, 181);
    private static final Color DARK_COLOR = new Color(181, 136, 99);
    private static final Color SELECTED_COLOR = new Color(100, 180, 100, 160);
    private static final Color HIGHLIGHT_COLOR = new Color(100, 180, 100, 100);
    private static final Color LAST_MOVE_COLOR = new Color(255, 220, 0, 120);
    private static final Color CHECK_COLOR = new Color(220, 50, 50, 180);

    private Board board;
    private GameController controller;
    private Position selected;
    private List<Move> legalMoves;
    private Move lastMove;
    private boolean flipped;

    public BoardPanel(GameController controller) {
        this.controller = controller;
        this.flipped = !controller.isPlayerIsWhite();
        setPreferredSize(new Dimension(SQUARE_SIZE * 8, SQUARE_SIZE * 8));
        setBackground(DARK_COLOR);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int col = e.getX() / SQUARE_SIZE;
                int row = e.getY() / SQUARE_SIZE;
                if (flipped) { row = 7 - row; col = 7 - col; }
                controller.handleSquareClick(row, col);
            }
        });
    }

    public void updateBoard(Board board) {
        this.board = board;
        if (!board.getMoveHistory().isEmpty()) {
            lastMove = board.getMoveHistory().get(board.getMoveHistory().size() - 1);
        }
        repaint();
    }

    public void setSelection(Position pos, List<Move> moves) {
        this.selected = pos;
        this.legalMoves = moves;
        repaint();
    }

    public void clearSelection() {
        this.selected = null;
        this.legalMoves = null;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (board == null) return;
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        drawSquares(g2);
        drawHighlights(g2);
        drawCoordinates(g2);
        drawPieces(g2);
    }

    private void drawSquares(Graphics2D g) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                int dr = flipped ? 7 - r : r;
                int dc = flipped ? 7 - c : c;
                boolean isLight = (r + c) % 2 == 0;
                g.setColor(isLight ? LIGHT_COLOR : DARK_COLOR);
                g.fillRect(c * SQUARE_SIZE, r * SQUARE_SIZE, SQUARE_SIZE, SQUARE_SIZE);
            }
        }
    }

    private void drawHighlights(Graphics2D g) {
        // Last move highlight
        if (lastMove != null) {
            highlightSquare(g, lastMove.getFrom(), LAST_MOVE_COLOR);
            highlightSquare(g, lastMove.getTo(), LAST_MOVE_COLOR);
        }

        // Selected piece
        if (selected != null) {
            highlightSquare(g, selected, SELECTED_COLOR);
        }

        // Legal move dots
        if (legalMoves != null) {
            for (Move m : legalMoves) {
                boolean isCapture = m.getCapturedPiece() != null || m.getMoveType() == Move.MoveType.EN_PASSANT;
                if (isCapture) {
                    highlightSquare(g, m.getTo(), HIGHLIGHT_COLOR);
                } else {
                    drawMoveDot(g, m.getTo());
                }
            }
        }

        // King in check
        if (board != null && (board.getGameState() == Board.GameState.CHECK || board.getGameState() == Board.GameState.CHECKMATE)) {
            Position kingPos = board.findKing(board.getCurrentTurn());
            if (kingPos != null) highlightSquare(g, kingPos, CHECK_COLOR);
        }
    }

    private void highlightSquare(Graphics2D g, Position pos, Color color) {
        int[] screen = toScreen(pos);
        g.setColor(color);
        g.fillRect(screen[0], screen[1], SQUARE_SIZE, SQUARE_SIZE);
    }

    private void drawMoveDot(Graphics2D g, Position pos) {
        int[] screen = toScreen(pos);
        int dotSize = SQUARE_SIZE / 4;
        int x = screen[0] + (SQUARE_SIZE - dotSize) / 2;
        int y = screen[1] + (SQUARE_SIZE - dotSize) / 2;
        g.setColor(new Color(0, 0, 0, 60));
        g.fillOval(x, y, dotSize, dotSize);
    }

    private void drawCoordinates(Graphics2D g) {
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        for (int i = 0; i < 8; i++) {
            int rank = flipped ? i + 1 : 8 - i;
            int file = flipped ? 7 - i : i;
            boolean isLight = i % 2 != 0;
            g.setColor(isLight ? DARK_COLOR : LIGHT_COLOR);
            g.drawString(String.valueOf(rank), 2, i * SQUARE_SIZE + 14);
            g.drawString(String.valueOf((char)('a' + file)), i * SQUARE_SIZE + SQUARE_SIZE - 12, 8 * SQUARE_SIZE - 2);
        }
    }

    private void drawPieces(Graphics2D g) {
        Font pieceFont = new Font("Segoe UI Symbol", Font.PLAIN, (int)(SQUARE_SIZE * 0.78));
        g.setFont(pieceFont);
        FontMetrics fm = g.getFontMetrics();

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                int boardRow = flipped ? 7 - r : r;
                int boardCol = flipped ? 7 - c : c;
                Piece piece = board.getPiece(boardRow, boardCol);
                if (piece == null) continue;

                String sym = piece.getSymbol();
                int x = c * SQUARE_SIZE + (SQUARE_SIZE - fm.stringWidth(sym)) / 2;
                int y = r * SQUARE_SIZE + (SQUARE_SIZE + fm.getAscent() - fm.getDescent()) / 2 - 2;

                // Shadow
                g.setColor(new Color(0, 0, 0, 60));
                g.drawString(sym, x + 1, y + 1);
                // Piece
                g.setColor(piece.getColor() == Color.WHITE ? new Color(255, 255, 255) : new Color(30, 30, 30));
                g.drawString(sym, x, y);
            }
        }
    }

    private int[] toScreen(Position pos) {
        int screenRow = flipped ? 7 - pos.getRow() : pos.getRow();
        int screenCol = flipped ? 7 - pos.getCol() : pos.getCol();
        return new int[]{screenCol * SQUARE_SIZE, screenRow * SQUARE_SIZE};
    }

    public void setFlipped(boolean flipped) {
        this.flipped = flipped;
        repaint();
    }
}