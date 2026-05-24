package com.example.ludo.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Game {
    private GameStatus status;
    private String activePlayerId;
    private int activeRoll;
    private int lastRoll;
    private List<String> rollHistory = new ArrayList<>();
    private Map<String, int[]> pawnPositions = new HashMap<>();
    
    private String redPlayerId = "RED";
    private String bluePlayerId = "BLUE";

    public Game() {
        this.status = GameStatus.ACTIVE;
        this.activePlayerId = "RED";
        this.pawnPositions.put("RED", new int[]{-1, -1, -1, -1});
        this.pawnPositions.put("BLUE", new int[]{-1, -1, -1, -1});
    }

    // Getters and Setters
    public GameStatus getStatus() { return status; }
    public void setStatus(GameStatus status) { this.status = status; }
    public String getActivePlayerId() { return activePlayerId; }
    public void setActivePlayerId(String activePlayerId) { this.activePlayerId = activePlayerId; }
    public int getActiveRoll() { return activeRoll; }
    public void setActiveRoll(int activeRoll) { this.activeRoll = activeRoll; }
    public int getLastRoll() { return lastRoll; }
    public void setLastRoll(int lastRoll) { this.lastRoll = lastRoll; }
    public List<String> getRollHistory() { return rollHistory; }
    public Map<String, int[]> getPawnPositions() { return pawnPositions; }
    public String getRedPlayerId() { return redPlayerId; }
    public String getBluePlayerId() { return bluePlayerId; }
}
