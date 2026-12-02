package com.ludubhai.game;

import com.ludubhai.game.engine.ComputerPlayer;
import com.ludubhai.game.engine.GameEngine;
import com.ludubhai.game.engine.GameRules;
import com.ludubhai.game.model.AIDifficulty;
import com.ludubhai.game.model.GameMode;
import com.ludubhai.game.model.Player;
import com.ludubhai.game.model.Token;

import org.junit.Assert;
import org.junit.Test;

import java.util.List;

public class ComputerPlayerTest {

    @Test
    public void testAiSelectsToken() {
        GameEngine engine = new GameEngine(GameMode.VS_COMPUTER, 2, AIDifficulty.MEDIUM, new GameRules());
        ComputerPlayer computer = new ComputerPlayer();

        Player player = engine.getPlayers().get(2); // Computer Player 3 (Yellow, Active)
        Assert.assertTrue(player.isActive());

        List<Token> movable = engine.getMovableTokens(player, 6);

        Token chosen = computer.selectTokenToMove(player, movable, 6, AIDifficulty.MEDIUM, engine);
        Assert.assertNotNull(chosen);
        Assert.assertTrue(movable.contains(chosen));
    }
}
