package com.ludubhai.game.ui;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.PointF;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.ludubhai.game.R;
import com.ludubhai.game.ads.AdManager;
import com.ludubhai.game.engine.GameEngine;
import com.ludubhai.game.engine.GameRules;
import com.ludubhai.game.engine.GameStateManager;
import com.ludubhai.game.model.AIDifficulty;
import com.ludubhai.game.model.GameMode;
import com.ludubhai.game.model.Player;
import com.ludubhai.game.model.PlayerColor;
import com.ludubhai.game.model.Token;
import com.ludubhai.game.ui.view.DiceView;
import com.ludubhai.game.ui.view.GameBoardView;
import com.ludubhai.game.util.GamePreferences;
import com.ludubhai.game.util.LanguageHelper;
import com.ludubhai.game.util.NetworkUtils;
import com.ludubhai.game.util.SoundManager;
import com.ludubhai.game.util.VibrationManager;

import java.util.List;

public class GameActivity extends AppCompatActivity implements GameEngine.GameEngineListener, GameBoardView.OnTokenClickListener {

    private GameEngine engine;
    private GameBoardView gameBoardView;
    private TextView tvTurnHeader;
    private TextView tvStatusMsg;
    private ImageButton btnSoundToggle;

    // Quadrant Dice Controls
    private View llRedControl, llGreenControl, llBlueControl, llYellowControl;
    private DiceView diceRed, diceGreen, diceBlue, diceYellow;
    private MaterialButton btnRollRed, btnRollGreen, btnRollBlue, btnRollYellow;
    private ImageButton btnUndoRed, btnUndoGreen, btnUndoBlue, btnUndoYellow;

    private GamePreferences preferences;
    private SoundManager soundManager;
    private VibrationManager vibrationManager;
    private Dialog activeLeaveDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageHelper.applyLanguage(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
        com.ludubhai.game.util.SafeAreaUtils.applySafeArea(this);

        preferences = new GamePreferences(this);
        soundManager = SoundManager.getInstance(this);
        vibrationManager = new VibrationManager(this);

        initViews();
        initEngine();
        setupAdContainer();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showLeaveGameDialog();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        com.ludubhai.game.theme.GameThemeManager.getInstance(this).reloadThemes();
        if (gameBoardView != null) gameBoardView.invalidate();
        if (diceRed != null) diceRed.invalidate();
        if (diceGreen != null) diceGreen.invalidate();
        if (diceYellow != null) diceYellow.invalidate();
        if (diceBlue != null) diceBlue.invalidate();
        com.ludubhai.game.util.BgmManager.getInstance(this).startBgm();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        com.ludubhai.game.util.BgmManager.getInstance(this).stopBgm();
    }

    private void initViews() {
        gameBoardView = findViewById(R.id.game_board_view);
        tvTurnHeader = findViewById(R.id.tv_turn_header);
        tvStatusMsg = findViewById(R.id.tv_status_msg);
        btnSoundToggle = findViewById(R.id.btn_sound_toggle);

        findViewById(R.id.btn_game_pause).setOnClickListener(v -> showLeaveGameDialog());

        btnSoundToggle.setOnClickListener(v -> {
            boolean current = preferences.isSoundEnabled();
            preferences.setSoundEnabled(!current);
            updateSoundIcon();
        });
        updateSoundIcon();

        // Red Controls
        llRedControl = findViewById(R.id.ll_red_control);
        diceRed = findViewById(R.id.dice_red);
        btnRollRed = findViewById(R.id.btn_roll_red);
        btnUndoRed = findViewById(R.id.btn_undo_red);

        // Green Controls
        llGreenControl = findViewById(R.id.ll_green_control);
        diceGreen = findViewById(R.id.dice_green);
        btnRollGreen = findViewById(R.id.btn_roll_green);
        btnUndoGreen = findViewById(R.id.btn_undo_green);

        // Blue Controls
        llBlueControl = findViewById(R.id.ll_blue_control);
        diceBlue = findViewById(R.id.dice_blue);
        btnRollBlue = findViewById(R.id.btn_roll_blue);
        btnUndoBlue = findViewById(R.id.btn_undo_blue);

        // Yellow Controls
        llYellowControl = findViewById(R.id.ll_yellow_control);
        diceYellow = findViewById(R.id.dice_yellow);
        btnRollYellow = findViewById(R.id.btn_roll_yellow);
        btnUndoYellow = findViewById(R.id.btn_undo_yellow);

        setupRollListeners();
        setupUndoListeners();

        gameBoardView.setOnTokenClickListener(this);
    }

