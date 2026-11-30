package com.ludubhai.game;

import com.ludubhai.game.engine.DiceManager;

import org.junit.Assert;
import org.junit.Test;

public class DiceManagerTest {

    @Test
    public void testDiceRollRange() {
        DiceManager diceManager = new DiceManager();
        for (int i = 0; i < 100; i++) {
            int roll = diceManager.roll();
            Assert.assertTrue(roll >= 1 && roll <= 6);
        }
    }

    @Test
    public void testConsecutiveSixesReset() {
        DiceManager diceManager = new DiceManager();
        diceManager.resetConsecutiveSixes();
        Assert.assertEquals(0, diceManager.getConsecutiveSixesCount());
    }
}
