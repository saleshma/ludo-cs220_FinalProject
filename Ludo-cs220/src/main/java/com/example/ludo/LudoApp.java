package com.example.ludo;

import com.example.ludo.engine.LudoEngine;
import com.example.ludo.model.Game;
import com.example.ludo.model.GameStatus;
import com.example.ludo.ui.LudoBoardPanel;
import javax.swing.*;
import java.awt.*;
import java.util.Collections;

public class LudoApp extends JFrame {
    private final LudoEngine engine;
    private final LudoBoardPanel boardPanel;
    private final JLabel statusLabel;
    private final JTextArea logArea;
    private final JButton rollButton;
    private final JLabel diceLabel;

    public LudoApp() {
        engine = new LudoEngine();
        boardPanel = new LudoBoardPanel(engine, this);
        
        setTitle("Ludo Standalone");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // Setup Left Panel (Board)
        add(boardPanel, BorderLayout.CENTER);
        
        // Setup Right Panel (Controls)
        JPanel controlPanel = new JPanel();
        controlPanel.setPreferredSize(new Dimension(250, 600));
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        statusLabel = new JLabel("Current Turn: RED");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        diceLabel = new JLabel("🎲 ?");
        diceLabel.setFont(new Font("Arial", Font.PLAIN, 40));
        diceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        rollButton = new JButton("Roll Dice");
        rollButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        rollButton.addActionListener(e -> handleRoll());
        
        logArea = new JTextArea(10, 20);
        logArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(logArea);
        
        controlPanel.add(statusLabel);
        controlPanel.add(Box.createVerticalStrut(20));
        controlPanel.add(diceLabel);
        controlPanel.add(Box.createVerticalStrut(10));
        controlPanel.add(rollButton);
        controlPanel.add(Box.createVerticalStrut(20));
        controlPanel.add(new JLabel("Game History:"));
        controlPanel.add(scrollPane);
        
        add(controlPanel, BorderLayout.EAST);
        
        pack();
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void handleRoll() {
        int roll = engine.rollDice();
        if (roll != -1) {
            updateUI();
        }
    }

    public void updateUI() {
        Game game = engine.getGame();
        
        // Update Status
        statusLabel.setText("Current Turn: " + game.getActivePlayerId());
        statusLabel.setForeground(game.getActivePlayerId().equals("RED") ? Color.RED : Color.BLUE);
        
        // Update Dice
        diceLabel.setText("🎲 " + (game.getActiveRoll() > 0 ? game.getActiveRoll() : game.getLastRoll()));
        
        // Update Log
        StringBuilder sb = new StringBuilder();
        for (String msg : game.getRollHistory()) {
            sb.append(msg).append("\n");
        }
        logArea.setText(sb.toString());
        
        // Update Roll Button
        // Allow roll if activeRoll is 0 (either start of turn or turn was skipped/finished)
        rollButton.setEnabled(game.getActiveRoll() == 0 && game.getStatus() == GameStatus.ACTIVE);
        
        if (game.getStatus() == GameStatus.FINISHED) {
            JOptionPane.showMessageDialog(this, "Game Over! " + game.getActivePlayerId() + " Wins!");
        }
        
        boardPanel.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LudoApp().setVisible(true);
        });
    }
}