    private void setupRollListeners() {
        btnRollRed.setOnClickListener(createRollListener(PlayerColor.RED));
        diceRed.setOnClickListener(createRollListener(PlayerColor.RED));

        btnRollGreen.setOnClickListener(createRollListener(PlayerColor.GREEN));
        diceGreen.setOnClickListener(createRollListener(PlayerColor.GREEN));

        btnRollBlue.setOnClickListener(createRollListener(PlayerColor.BLUE));
        diceBlue.setOnClickListener(createRollListener(PlayerColor.BLUE));

        btnRollYellow.setOnClickListener(createRollListener(PlayerColor.YELLOW));
        diceYellow.setOnClickListener(createRollListener(PlayerColor.YELLOW));
    }

    private View.OnClickListener createRollListener(PlayerColor color) {
        return v -> {
            if (engine != null && engine.getCurrentState() == GameEngine.State.WAIT_DICE_ROLL) {
                Player current = engine.getCurrentPlayer();
                if (current != null && current.isActive() && !current.isComputer() && current.getPlayerColor() == color) {
                    soundManager.playSound(SoundManager.Sound.DICE_ROLL);
                    vibrationManager.vibrateShort();
                    engine.rollDice();
                }
            }
        };
    }

    private void setupUndoListeners() {
        View.OnClickListener undoAction = v -> handleUndoClick();

        btnUndoRed.setOnClickListener(undoAction);
        btnUndoGreen.setOnClickListener(undoAction);
        btnUndoBlue.setOnClickListener(undoAction);
        btnUndoYellow.setOnClickListener(undoAction);
    }

