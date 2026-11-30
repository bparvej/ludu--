package com.ludubhai.game.engine;

import com.ludubhai.game.util.GamePreferences;

public class GameRules {
    private boolean requireSixToEnter;
    private boolean maxConsecutiveSixesRule;
    private boolean extraTurnOnCapture;
    private boolean extraTurnOnHomeReach;

    public GameRules() {
        this.requireSixToEnter = true;
        this.maxConsecutiveSixesRule = true;
        this.extraTurnOnCapture = true;
        this.extraTurnOnHomeReach = true;
    }

    public static GameRules fromPreferences(GamePreferences prefs) {
        GameRules rules = new GameRules();
        rules.setRequireSixToEnter(prefs.isRuleEntrySix());
        rules.setMaxConsecutiveSixesRule(prefs.isRuleMaxSixes());
        rules.setExtraTurnOnCapture(prefs.isRuleExtraTurnCapture());
        rules.setExtraTurnOnHomeReach(prefs.isRuleExtraTurnHome());
        return rules;
    }

    public boolean isRequireSixToEnter() {
        return requireSixToEnter;
    }

    public void setRequireSixToEnter(boolean requireSixToEnter) {
        this.requireSixToEnter = requireSixToEnter;
    }

    public boolean isMaxConsecutiveSixesRule() {
        return maxConsecutiveSixesRule;
    }

    public void setMaxConsecutiveSixesRule(boolean maxConsecutiveSixesRule) {
        this.maxConsecutiveSixesRule = maxConsecutiveSixesRule;
    }

    public boolean isExtraTurnOnCapture() {
        return extraTurnOnCapture;
    }

    public void setExtraTurnOnCapture(boolean extraTurnOnCapture) {
        this.extraTurnOnCapture = extraTurnOnCapture;
    }

    public boolean isExtraTurnOnHomeReach() {
        return extraTurnOnHomeReach;
    }

    public void setExtraTurnOnHomeReach(boolean extraTurnOnHomeReach) {
        this.extraTurnOnHomeReach = extraTurnOnHomeReach;
    }
}
