package com.chess.view;

import com.chess.controller.GameController;
import com.chess.db.DatabaseManager;
import com.chess.model.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class ChessGUI extends JFrame {
    private final GameController controller;
    private BoardPanel boardPanel;
    private JLabel statusLabel;
    private JTextArea moveHistoryArea;
    private JLabel eloLabel;
    private JLabel statsLabel;
    private String currentStatus = "";

    public ChessGUI(GameController controller) {
        this.controller = controller;
        controller.setView(this);
        initUI();
    }

    private void initUI() {
        setTitle("Chess vs AI — " + controller.getPlayerName());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                controller.shutdown();
                System.exit(0);
            }
        });

        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(38, 36, 33));

        // Board
        boardPanel = new BoardPanel(controller);
        JPanel boardWrapper = new JPanel(new GridBagLayout());
        boardWrapper.setBackground(new Color(38, 36, 33));
        boardWrapper.setBorder(new EmptyBorder(10, 10, 10, 5));
        boardWrapper.add(boardPanel);
        add(boardWrapper, BorderLayout.CENTER);

        // Right panel
        add(buildSidePanel(), BorderLayout.EAST);

        // Status bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBackground(new Color(28, 26, 24));
        statusBar.setBorder(new EmptyBorder(4, 10, 4, 10));
        statusLabel = new JLabel("Welcome! Press New Game to start.");
        statusLabel.setForeground(new Color(200, 200, 200));
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusBar.add(statusLabel);
        add(statusBar, BorderLayout.SOUTH);

        // Menu
        setJMenuBar(buildMenuBar());

        pack();
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
    }

    private JPanel buildSidePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(38, 36, 33));
        panel.setBorder(new EmptyBorder(10, 5, 10, 10));
        panel.setPreferredSize(new Dimension(220, 600));

        // Player info card
        JPanel playerCard = createCard("Player");
        eloLabel = new JLabel("ELO: Loading...");
        statsLabel = new JLabel("W/L/D: Loading...");
        eloLabel.setForeground(new Color(220, 200, 120));
        statsLabel.setForeground(new Color(180, 180, 180));
        eloLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        statsLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        playerCard.add(new JLabel(controller.getPlayerName()) {{
            setForeground(Color.WHITE);
            setFont(new Font("SansSerif", Font.BOLD, 14));
        }});
        playerCard.add(Box.createVerticalStrut(4));
        playerCard.add(eloLabel);
        playerCard.add(statsLabel);
        panel.add(playerCard);
        panel.add(Box.createVerticalStrut(10));

        // Move history
        JPanel histCard = createCard("Move History");
        moveHistoryArea = new JTextArea(20, 16);
        moveHistoryArea.setEditable(false);
        moveHistoryArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        moveHistoryArea.setBackground(new Color(28, 26, 24));
        moveHistoryArea.setForeground(new Color(200, 200, 200));
        moveHistoryArea.setLineWrap(true);
        JScrollPane scroll = new JScrollPane(moveHistoryArea);
        scroll.setPreferredSize(new Dimension(200, 320));
        scroll.setBorder(null);
        histCard.add(scroll);
        panel.add(histCard);
        panel.add(Box.createVerticalStrut(10));

        // Buttons
        JButton newGame = createButton("New Game");
        JButton flipBoard = createButton("Flip Board");
        JButton leaderboard = createButton("Leaderboard");
        newGame.addActionListener(e -> controller.startNewGame());
        flipBoard.addActionListener(e -> boardPanel.setFlipped(!controller.isPlayerIsWhite()));
        leaderboard.addActionListener(e -> showLeaderboard());
        panel.add(newGame);
        panel.add(Box.createVerticalStrut(6));
        panel.add(flipBoard);
        panel.add(Box.createVerticalStrut(6));
        panel.add(leaderboard);

        refreshStats();
        return panel;
    }

    private JPanel createCard(String title) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(50, 47, 43));
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(80, 75, 65), 1, true),
            new EmptyBorder(10, 12, 10, 12)
        ));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(new Color(150, 150, 150));
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(6));
        return card;
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(100, 90, 70));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return btn;
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        bar.setBackground(new Color(50, 47, 43));

        JMenu gameMenu = new JMenu("Game");
        gameMenu.setForeground(Color.WHITE);
        JMenuItem newItem = new JMenuItem("New Game");
        JMenuItem switchItem = new JMenuItem("Switch Sides");
        JMenuItem quitItem = new JMenuItem("Quit");
        newItem.addActionListener(e -> controller.startNewGame());
        switchItem.addActionListener(e -> showNewGameDialog());
        quitItem.addActionListener(e -> { controller.shutdown(); System.exit(0); });
        gameMenu.add(newItem);
        gameMenu.add(switchItem);
        gameMenu.addSeparator();
        gameMenu.add(quitItem);
        bar.add(gameMenu);

        JMenu aiMenu = new JMenu("AI Difficulty");
        aiMenu.setForeground(Color.WHITE);
        String[] levels = {"Easy (depth 1)", "Normal (depth 2)", "Hard (depth 3)", "Expert (depth 4)"};
        int[] depths = {1, 2, 3, 4};
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < levels.length; i++) {
            final int d = depths[i];
            JRadioButtonMenuItem item = new JRadioButtonMenuItem(levels[i]);
            if (d == controller.getAiDepth()) item.setSelected(true);
            group.add(item);
            aiMenu.add(item);
        }
        bar.add(aiMenu);

        return bar;
    }

    public void updateBoard(Board board) {
        boardPanel.updateBoard(board);
    }

    public void setSelected(Position pos, List<Move> moves) {
        boardPanel.setSelection(pos, moves);
    }

    public void clearSelection() {
        boardPanel.clearSelection();
    }

    public void animateMove(Move move) {
        // Simple flash effect
        Timer t = new Timer(50, null);
        final int[] count = {0};
        t.addActionListener(e -> {
            boardPanel.repaint();
            if (++count[0] >= 3) t.stop();
        });
        t.start();
    }

    public void setStatus(String status) {
        currentStatus = status;
        SwingUtilities.invokeLater(() -> statusLabel.setText(status));
    }

    public String getStatus() { return currentStatus; }

    public void setInputEnabled(boolean enabled) {
        boardPanel.setEnabled(enabled);
        boardPanel.setCursor(enabled ? Cursor.getDefaultCursor() : Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
    }

    public void updateMoveHistory(List<Move> history) {
        SwingUtilities.invokeLater(() -> {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < history.size(); i++) {
                if (i % 2 == 0) sb.append((i / 2 + 1)).append(". ");
                sb.append(history.get(i).toAlgebraic());
                if (i % 2 == 0) sb.append("  ");
                else sb.append("\n");
            }
            moveHistoryArea.setText(sb.toString());
            moveHistoryArea.setCaretPosition(moveHistoryArea.getDocument().getLength());
        });
    }

    public PieceType askPromotion() {
        String[] opts = {"Queen", "Rook", "Bishop", "Knight"};
        int choice = JOptionPane.showOptionDialog(this, "Promote pawn to:", "Pawn Promotion",
            JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opts, opts[0]);
        return switch (choice) {
            case 1 -> PieceType.ROOK;
            case 2 -> PieceType.BISHOP;
            case 3 -> PieceType.KNIGHT;
            default -> PieceType.QUEEN;
        };
    }

    public void showGameOver(String message, DatabaseManager.PlayerStats stats) {
        SwingUtilities.invokeLater(() -> {
            refreshStats();
            String detail = String.format("""
                %s
                
                Your Stats:
                ELO: %d  |  W: %d  L: %d  D: %d
                """, message, stats.elo(), stats.wins(), stats.losses(), stats.draws());
            int choice = JOptionPane.showConfirmDialog(this, detail, "Game Over", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) controller.startNewGame();
        });
    }

    private void refreshStats() {
        SwingUtilities.invokeLater(() -> {
            DatabaseManager.PlayerStats stats = controller.getPlayerStats();
            eloLabel.setText("ELO: " + stats.elo());
            statsLabel.setText("W:" + stats.wins() + " L:" + stats.losses() + " D:" + stats.draws());
        });
    }

    private void showLeaderboard() {
        List<DatabaseManager.PlayerStats> board = DatabaseManager.getInstance().getLeaderboard(10);
        StringBuilder sb = new StringBuilder("Rank  Player              ELO   W    L    D\n");
        sb.append("─".repeat(46)).append("\n");
        for (int i = 0; i < board.size(); i++) {
            DatabaseManager.PlayerStats s = board.get(i);
            sb.append(String.format("%-6d%-20s%-6d%-5d%-5d%-5d%n", i + 1, s.name(), s.elo(), s.wins(), s.losses(), s.draws()));
        }
        JTextArea ta = new JTextArea(sb.toString());
        ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        ta.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Leaderboard", JOptionPane.PLAIN_MESSAGE);
    }

    private void showNewGameDialog() {
        // Quick side switch
        controller.startNewGame();
    }
}