    private void handleUndoClick() {
        if (engine == null || !engine.canUndo()) {
            Toast.makeText(this, R.string.msg_no_undo_available, Toast.LENGTH_SHORT).show();
            return;
        }

        if (engine.getCurrentState() == GameEngine.State.ANIMATING_MOVE || engine.getCurrentState() == GameEngine.State.GAME_OVER) {
            return;
        }

        UndoAdDialog dialog = new UndoAdDialog(this, new UndoAdDialog.UndoAdDialogListener() {
            @Override
            public void onWatchAd() {
                if (!NetworkUtils.isOnline(GameActivity.this)) {
                    Toast.makeText(GameActivity.this, R.string.msg_offline_undo, Toast.LENGTH_LONG).show();
                    return;
                }

                AdManager.getInstance().showRewardedAd(GameActivity.this, (event, message) -> {
                    if (event == AdManager.AdEvent.REWARD_EARNED) {
                        runOnUiThread(() -> {
                            if (engine != null && engine.undoLastMove()) {
                                updateTurnUI(engine.getCurrentPlayer());
                                gameBoardView.invalidate();
                                Toast.makeText(GameActivity.this, "Undo Successful!", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else if (event == AdManager.AdEvent.AD_FAILED_TO_LOAD || event == AdManager.AdEvent.AD_FAILED_TO_SHOW) {
                        runOnUiThread(() -> Toast.makeText(GameActivity.this, "Ad unavailable. Please try again later.", Toast.LENGTH_SHORT).show());
                    }
                });
            }

            @Override
            public void onCancel() {}
        });
        dialog.show();
    }

    private void updateSoundIcon() {
        boolean enabled = preferences.isSoundEnabled();
        btnSoundToggle.setImageResource(enabled ? android.R.drawable.ic_lock_silent_mode_off : android.R.drawable.ic_lock_silent_mode);
    }

    private void initEngine() {
        String modeStr = getIntent().getStringExtra("game_mode");
        GameMode mode = (modeStr != null && modeStr.equals(GameMode.VS_COMPUTER.name()))
                ? GameMode.VS_COMPUTER
                : GameMode.LOCAL_MULTIPLAYER;

        int playerCount = getIntent().getIntExtra("player_count", 2);

        String diffStr = getIntent().getStringExtra("ai_difficulty");
        AIDifficulty difficulty = AIDifficulty.MEDIUM;
        if (diffStr != null) {
            try { difficulty = AIDifficulty.valueOf(diffStr); } catch (Exception ignored) {}
        }

        GameRules rules = GameRules.fromPreferences(preferences);

        engine = new GameEngine(mode, playerCount, difficulty, rules);
        engine.setListener(this);

        for (int i = 0; i < engine.getPlayers().size(); i++) {
            Player p = engine.getPlayers().get(i);
            String customName = preferences.getPlayerName(i, p.getName());
            p.setName(customName);
        }

        gameBoardView.setGameEngine(engine);
        updateTurnUI(engine.getCurrentPlayer());
    }

    private void setupAdContainer() {
        ViewGroup adContainer = findViewById(R.id.ad_game_container);
        AdManager.getInstance().loadBannerAd(this, adContainer);
    }

    @Override
    public void onTokenClick(Token token) {
        if (engine != null && engine.getCurrentState() == GameEngine.State.WAIT_TOKEN_SELECT) {
            Player current = engine.getCurrentPlayer();
            if (current != null && current.isActive()) {
                int fromStep = token.getStepPosition();
                int diceVal = engine.getDiceManager().getCurrentDiceValue();
                int toStep = token.isInHomeBase() ? 0 : (fromStep + diceVal);

                // Animate Token Movement Step-by-Step!
                gameBoardView.animateTokenStepByStep(
                    token,
                    current.getPlayerColor(),
                    fromStep,
                    toStep,
                    () -> soundManager.playSound(SoundManager.Sound.TOKEN_MOVE),
                    () -> {
                        engine.selectTokenToMove(token);
                        if (engine.getCurrentState() == GameEngine.State.WAIT_DICE_ROLL) {
                            updateTurnUI(engine.getCurrentPlayer());
                            triggerComputerTurnIfNeeded();
                        }
                    }
                );
            }
        }
    }

    // --- GAME ENGINE CALLBACKS ---
    @Override
    public void onDiceRolled(Player player, int diceValue, boolean extraTurn) {
        DiceView activeDice = getDiceViewForPlayer(player);

        Runnable afterRollAction = () -> {
            List<Token> movables = engine.getMovableTokens(player, diceValue);

            if (movables.isEmpty()) {
                // AUTO-SHIFT TURN WHEN NO MOVES LEFT
                tvStatusMsg.setText(getString(R.string.status_no_valid_moves));
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    if (engine != null) {
                        if (extraTurn) {
                            engine.setCurrentState(GameEngine.State.WAIT_DICE_ROLL);
                            updateTurnUI(engine.getCurrentPlayer());
                            triggerComputerTurnIfNeeded();
                        } else {
                            engine.advanceTurn();
                        }
                    }
                }, 450);
            } else if (player.isComputer()) {
                // COMPUTER AI TOKEN SELECTION
                tvStatusMsg.setText(getString(R.string.status_select_token));
                Token chosen = engine.getComputerPlayer().selectTokenToMove(player, movables, diceValue, engine.getAiDifficulty(), engine);
                if (chosen != null) {
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        if (engine != null && engine.getCurrentState() == GameEngine.State.WAIT_TOKEN_SELECT) {
                            onTokenClick(chosen);
                        }
                    }, 300);
                }
            } else if (movables.size() == 1) {
                // AUTO-MOVE SINGLE VALID TOKEN FOR HUMAN
                tvStatusMsg.setText(getString(R.string.status_select_token));
                Token singleToken = movables.get(0);
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    if (engine != null && engine.getCurrentState() == GameEngine.State.WAIT_TOKEN_SELECT) {
                        onTokenClick(singleToken);
                    }
                }, 250);
            } else {
                if (extraTurn) {
                    tvStatusMsg.setText(getString(R.string.status_rolled_six));
                } else {
                    tvStatusMsg.setText(getString(R.string.status_select_token));
                }
            }
            gameBoardView.invalidate();
        };

