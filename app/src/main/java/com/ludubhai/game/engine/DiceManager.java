package com.ludubhai.game.engine;

import java.util.Random;

public class DiceManager {
    private final Random random = new Random();
    private int currentDiceValue = 1;
    private int consecutiveSixesCount = 0;

    public int roll() {
        currentDiceValue = random.nextInt(6) + 1;
        if (currentDiceValue == 6) {
            consecutiveSixesCount++;
        } else {
            consecutiveSixesCount = 0;
        }
        return currentDiceValue;
    }

    public int getCurrentDiceValue() {
        return currentDiceValue;
    }

    public void setCurrentDiceValue(int value) {
        this.currentDiceValue = value;
    }

    public int getConsecutiveSixesCount() {
        return consecutiveSixesCount;
    }

    public void resetConsecutiveSixes() {
        consecutiveSixesCount = 0;
    }
}
