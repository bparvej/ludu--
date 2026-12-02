package com.ludubhai.game;

import com.ludubhai.game.engine.GameEngine;
import com.ludubhai.game.engine.GameRules;
import com.ludubhai.game.model.AIDifficulty;
import com.ludubhai.game.model.GameMode;
import com.ludubhai.game.model.Player;
import com.ludubhai.game.model.Token;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

public class GameEngineTest {

    private GameEngine engine;

    @Before
    public void setUp() {
        GameRules rules = new GameRules();
        engine = new GameEngine(GameMode.LOCAL_MULTIPLAYER, 2, AIDifficulty.MEDIUM, rules);
    }

    @Test
    public void testPlayerInitialization() {
        List<Player> players = engine.getPlayers();
        Assert.assertEquals(4, players.size()); // 4 quadrant slots
        Assert.assertTrue(players.get(0).isActive()); // Player 1 (Red) Active
        Assert.assertFalse(players.get(1).isActive()); // Player 2 (Green) Inactive
        Assert.assertTrue(players.get(2).isActive()); // Player 3 (Yellow) Active
        Assert.assertFalse(players.get(3).isActive()); // Player 4 (Blue) Inactive
    }

    @Test
    public void testInitialTokenStateInHomeBase() {
        Player player1 = engine.getPlayers().get(0);
        for (Token t : player1.getTokens()) {
            Assert.assertTrue(t.isInHomeBase());
            Assert.assertEquals(-1, t.getStepPosition());
        }
    }

    @Test
    public void testMovableTokensWithSix() {
        Player player1 = engine.getPlayers().get(0);
        List<Token> movableOn6 = engine.getMovableTokens(player1, 6);
        Assert.assertEquals(4, movableOn6.size());

        List<Token> movableOn5 = engine.getMovableTokens(player1, 5);
        Assert.assertEquals(0, movableOn5.size());
    }

    @Test
    public void testMainPathCoordinatesMapping() {
        int indexRedStart = engine.getMainPathIndex(engine.getPlayers().get(0).getPlayerColor(), 0);
        Assert.assertEquals(0, indexRedStart);

        int indexYellowStart = engine.getMainPathIndex(engine.getPlayers().get(2).getPlayerColor(), 0);
        Assert.assertEquals(26, indexYellowStart);
    }
}
