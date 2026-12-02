package com.ludubhai.game.model;

import java.util.ArrayList;
import java.util.List;

public class Player {
    private final int id;
    private String name;
    private PlayerColor playerColor;
    private boolean computer;
    private boolean active = true;
    private final List<Token> tokens;
    private boolean finished;
    private int rank; // 1 for 1st, 2 for 2nd, 3 for 3rd, 4 for 4th

    public Player(int id, String name, PlayerColor playerColor, boolean computer) {
        this.id = id;
        this.name = name;
        this.playerColor = playerColor;
        this.computer = computer;
        this.active = true;
        this.finished = false;
        this.rank = 0;
        this.tokens = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            this.tokens.add(new Token(i, playerColor, i));
        }
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public PlayerColor getPlayerColor() {
        return playerColor;
    }

    public void setPlayerColor(PlayerColor playerColor) {
        this.playerColor = playerColor;
    }

    public boolean isComputer() {
        return computer;
    }

    public void setComputer(boolean computer) {
        this.computer = computer;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<Token> getTokens() {
        return tokens;
    }

    public boolean isFinished() {
        return finished;
    }

    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public int getFinishedTokenCount() {
        int count = 0;
        for (Token token : tokens) {
            if (token.isFinished()) {
                count++;
            }
        }
        return count;
    }

    public boolean checkAndUpdateFinishedState() {
        if (!finished && getFinishedTokenCount() == 4) {
            finished = true;
            return true;
        }
        return finished;
    }

    public void resetTokens() {
        finished = false;
        rank = 0;
        for (Token token : tokens) {
            token.resetToHome();
        }
    }
}
