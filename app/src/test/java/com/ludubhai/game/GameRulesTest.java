package com.ludubhai.game;

import com.ludubhai.game.engine.GameRules;

import org.junit.Assert;
import org.junit.Test;

public class GameRulesTest {

    @Test
    public void testDefaultGameRules() {
        GameRules rules = new GameRules();
        Assert.assertTrue(rules.isRequireSixToEnter());
        Assert.assertTrue(rules.isMaxConsecutiveSixesRule());
        Assert.assertTrue(rules.isExtraTurnOnCapture());
        Assert.assertTrue(rules.isExtraTurnOnHomeReach());
    }

    @Test
    public void testCustomGameRules() {
        GameRules rules = new GameRules();
        rules.setRequireSixToEnter(false);
        rules.setMaxConsecutiveSixesRule(false);

        Assert.assertFalse(rules.isRequireSixToEnter());
        Assert.assertFalse(rules.isMaxConsecutiveSixesRule());
    }
}
