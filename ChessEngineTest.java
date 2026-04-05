package com.chess;

import com.chess.ai.ChessAI;
import com.chess.model.*;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class ChessEngineTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void initialBoardHas32Pieces() {
        int count = 0;
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                if (board.getPiece(r, c) != null) count++;
        assertEquals(32, count);
    }

    @Test
    void whitePawnCanMoveOneOrTwoSquaresFromStart() {
        Position e2 = new Position(6, 4);
        List<Move> moves = board.getLegalMoves(e2);
        assertEquals(2, moves.size());
    }

    @Test
    void whiteHas20LegalMovesAtStart() {
        List<Move> moves = board.getAllLegalMoves(Color.WHITE);
        assertEquals(20, moves.size());
    }

    @Test
    void kingNotInCheckAtStart() {
        assertFalse(board.isKingInCheck(Color.WHITE));
        assertFalse(board.isKingInCheck(Color.BLACK));
    }

    @Test
    void movePawnUpdatesBoard() {
        Position from = new Position(6, 4);
        Position to = new Position(4, 4);
        Move move = board.getLegalMoves(from).stream()
            .filter(m -> m.getTo().equals(to)).findFirst().orElse(null);
        assertNotNull(move);
        board.applyMove(move);
        assertNull(board.getPiece(from));
        assertNotNull(board.getPiece(to));
        assertEquals(Color.BLACK, board.getCurrentTurn());
    }

    @Test
    void aiReturnsMoveForStartingPosition() {
        ChessAI ai = new ChessAI(2);
        Move best = ai.getBestMove(board);
        assertNotNull(best);
    }

    @Test
    void enPassantIsGenerated() {
        // Setup e2-e4, d7-d5, e4-e5, d5-d4, c2-c4 -> d4xc3 en passant
        applyAlg("e2", "e4");
        applyAlg("d7", "d5");
        applyAlg("e4", "e5");
        applyAlg("d5", "d4");
        applyAlg("c2", "c4");
        Position d4 = Position.fromAlgebraic("d4");
        List<Move> moves = board.getLegalMoves(d4);
        boolean hasEnPassant = moves.stream().anyMatch(m -> m.getMoveType() == Move.MoveType.EN_PASSANT);
        assertTrue(hasEnPassant, "Expected en passant move d4xc3");
    }

    private void applyAlg(String from, String to) {
        Position f = Position.fromAlgebraic(from);
        Position t = Position.fromAlgebraic(to);
        Move m = board.getLegalMoves(f).stream().filter(mv -> mv.getTo().equals(t)).findFirst().orElseThrow();
        board.applyMove(m);
    }
}