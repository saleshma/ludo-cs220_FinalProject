package com.example.ludo.ui;

import com.example.ludo.LudoApp;
import com.example.ludo.engine.LudoEngine;
import com.example.ludo.model.Game;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;

public class LudoBoardPanel extends JPanel {
    private final LudoEngine engine;
    private final LudoApp app;
    private static final int CELL_SIZE = 40;
    private static final int GRID_SIZE = 15;
    
    // Mapping local index to grid coordinates
    private static final Map<Integer, Point> TRACK_MAP = new HashMap<>();
    static {
        // Red start loop
        int[] rows = {6,6,6,6,6,5,4,3,2,1,0,0,0,1,2,3,4,5,6,6,6,6,6,6,7,8,8,8,8,8,8,9,10,11,12,13,14,14,14,13,12,11,10,9,8,8,8,8,8,8,7,6};
        int[] cols = {1,2,3,4,5,6,6,6,6,6,6,7,8,8,8,8,8,8,9,10,11,12,13,14,14,14,13,12,11,10,9,8,8,8,8,8,8,7,6,6,6,6,6,6,5,4,3,2,1,0,0,0};
        for (int i = 0; i < rows.length; i++) {
            TRACK_MAP.put(i, new Point(cols[i], rows[i]));
        }
    }

    public LudoBoardPanel(LudoEngine engine, LudoApp app) {
        this.engine = engine;
        this.app = app;
        setPreferredSize(new Dimension(GRID_SIZE * CELL_SIZE, GRID_SIZE * CELL_SIZE));
        setBackground(new Color(44, 62, 80));
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleMouseClick(e.getX(), e.getY());
            }
        });
    }

    private void handleMouseClick(int x, int y) {
        Game game = engine.getGame();
        if (game.getActiveRoll() == 0) return;

        int col = x / CELL_SIZE;
        int row = y / CELL_SIZE;
        String playerId = game.getActivePlayerId();
        int[] positions = game.getPawnPositions().get(playerId);

        for (int i = 0; i < 4; i++) {
            Point p = getPawnScreenPos(playerId, i);
            if (p.x == col && p.y == row) {
                if (engine.movePawn(i)) {
                    app.updateUI();
                    break;
                }
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw cells
        for (int r = 0; r < GRID_SIZE; r++) {
            for (int c = 0; c < GRID_SIZE; c++) {
                drawCell(g2, r, c);
            }
        }

        // Draw Pawns
        drawPawns(g2);
    }

    private void drawCell(Graphics2D g, int r, int c) {
        int x = c * CELL_SIZE;
        int y = r * CELL_SIZE;

        g.setColor(Color.WHITE);
        
        // Base Areas
        if (r < 6 && c < 6) g.setColor(new Color(255, 82, 82));
        else if (r > 8 && c > 8) g.setColor(new Color(68, 138, 255));
        else if (r < 6 && c > 8) g.setColor(new Color(76, 175, 80));
        else if (r > 8 && c < 6) g.setColor(new Color(251, 192, 45));
        
        // Home stretches
        else if (r == 7 && c >= 1 && c <= 6) g.setColor(new Color(255, 82, 82));
        else if (r == 7 && c >= 8 && c <= 13) g.setColor(new Color(68, 138, 255));
        else if (c == 7 && r >= 1 && r <= 6) g.setColor(new Color(76, 175, 80));
        else if (c == 7 && r >= 8 && r <= 13) g.setColor(new Color(251, 192, 45));
        
        // Starting spots
        if (r == 6 && c == 1) g.setColor(new Color(255, 82, 82));
        if (r == 8 && c == 13) g.setColor(new Color(68, 138, 255));

        // Center goal
        if (r >= 6 && r <= 8 && c >= 6 && c <= 8) {
            drawCenterGoal(g, x, y, r, c);
            return;
        }

        g.fillRect(x, y, CELL_SIZE, CELL_SIZE);
        g.setColor(new Color(44, 62, 80));
        g.drawRect(x, y, CELL_SIZE, CELL_SIZE);
    }

    private void drawCenterGoal(Graphics2D g, int x, int y, int r, int c) {
        // Simple triangle coloring for center
        int mid = 7 * CELL_SIZE + CELL_SIZE / 2;
        int[] px = {x, x + CELL_SIZE, mid};
        int[] py = {y, y + CELL_SIZE, mid};
        // This is simplified, for now just a solid gray or mixed colors
        g.setColor(new Color(236, 240, 241));
        g.fillRect(x, y, CELL_SIZE, CELL_SIZE);
    }

    private void drawPawns(Graphics2D g) {
        Game game = engine.getGame();
        for (String playerId : game.getPawnPositions().keySet()) {
            Color color = playerId.equals("RED") ? new Color(255, 82, 82) : new Color(68, 138, 255);
            int[] positions = game.getPawnPositions().get(playerId);
            for (int i = 0; i < 4; i++) {
                Point p = getPawnScreenPos(playerId, i);
                int x = p.x * CELL_SIZE + 5;
                int y = p.y * CELL_SIZE + 5;
                
                g.setColor(Color.WHITE);
                g.fillOval(x - 2, y - 2, 34, 34);
                g.setColor(color);
                g.fillOval(x, y, 30, 30);
                g.setColor(Color.WHITE);
                g.drawString(String.valueOf(i + 1), x + 12, y + 20);
            }
        }
    }

    private Point getPawnScreenPos(String playerId, int pawnIndex) {
        int pos = engine.getGame().getPawnPositions().get(playerId)[pawnIndex];
        if (pos == -1) {
            // Base positions
            if (playerId.equals("RED")) {
                int[][] bp = {{1,1}, {1,4}, {4,1}, {4,4}};
                return new Point(bp[pawnIndex][1], bp[pawnIndex][0]);
            } else {
                int[][] bp = {{10,10}, {10,13}, {13,10}, {13,13}};
                return new Point(bp[pawnIndex][1], bp[pawnIndex][0]);
            }
        }
        
        if (pos >= 57) return new Point(7, 7);

        // Home stretch logic
        if (pos >= 51) {
            if (playerId.equals("RED")) return new Point(pos - 51 + 1, 7);
            else return new Point(13 - (pos - 51), 7);
        }

        // Track logic
        int globalIdx = pos;
        if (playerId.equals("BLUE")) globalIdx = (pos + 26) % 52;
        return TRACK_MAP.get(globalIdx);
    }
}
