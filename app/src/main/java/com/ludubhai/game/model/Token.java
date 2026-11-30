package com.ludubhai.game.model;

public class Token {
    public enum State {
        HOME_BASE,
        ON_PATH,
        IN_HOME_STRETCH,
        FINISHED
    }

    private final int id; // 0 to 3 for each player
    private final PlayerColor playerColor;
    private final int baseSlotIndex; // 0, 1, 2, 3

    private State state;
    private int stepPosition; // -1 if in HOME_BASE, 0..50 on path, 51..56 in home stretch, 57 is FINISHED
    private boolean selectable;

    public Token(int id, PlayerColor playerColor, int baseSlotIndex) {
        this.id = id;
        this.playerColor = playerColor;
        this.baseSlotIndex = baseSlotIndex;
        this.state = State.HOME_BASE;
        this.stepPosition = -1;
        this.selectable = false;
    }

    public int getId() {
        return id;
    }

    public PlayerColor getPlayerColor() {
        return playerColor;
    }

    public int getBaseSlotIndex() {
        return baseSlotIndex;
    }

    public State getState() {
        return state;
    }

    public void setState(State state) {
        this.state = state;
    }

    public int getStepPosition() {
        return stepPosition;
    }

    public void setStepPosition(int stepPosition) {
        this.stepPosition = stepPosition;
    }

    public boolean isSelectable() {
        return selectable;
    }

    public void setSelectable(boolean selectable) {
        this.selectable = selectable;
    }

    public boolean isFinished() {
        return state == State.FINISHED;
    }

    public boolean isInHomeBase() {
        return state == State.HOME_BASE;
    }

    public void resetToHome() {
        this.state = State.HOME_BASE;
        this.stepPosition = -1;
        this.selectable = false;
    }
}
