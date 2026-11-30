package com.ludubhai.game.engine;

import com.ludubhai.game.model.AIDifficulty;
import com.ludubhai.game.model.Player;
import com.ludubhai.game.model.Token;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ComputerPlayer {
    private final Random random = new Random();

    public Token selectTokenToMove(Player computerPlayer, List<Token> movableTokens, int diceValue, AIDifficulty difficulty, GameEngine engine) {
        if (movableTokens == null || movableTokens.isEmpty()) {
            return null;
        }

        if (movableTokens.size() == 1) {
            return movableTokens.get(0);
        }

        switch (difficulty) {
            case EASY:
                return selectEasy(movableTokens);
            case HARD:
                return selectHard(computerPlayer, movableTokens, diceValue, engine);
            case MEDIUM:
            default:
                return selectMedium(computerPlayer, movableTokens, diceValue, engine);
        }
    }

    private Token selectEasy(List<Token> movableTokens) {
        return movableTokens.get(random.nextInt(movableTokens.size()));
    }

    private Token selectMedium(Player player, List<Token> movableTokens, int diceValue, GameEngine engine) {
        // Priority 1: Capture opponent token
        for (Token token : movableTokens) {
            if (engine.willCaptureOpponent(player, token, diceValue)) {
                return token;
            }
        }

        // Priority 2: Move token into final Home
        for (Token token : movableTokens) {
            if (token.getStepPosition() + diceValue == 56) {
                return token;
            }
        }

        // Priority 3: Bring new token out of Home Base if dice == 6
        if (diceValue == 6) {
            for (Token token : movableTokens) {
                if (token.isInHomeBase()) {
                    return token;
                }
            }
        }

        // Priority 4: Land on safe star cell
        for (Token token : movableTokens) {
            if (engine.willLandOnSafeZone(player, token, diceValue)) {
                return token;
            }
        }

        // Default: Move the token furthest along the board
        Token bestToken = movableTokens.get(0);
        for (Token token : movableTokens) {
            if (token.getStepPosition() > bestToken.getStepPosition()) {
                bestToken = token;
            }
        }
        return bestToken;
    }

    private Token selectHard(Player player, List<Token> movableTokens, int diceValue, GameEngine engine) {
        Token bestToken = null;
        double maxScore = -999999;

        for (Token token : movableTokens) {
            double score = 0;

            // Capture opponent: Huge reward (+1000)
            if (engine.willCaptureOpponent(player, token, diceValue)) {
                score += 1000;
            }

            // Reach final home: High reward (+800)
            if (token.getStepPosition() + diceValue == 56) {
                score += 800;
            }

            // Exit base on 6: Good reward (+500)
            if (token.isInHomeBase() && diceValue == 6) {
                score += 500;
            }

            // Land on safe zone: Good reward (+300)
            if (engine.willLandOnSafeZone(player, token, diceValue)) {
                score += 300;
            }

            // Escape danger zone: Reward (+200)
            if (engine.isTokenInDanger(player, token)) {
                score += 200;
            }

            // Distance bonus: Further tokens prioritized
            score += token.getStepPosition() * 5;

            if (score > maxScore) {
                maxScore = score;
                bestToken = token;
            }
        }

        return bestToken != null ? bestToken : movableTokens.get(0);
    }
}
