package com.ludubhai.game.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.ludubhai.game.R;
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
import com.ludubhai.game.util.AdManager;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageHelper.applyLanguage(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        preferences = new GamePreferences(this);
        soundManager = SoundManager.getInstance(this);
        vibrationManager = new VibrationManager(this);

        initViews();
        initEngine();
        setupAdContainer();
    }

    private void initViews() {
        gameBoardView = findViewById(R.id.game_board_view);
        tvTurnHeader = findViewById(R.id.tv_turn_header);
        tvStatusMsg = findViewById(R.id.tv_status_msg);
        btnSoundToggle = findViewById(R.id.btn_sound_toggle);

        findViewById(R.id.btn_game_pause).setOnClickListener(v -> showPauseDialog());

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
        View.OnClickListener rollAction = v -> {
            if (engine != null && engine.getCurrentState() == GameEngine.State.WAIT_DICE_ROLL) {
                Player current = engine.getCurrentPlayer();
                if (current != null && !current.isComputer()) {
                    soundManager.playSound(SoundManager.Sound.DICE_ROLL);
                    vibrationManager.vibrateShort();
                    engine.rollDice();
                }
            }
        };

        btnRollRed.setOnClickListener(rollAction);
        diceRed.setOnClickListener(rollAction);

        btnRollGreen.setOnClickListener(rollAction);
        diceGreen.setOnClickListener(rollAction);

        btnRollBlue.setOnClickListener(rollAction);
        diceBlue.setOnClickListener(rollAction);

        btnRollYellow.setOnClickListener(rollAction);
        diceYellow.setOnClickListener(rollAction);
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

        // Check if user is online
        if (!NetworkUtils.isOnline(this)) {
            Toast.makeText(this, R.string.msg_offline_undo, Toast.LENGTH_LONG).show();
            return;
        }

        // Online -> Trigger AdMob Rewarded Ad then apply Undo!
        AdManager.showUndoRewardedAd(this, () -> {
            if (engine != null && engine.undoLastMove()) {
                updateTurnUI(engine.getCurrentPlayer());
                gameBoardView.invalidate();
                Toast.makeText(GameActivity.this, "Undo Successful!", Toast.LENGTH_SHORT).show();
            }
        });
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
        AdManager.loadBannerAd(this, adContainer);
    }

    @Override
    public void onTokenClick(Token token) {
        if (engine != null && engine.getCurrentState() == GameEngine.State.WAIT_TOKEN_SELECT) {
            Player current = engine.getCurrentPlayer();
            if (current != null) {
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
                    () -> engine.selectTokenToMove(token)
                );
            }
        }
    }

    // --- GAME ENGINE CALLBACKS ---
    @Override
    public void onDiceRolled(Player player, int diceValue, boolean extraTurn) {
        DiceView activeDice = getDiceViewForPlayer(player);

        if (activeDice != null) {
            activeDice.animateRoll(diceValue, () -> {
                if (extraTurn) {
                    tvStatusMsg.setText(getString(R.string.status_rolled_six));
                } else {
                    tvStatusMsg.setText(getString(R.string.status_select_token));
                }
                gameBoardView.invalidate();
            });
        } else {
            if (extraTurn) {
                tvStatusMsg.setText(getString(R.string.status_rolled_six));
            } else {
                tvStatusMsg.setText(getString(R.string.status_select_token));
            }
            gameBoardView.invalidate();
        }
    }

    @Override
    public void onTokenMoved(Player player, Token token, int fromStep, int toStep, boolean captured, boolean reachedHome) {
        if (captured) {
            soundManager.playSound(SoundManager.Sound.TOKEN_CAPTURE);
            vibrationManager.vibrateCapture();
            tvStatusMsg.setText(getString(R.string.status_captured));
        } else if (reachedHome) {
            soundManager.playSound(SoundManager.Sound.HOME_ENTER);
            vibrationManager.vibrateMedium();
            tvStatusMsg.setText(getString(R.string.status_reached_home));
        }

        gameBoardView.invalidate();
        GameStateManager.saveGame(this, engine);
    }

    @Override
    public void onTurnChanged(Player player) {
        updateTurnUI(player);
        gameBoardView.invalidate();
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
                finish();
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

        // Highlight Active Player's Quadrant Control and start Dice Idle Animation
        PlayerColor activeColor = player.getPlayerColor();

        setQuadrantControlState(llRedControl, diceRed, btnRollRed, btnUndoRed, activeColor == PlayerColor.RED, player.isComputer());
        setQuadrantControlState(llGreenControl, diceGreen, btnRollGreen, btnUndoGreen, activeColor == PlayerColor.GREEN, player.isComputer());
        setQuadrantControlState(llBlueControl, diceBlue, btnRollBlue, btnUndoBlue, activeColor == PlayerColor.BLUE, player.isComputer());
        setQuadrantControlState(llYellowControl, diceYellow, btnRollYellow, btnUndoYellow, activeColor == PlayerColor.YELLOW, player.isComputer());
    }

    private void setQuadrantControlState(View layout, DiceView diceView, MaterialButton rollBtn, ImageButton undoBtn, boolean isActive, boolean isComputer) {
        float alpha = isActive ? 1.0f : 0.35f;
        layout.setAlpha(alpha);

        rollBtn.setEnabled(isActive && !isComputer);
        undoBtn.setEnabled(isActive && !isComputer);
        diceView.setEnabled(isActive && !isComputer);

        diceView.setIdleActive(isActive && !isComputer && engine.getCurrentState() == GameEngine.State.WAIT_DICE_ROLL);
    }

    private void showPauseDialog() {
        PauseDialog dialog = new PauseDialog(this, new PauseDialog.PauseDialogListener() {
            @Override
            public void onResume() {}

            @Override
            public void onRestart() {
                if (engine != null) {
                    engine.restartGame();
                    updateTurnUI(engine.getCurrentPlayer());
                    gameBoardView.invalidate();
                }
            }

            @Override
            public void onQuit() {
                finish();
            }
        });
        dialog.show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        GameStateManager.saveGame(this, engine);
    }
}
