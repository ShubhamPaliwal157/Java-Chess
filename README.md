# Chess Game — Java Desktop Application

It is a full desktop application with a Swing/JavaFX GUI, a proper MVC architecture, an AI opponent (Minimax + Alpha-Beta pruning), move history, game save/load via SQLite, and an ELO rating system. A full-featured chess game with an AI opponent, built with Java 17, Swing, and SQLite.

## Architecture

```
com.chess/
├── Main.java                  # Entry point + welcome dialog
├── model/
│   ├── Board.java             # Game board state, move application, check detection
│   ├── Piece.java             # Piece with Unicode symbols & material values
│   ├── PieceType.java         # PAWN, ROOK, KNIGHT, BISHOP, QUEEN, KING
│   ├── Color.java             # WHITE / BLACK
│   ├── Position.java          # (row, col) with algebraic notation helpers
│   └── Move.java              # Move with type: NORMAL, CAPTURE, EN_PASSANT, CASTLE, PROMOTION
├── ai/
│   └── ChessAI.java           # Negamax + Alpha-Beta pruning + quiescence search
│                                Piece-square tables for positional evaluation
├── controller/
│   └── GameController.java    # MVC controller, manages turns, AI threading
├── view/
│   ├── ChessGUI.java          # Main Swing window (side panel, menu bar, history)
│   └── BoardPanel.java        # Custom board rendering (highlights, move dots, check)
└── db/
    └── DatabaseManager.java   # SQLite via JDBC — games, players, ELO, leaderboard
```

## Design Patterns Used
- **MVC** — Model (Board/Piece/Move), View (ChessGUI/BoardPanel), Controller (GameController)
- **Singleton** — DatabaseManager
- **Copy Constructor** — Board deep copy for AI search tree
- **Strategy** — ChessAI is swappable (implement interface for different AIs)
- **Observer** — Controller pushes state to View via method calls

## AI Algorithm
- **Negamax** with **Alpha-Beta pruning** (reduces nodes by ~90%)
- **Quiescence search** — avoids horizon effect by evaluating captures until quiet
- **Move ordering** — captures scored first (MVV-LVA), then promotions, castling
- **Piece-square tables** — positional bonuses for all 6 piece types
- Depth 1 = instant, Depth 2 = fast, Depth 3 = ~1s, Depth 4 = ~5s

## Build & Run

### Prerequisites
- Java 17+
- Maven 3.8+

### Build
```bash
cd ChessGame
mvn clean package -q
```
This creates `target/chess-ai-standalone.jar` (fat JAR with SQLite bundled).

### Run
```bash
java -jar target/chess-ai-standalone.jar
```

### Run Tests
```bash
mvn test
```

## How to Play
1. Launch the JAR — a welcome dialog asks your name, difficulty, and color.
2. **Click a piece** to select it — legal moves appear as green dots.
3. **Click a destination** to move.
4. **Castling**: click the king and click two squares toward the rook.
5. **Promotion**: a dialog appears when a pawn reaches the back rank.
6. The AI moves automatically in a background thread.
7. **New Game** button or menu to restart.
8. **Leaderboard** shows all players by ELO rating.
9. Stats (ELO, W/L/D) persist to `chess_games.db` in the working directory.

## Difficulty Guide
| Level  | Depth | Approx. Elo | Response Time |
|--------|-------|-------------|---------------|
| Easy   | 1     | ~800        | instant       |
| Normal | 2     | ~1200       | < 0.5s        |
| Hard   | 3     | ~1600       | 1–3s          |
| Expert | 4     | ~2000       | 3–8s          |

## Extending the Project
- Add **opening book** (ECO database) for stronger early-game AI
- Implement **transposition table** (Zobrist hashing) for 10× speedup
- Add **network play** via Java sockets
- Export games as **PGN files** for analysis in Stockfish/Lichess
- Add **time controls** (blitz, bullet clocks)