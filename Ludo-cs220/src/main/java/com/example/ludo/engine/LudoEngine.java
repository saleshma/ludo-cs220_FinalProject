package com.example.ludo.engine;

import com.example.ludo.model.Game;
import com.example.ludo.model.GameStatus;
import java.util.Random;

public class LudoEngine {
    private final Game game;
    private final Random random = new Random();

    public LudoEngine() {
        this.game = new Game();
    }

    public Game getGame() {
        return game;
    }

    public int rollDice() {
        if (game.getStatus() == GameStatus.FINISHED || game.getActiveRoll() != 0) {
            return -1;
        }

        int roll = random.nextInt(6) + 1;
        game.setActiveRoll(roll);
        game.setLastRoll(roll);
        
        String logMsg = String.format("%s rolled a %d", game.getActivePlayerId(), roll);

        if (!hasValidMoves(game.getActivePlayerId(), roll)) {
            game.setActiveRoll(0);
            if (roll != 6) {
                switchTurn();
                logMsg += " (Skipped)";
            } else {
                logMsg += " (Roll Again!)";
            }
        }
        
        addLog(logMsg);
        return roll;
    }

    public boolean movePawn(int pawnIndex) {
        if (game.getStatus() == GameStatus.FINISHED || game.getActiveRoll() == 0) {
            return false;
        }

        String playerId = game.getActivePlayerId();
        int[] positions = game.getPawnPositions().get(playerId);
        int currentPos = positions[pawnIndex];
        int roll = game.getActiveRoll();
        int nextPos;

        if (currentPos == -1) {
            if (roll == 6) {
                nextPos = 0;
            } else {
                return false;
            }
        } else if (currentPos == 57) {
            return false;
        } else {
            nextPos = currentPos + roll;
            if (nextPos > 57) {
                return false;
            }
        }

        positions[pawnIndex] = nextPos;
        
        if (nextPos == 57) {
            addLog(String.format("%s pawn %d reached the goal!", playerId, pawnIndex + 1));
        }

        handleCollisions(playerId, nextPos);

        if (checkWin(playerId)) {
            game.setStatus(GameStatus.FINISHED);
            addLog(String.format("GAME OVER! %s WINS!", playerId));
        } else {
            if (roll != 6) {
                switchTurn();
            }
            game.setActiveRoll(0);
        }

        return true;
    }

    private boolean hasValidMoves(String playerId, int roll) {
        int[] positions = game.getPawnPositions().get(playerId);
        for (int pos : positions) {
            if (pos == -1) {
                if (roll == 6) return true;
            } else if (pos + roll <= 57) {
                return true;
            }
        }
        return false;
    }

    private void switchTurn() {
        if (game.getActivePlayerId().equals(game.getRedPlayerId())) {
            game.setActivePlayerId(game.getBluePlayerId());
        } else {
            game.setActivePlayerId(game.getRedPlayerId());
        }
    }

    private void handleCollisions(String activePlayerId, int newLocalPos) {
        if (newLocalPos < 0 || newLocalPos > 50) return;

        int globalPos = getGlobalPos(newLocalPos, activePlayerId);
        String opponentId = activePlayerId.equals("RED") ? "BLUE" : "RED";
        int[] opponentPositions = game.getPawnPositions().get(opponentId);

        for (int i = 0; i < opponentPositions.length; i++) {
            int oppLocalPos = opponentPositions[i];
            if (oppLocalPos >= 0 && oppLocalPos <= 50) {
                if (getGlobalPos(oppLocalPos, opponentId) == globalPos) {
                    opponentPositions[i] = -1;
                    addLog(String.format("%s pawn was kicked back to base!", opponentId));
                }
            }
        }
    }

    private int getGlobalPos(int localPos, String playerId) {
        if (playerId.equals("RED")) return localPos;
        return (localPos + 26) % 52;
    }

    private boolean checkWin(String playerId) {
        for (int pos : game.getPawnPositions().get(playerId)) {
            if (pos != 57) return false;
        }
        return true;
    }

    private void addLog(String msg) {
        game.getRollHistory().add(0, msg);
        if (game.getRollHistory().size() > 10) {
            game.getRollHistory().remove(game.getRollHistory().size() - 1);
        }
    }
}
