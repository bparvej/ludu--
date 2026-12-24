package com.ludubhai.game.engine;

import com.ludubhai.game.model.AIDifficulty;
import com.ludubhai.game.model.GameMode;
import com.ludubhai.game.model.Player;
import com.ludubhai.game.model.PlayerColor;
import com.ludubhai.game.model.Token;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GameEngine {

    public enum State {
        WAIT_DICE_ROLL,
        WAIT_TOKEN_SELECT,
        ANIMATING_MOVE,
        GAME_OVER
    }

    public interface GameEngineListener {
        void onDiceRolled(Player player, int diceValue, boolean extraTurn);
        void onTokenMoved(Player player, Token token, int fromStep, int toStep, Token capturedToken, boolean reachedHome);
        void onTurnChanged(Player player);
        void onNoValidMoves(Player player, int diceValue);
        void onThreeSixesPenalty(Player player);
        void onGameOver(List<Player> rankedPlayers);
    }

    private static final Set<Integer> SAFE_STEPS_52 = new HashSet<>(Arrays.asList(0, 8, 13, 21, 26, 34, 39, 47));

    private static class GameSnapshot {
        int currentPlayerIndex;
        State state;
        int diceValue;
        List<TokenSnapshot> tokenSnapshots = new ArrayList<>();

        static class TokenSnapshot {
            Token token;
            Token.State state;
            int stepPosition;
        }
    }

    private GameSnapshot lastSnapshot;

    private final GameMode gameMode;
    private final AIDifficulty aiDifficulty;
    private final GameRules rules;
    private final DiceManager diceManager;
    private final ComputerPlayer computerPlayer;

    private final List<Player> players = new ArrayList<>();
    private final List<Player> rankedFinishedPlayers = new ArrayList<>();

    private int currentPlayerIndex = 0;
    private State currentState = State.WAIT_DICE_ROLL;
    private GameEngineListener listener;

    private int nextRank = 1;

    public GameEngine(GameMode gameMode, int playerCount, AIDifficulty difficulty, GameRules rules) {
        this.gameMode = gameMode;
        this.aiDifficulty = difficulty;
        this.rules = rules;
        this.diceManager = new DiceManager();
        this.computerPlayer = new ComputerPlayer();

        initializePlayers(playerCount);
    }

    private void initializePlayers(int playerCount) {
        players.clear();
        PlayerColor[] colors = PlayerColor.values(); // RED (0), GREEN (1), YELLOW (2), BLUE (3)

        for (int i = 0; i < 4; i++) {
            PlayerColor color = colors[i];
            boolean isActive;
            if (playerCount == 2) {
                // Traditional 2-Player Ludo: Player 1 (Red 0) & Player 3 (Yellow 2) are active
                isActive = (i == 0 || i == 2);
            } else if (playerCount == 3) {
                // 3-Player Ludo: Player 1 (Red 0), Player 2 (Green 1), Player 3 (Yellow 2) are active
                isActive = (i == 0 || i == 1 || i == 2);
            } else {
                isActive = true;
            }

            boolean isComputer = (gameMode == GameMode.VS_COMPUTER && i > 0);
            String[] defaultNames = {"লাল মিয়া", "সবুজ মেথলী", "নয়া মিয়া", "চান মিয়া"};
            String defaultName = isComputer ? "Computer " + i : defaultNames[i];

            Player player = new Player(i, defaultName, color, isComputer);
            player.setActive(isActive);
            players.add(player);
        }

        // Set initial turn to first active player
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).isActive()) {
                currentPlayerIndex = i;
                break;
            }
        }
    }

    public void setListener(GameEngineListener listener) {
        this.listener = listener;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public Player getCurrentPlayer() {
        if (players.isEmpty()) return null;
        return players.get(currentPlayerIndex);
    }

    public State getCurrentState() {
        return currentState;
    }

    public void setCurrentState(State currentState) {
        this.currentState = currentState;
    }

    public DiceManager getDiceManager() {
        return diceManager;
    }

    public GameRules getRules() {
        return rules;
    }

    public AIDifficulty getAiDifficulty() {
        return aiDifficulty;
    }

    public void saveSnapshot() {
        GameSnapshot snapshot = new GameSnapshot();
        snapshot.currentPlayerIndex = this.currentPlayerIndex;
        snapshot.state = this.currentState;
        snapshot.diceValue = this.diceManager.getCurrentDiceValue();

        for (Player p : players) {
            for (Token t : p.getTokens()) {
                GameSnapshot.TokenSnapshot ts = new GameSnapshot.TokenSnapshot();
                ts.token = t;
                ts.state = t.getState();
                ts.stepPosition = t.getStepPosition();
                snapshot.tokenSnapshots.add(ts);
            }
        }
        this.lastSnapshot = snapshot;
    }

    public boolean canUndo() {
        return lastSnapshot != null;
    }

    public boolean undoLastMove() {
        if (lastSnapshot == null) return false;

        this.currentPlayerIndex = lastSnapshot.currentPlayerIndex;
        this.currentState = lastSnapshot.state;
        this.diceManager.setCurrentDiceValue(lastSnapshot.diceValue);

        for (GameSnapshot.TokenSnapshot ts : lastSnapshot.tokenSnapshots) {
            ts.token.setState(ts.state);
            ts.token.setStepPosition(ts.stepPosition);
            ts.token.setSelectable(false);
        }

        lastSnapshot = null;
        if (listener != null) {
            listener.onTurnChanged(getCurrentPlayer());
        }
        return true;
    }

    // --- DICE ROLL ACTION ---
    public void rollDice() {
        if (currentState != State.WAIT_DICE_ROLL) {
            return;
        }

        saveSnapshot();

        Player current = getCurrentPlayer();
        if (current == null || current.isFinished()) {
            advanceTurn();
            return;
        }

        int diceVal = diceManager.roll();

        // Check 3 consecutive 6s rule
        if (diceVal == 6 && rules.isMaxConsecutiveSixesRule() && diceManager.getConsecutiveSixesCount() == 3) {
            diceManager.resetConsecutiveSixes();
            if (listener != null) {
                listener.onThreeSixesPenalty(current);
            }
            advanceTurn();
            return;
        }

        List<Token> movableTokens = getMovableTokens(current, diceVal);

        if (listener != null) {
            listener.onDiceRolled(current, diceVal, diceVal == 6);
        }

        if (movableTokens.isEmpty()) {
            if (listener != null) {
                listener.onNoValidMoves(current, diceVal);
            }
            if (diceVal != 6) {
                diceManager.resetConsecutiveSixes();
                advanceTurn();
            } else {
                // Rolled a 6, gets another roll even with no valid moves
                currentState = State.WAIT_DICE_ROLL;
                triggerComputerIfNecessary();
            }
        } else {
            currentState = State.WAIT_TOKEN_SELECT;
            for (Token t : current.getTokens()) {
                t.setSelectable(movableTokens.contains(t));
            }
            triggerComputerIfNecessary();
        }
    }

    public List<Token> getMovableTokens(Player player, int diceValue) {
        List<Token> movable = new ArrayList<>();
        if (player == null || !player.isActive() || player.isFinished()) return movable;

        for (Token token : player.getTokens()) {
            if (token.isFinished()) continue;

            if (token.isInHomeBase()) {
                if (rules.isRequireSixToEnter()) {
                    if (diceValue == 6) movable.add(token);
                } else {
                    movable.add(token);
                }
            } else {
                int newStep = token.getStepPosition() + diceValue;
                if (newStep <= 56) {
                    movable.add(token);
                }
            }
        }
        return movable;
    }

    // --- TOKEN MOVE ACTION ---
    public boolean selectTokenToMove(Token token) {
        if (currentState != State.WAIT_TOKEN_SELECT) return false;

        Player current = getCurrentPlayer();
        if (current == null || !current.getTokens().contains(token) || !token.isSelectable()) {
            return false;
        }

        // Clear selectability
        for (Token t : current.getTokens()) {
            t.setSelectable(false);
        }

        int diceVal = diceManager.getCurrentDiceValue();
        int fromStep = token.getStepPosition();
        int toStep = (token.isInHomeBase()) ? 0 : (fromStep + diceVal);

        currentState = State.ANIMATING_MOVE;

        // Apply movement
        Token capturedToken = applyTokenMove(current, token, toStep);
        boolean captured = (capturedToken != null);
        boolean reachedHome = (toStep == 56);

        if (listener != null) {
            listener.onTokenMoved(current, token, fromStep, toStep, capturedToken, reachedHome);
        }

        // Check player victory
        if (current.checkAndUpdateFinishedState()) {
            current.setRank(nextRank++);
            rankedFinishedPlayers.add(current);
        }

        if (checkGameOver()) {
            currentState = State.GAME_OVER;
            if (listener != null) {
                listener.onGameOver(rankedFinishedPlayers);
            }
            return true;
        }

        // Determine if extra turn granted
        boolean extraTurn = (diceVal == 6) || (captured && rules.isExtraTurnOnCapture()) || (reachedHome && rules.isExtraTurnOnHomeReach());

        if (extraTurn) {
            currentState = State.WAIT_DICE_ROLL;
            triggerComputerIfNecessary();
        } else {
            diceManager.resetConsecutiveSixes();
            advanceTurn();
        }

        return true;
    }

    private Token applyTokenMove(Player player, Token token, int toStep) {
        Token capturedToken = null;

        if (token.isInHomeBase()) {
            token.setState(Token.State.ON_PATH);
            token.setStepPosition(0);
        } else {
            token.setStepPosition(toStep);
            if (toStep >= 51 && toStep <= 55) {
                token.setState(Token.State.IN_HOME_STRETCH);
            } else if (toStep == 56) {
                token.setState(Token.State.FINISHED);
            } else {
                token.setState(Token.State.ON_PATH);
            }
        }

        // Capture check if on main path
        if (token.getState() == Token.State.ON_PATH) {
            int mainPathIndex = getMainPathIndex(player.getPlayerColor(), token.getStepPosition());

            if (!SAFE_STEPS_52.contains(mainPathIndex)) {
                List<Token> opponentsOnCell = getOpponentTokensOnMainPath(player, mainPathIndex);
                if (opponentsOnCell.size() == 1) {
                    capturedToken = opponentsOnCell.get(0);
                    capturedToken.resetToHome();
                }
            }
        }

        return capturedToken;
    }

    public int getMainPathIndex(PlayerColor color, int stepPosition) {
        if (stepPosition < 0 || stepPosition > 50) return -1;
        return (color.getStartStepIndex() + stepPosition) % 52;
    }

    private List<Token> getOpponentTokensOnMainPath(Player currentPlayer, int mainPathIndex) {
        List<Token> list = new ArrayList<>();
        for (Player p : players) {
            if (p == currentPlayer || !p.isActive() || p.isFinished()) continue;
            for (Token t : p.getTokens()) {
                if (t.getState() == Token.State.ON_PATH) {
                    int pathIndex = getMainPathIndex(p.getPlayerColor(), t.getStepPosition());
                    if (pathIndex == mainPathIndex) {
                        list.add(t);
                    }
                }
            }
        }
        return list;
    }

    public boolean willCaptureOpponent(Player player, Token token, int diceValue) {
        int targetStep = token.isInHomeBase() ? 0 : (token.getStepPosition() + diceValue);
        if (targetStep > 50) return false;

        int mainPathIndex = getMainPathIndex(player.getPlayerColor(), targetStep);
        if (SAFE_STEPS_52.contains(mainPathIndex)) return false;

        return getOpponentTokensOnMainPath(player, mainPathIndex).size() == 1;
    }

    public boolean willLandOnSafeZone(Player player, Token token, int diceValue) {
        int targetStep = token.isInHomeBase() ? 0 : (token.getStepPosition() + diceValue);
        if (targetStep > 50) return false;
        int mainPathIndex = getMainPathIndex(player.getPlayerColor(), targetStep);
        return SAFE_STEPS_52.contains(mainPathIndex);
    }

    public boolean isTokenInDanger(Player player, Token token) {
        if (token.getState() != Token.State.ON_PATH) return false;
        int currentPathIndex = getMainPathIndex(player.getPlayerColor(), token.getStepPosition());
        if (SAFE_STEPS_52.contains(currentPathIndex)) return false;

        for (Player opp : players) {
            if (opp == player || !opp.isActive() || opp.isFinished()) continue;
            for (Token oppToken : opp.getTokens()) {
                if (oppToken.getState() == Token.State.ON_PATH) {
                    int oppIndex = getMainPathIndex(opp.getPlayerColor(), oppToken.getStepPosition());
                    int dist = (currentPathIndex - oppIndex + 52) % 52;
                    if (dist >= 1 && dist <= 6) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public void advanceTurn() {
        if (checkGameOver()) {
            currentState = State.GAME_OVER;
            if (listener != null) listener.onGameOver(rankedFinishedPlayers);
            return;
        }

        do {
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        } while (!getCurrentPlayer().isActive() || getCurrentPlayer().isFinished());

        diceManager.resetConsecutiveSixes();
        currentState = State.WAIT_DICE_ROLL;

        if (listener != null) {
            listener.onTurnChanged(getCurrentPlayer());
        }

        triggerComputerIfNecessary();
    }

    public ComputerPlayer getComputerPlayer() {
        return computerPlayer;
    }

    public void triggerComputerIfNecessary() {
        // Handled asynchronously in GameActivity for smooth animated UI flow
    }

    private boolean checkGameOver() {
        int activeUnfinishedCount = 0;
        for (Player p : players) {
            if (p.isActive() && !p.isFinished()) {
                activeUnfinishedCount++;
            }
        }
        return activeUnfinishedCount <= 1;
    }

    public void restartGame() {
        nextRank = 1;
        rankedFinishedPlayers.clear();
        for (Player p : players) {
            p.resetTokens();
        }
        currentPlayerIndex = 0;
        diceManager.resetConsecutiveSixes();
        currentState = State.WAIT_DICE_ROLL;
        if (listener != null) {
            listener.onTurnChanged(getCurrentPlayer());
        }
    }
}
