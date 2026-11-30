package com.ludubhai.game.model;

public class BoardPosition {
    public enum Type {
        HOME_BASE,
        PATH,
        HOME_STRETCH,
        HOME_GOAL,
        SAFE_STAR
    }

    private final int gridX; // 0 to 14
    private final int gridY; // 0 to 14
    private final Type type;

    public BoardPosition(int gridX, int gridY, Type type) {
        this.gridX = gridX;
        this.gridY = gridY;
        this.type = type;
    }

    public int getGridX() {
        return gridX;
    }

    public int getGridY() {
        return gridY;
    }

    public Type getType() {
        return type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BoardPosition that = (BoardPosition) o;
        return gridX == that.gridX && gridY == that.gridY;
    }

    @Override
    public int hashCode() {
        return 31 * gridX + gridY;
    }
}