        if (activeDice != null) {
            activeDice.animateRoll(diceValue, afterRollAction);
        } else {
            afterRollAction.run();
        }
    }

    @Override
    public void onTokenMoved(Player player, Token token, int fromStep, int toStep, Token capturedToken, boolean reachedHome) {
        if (capturedToken != null) {
            vibrationManager.vibrateCapture();
            tvStatusMsg.setText(getString(R.string.status_captured));
            PointF capturePos = gameBoardView.getMainPathCoord(player.getPlayerColor(), toStep);
            gameBoardView.animateCapturedTokenReturn(capturedToken, capturePos, () -> soundManager.playSound(SoundManager.Sound.TOKEN_CAPTURE), null);
        } else if (reachedHome) {
            soundManager.playSound(SoundManager.Sound.HOME_ENTER);
            vibrationManager.vibrateMedium();
            tvStatusMsg.setText(getString(R.string.status_reached_home));
            PointF homeGoal = gameBoardView.getHomeGoalCoord(player.getPlayerColor());
            gameBoardView.triggerHomeFlare(homeGoal, Color.parseColor(player.getPlayerColor().getColorHex()));
            gameBoardView.triggerHomeEmoji(homeGoal);
        }

        gameBoardView.invalidate();
        GameStateManager.saveGame(this, engine);
    }

    @Override
    public void onTurnChanged(Player player) {
        updateTurnUI(player);
        gameBoardView.invalidate();
        triggerComputerTurnIfNeeded();
    }

    private void triggerComputerTurnIfNeeded() {
        if (engine == null || engine.getCurrentState() == GameEngine.State.GAME_OVER) return;

        Player current = engine.getCurrentPlayer();
        if (current != null && current.isActive() && current.isComputer() && !current.isFinished()) {
            if (engine.getCurrentState() == GameEngine.State.WAIT_DICE_ROLL) {
                updateTurnUI(current);
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    if (engine != null && engine.getCurrentPlayer() == current && engine.getCurrentState() == GameEngine.State.WAIT_DICE_ROLL) {
                        soundManager.playSound(SoundManager.Sound.DICE_ROLL);
                        vibrationManager.vibrateShort();
                        engine.rollDice();
                    }
                }, 400);
            }
        }
    }

    @Override
    public void onNoValidMoves(Player player, int diceValue) {
        tvStatusMsg.setText(getString(R.string.status_no_valid_moves));
        gameBoardView.invalidate();
    }

    @Override
    public void onThreeSixesPenalty(Player player) {
        tvStatusMsg.setText(getString(R.string.status_three_sixes));
        gameBoardView.invalidate();
    }

    @Override
    public void onGameOver(List<Player> rankedPlayers) {
        soundManager.playSound(SoundManager.Sound.WIN_GAME);
        vibrationManager.vibrateWin();
        gameBoardView.triggerVictoryCelebration();
        GameStateManager.clearSavedGame(this);

        GameResultDialog dialog = new GameResultDialog(this, rankedPlayers, new GameResultDialog.GameResultListener() {
            @Override
            public void onPlayAgain() {
                if (engine != null) {
                    engine.restartGame();
                    updateTurnUI(engine.getCurrentPlayer());
                    gameBoardView.invalidate();
                }
            }

            @Override
            public void onMainMenu() {
                AdManager.getInstance().showInterstitialAd(GameActivity.this, GameActivity.this::finish);
            }
        });
        dialog.show();
    }

    private DiceView getDiceViewForPlayer(Player player) {
        if (player == null) return diceRed;
        switch (player.getPlayerColor()) {
            case RED: return diceRed;
            case GREEN: return diceGreen;
            case YELLOW: return diceYellow;
            case BLUE: return diceBlue;
            default: return diceRed;
        }
    }

    private void updateTurnUI(Player player) {
        if (player == null) return;

        tvTurnHeader.setText(getString(R.string.current_turn, player.getName()));
        tvTurnHeader.setTextColor(Color.parseColor(player.getPlayerColor().getColorHex()));
        tvStatusMsg.setText(getString(R.string.status_roll_dice));

        Player playerRed = engine.getPlayers().get(0);
        Player playerGreen = engine.getPlayers().get(1);
        Player playerYellow = engine.getPlayers().get(2);
        Player playerBlue = engine.getPlayers().get(3);

        PlayerColor activeColor = player.getPlayerColor();

        setQuadrantControlState(llRedControl, diceRed, btnRollRed, btnUndoRed, activeColor == PlayerColor.RED, player.isComputer(), playerRed.isActive());
        setQuadrantControlState(llGreenControl, diceGreen, btnRollGreen, btnUndoGreen, activeColor == PlayerColor.GREEN, player.isComputer(), playerGreen.isActive());
        setQuadrantControlState(llBlueControl, diceBlue, btnRollBlue, btnUndoBlue, activeColor == PlayerColor.BLUE, player.isComputer(), playerBlue.isActive());
        setQuadrantControlState(llYellowControl, diceYellow, btnRollYellow, btnUndoYellow, activeColor == PlayerColor.YELLOW, player.isComputer(), playerYellow.isActive());
    }

    private void setQuadrantControlState(View layout, DiceView diceView, MaterialButton rollBtn, ImageButton undoBtn, boolean isActiveTurn, boolean isComputer, boolean isPlayerActive) {
        if (!isPlayerActive) {
            layout.setVisibility(View.GONE);
            return;
        }

        layout.setVisibility(View.VISIBLE);
        float alpha = isActiveTurn ? 1.0f : 0.35f;
        layout.setAlpha(alpha);

        boolean canRoll = isActiveTurn && !isComputer && engine.getCurrentState() == GameEngine.State.WAIT_DICE_ROLL;
        rollBtn.setEnabled(canRoll);
        diceView.setEnabled(canRoll);
        undoBtn.setEnabled(isActiveTurn && !isComputer && engine.getCurrentState() != GameEngine.State.ANIMATING_MOVE);

        diceView.setIdleActive(canRoll);
    }

    private void showLeaveGameDialog() {
        if (activeLeaveDialog != null && activeLeaveDialog.isShowing()) return;
        if (engine == null || engine.getCurrentState() == GameEngine.State.GAME_OVER) {
            finish();
            return;
        }

        PauseDialog dialog = new PauseDialog(this, new PauseDialog.PauseDialogListener() {
            @Override
            public void onResume() {
                activeLeaveDialog = null;
            }

            @Override
            public void onRestart() {
                activeLeaveDialog = null;
                if (engine != null) {
                    engine.restartGame();
                    updateTurnUI(engine.getCurrentPlayer());
                    gameBoardView.invalidate();
                }
            }

            @Override
            public void onQuit() {
                activeLeaveDialog = null;
                GameStateManager.clearSavedGame(GameActivity.this);
                AdManager.getInstance().showInterstitialAd(GameActivity.this, GameActivity.this::finish);
            }
        });
        activeLeaveDialog = dialog;
        dialog.show();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        showLeaveGameDialog();
    }

    @Override
    protected void onPause() {
        super.onPause();
        com.ludubhai.game.util.BgmManager.getInstance(this).pauseBgm();
        GameStateManager.saveGame(this, engine);
    }
}
