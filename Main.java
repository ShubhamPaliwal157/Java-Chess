package com.chess;

import com.chess.controller.GameController;
import com.chess.view.ChessGUI;

import javax.swing.*;
import java.awt.*;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            String[] result = showWelcomeDialog();
            if (result == null) System.exit(0);

            String playerName = result[0];
            int aiDepth = Integer.parseInt(result[1]);
            boolean playWhite = result[2].equals("White");

            GameController controller = new GameController(playerName, aiDepth, playWhite);
            ChessGUI gui = new ChessGUI(controller);
            controller.startNewGame();
        });
    }

    private static String[] showWelcomeDialog() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(50, 47, 43));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;

        JLabel title = new JLabel("♟  Chess vs AI");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(new Color(220, 200, 120));
        gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        panel.add(title, gbc);

        gbc.gridy = 1; gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.WEST;
        JLabel nameLabel = new JLabel("Your Name:");
        nameLabel.setForeground(Color.WHITE);
        panel.add(nameLabel, gbc);
        gbc.gridx = 1;
        JTextField nameField = new JTextField("Player", 14);
        panel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        JLabel diffLabel = new JLabel("Difficulty:");
        diffLabel.setForeground(Color.WHITE);
        panel.add(diffLabel, gbc);
        gbc.gridx = 1;
        JComboBox<String> diff = new JComboBox<>(new String[]{"Easy (depth 1)", "Normal (depth 2)", "Hard (depth 3)", "Expert (depth 4)"});
        diff.setSelectedIndex(1);
        panel.add(diff, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        JLabel colorLabel = new JLabel("Play as:");
        colorLabel.setForeground(Color.WHITE);
        panel.add(colorLabel, gbc);
        gbc.gridx = 1;
        JComboBox<String> color = new JComboBox<>(new String[]{"White", "Black"});
        panel.add(color, gbc);

        int result = JOptionPane.showConfirmDialog(null, panel, "Chess vs AI",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) return null;

        String name = nameField.getText().trim();
        if (name.isEmpty()) name = "Player";
        int depth = diff.getSelectedIndex() + 1;
        return new String[]{name, String.valueOf(depth), (String) color.getSelectedItem()};
    }
}