package com.ludubhai.game.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.AdapterView;
import android.widget.Toast;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.ludubhai.game.R;
import com.ludubhai.game.ads.AdManager;
import com.ludubhai.game.theme.BoardTheme;
import com.ludubhai.game.theme.DiceTheme;
import com.ludubhai.game.theme.GameThemeManager;
import com.ludubhai.game.theme.TokenTheme;
import com.ludubhai.game.util.BgmManager;
import com.ludubhai.game.util.GamePreferences;
import com.ludubhai.game.util.LanguageHelper;
import com.ludubhai.game.util.NetworkUtils;
import com.ludubhai.game.util.SoundManager;

public class SettingsActivity extends AppCompatActivity {

    private GamePreferences preferences;
    private SoundManager soundManager;
    private BgmManager bgmManager;

    private Spinner spinnerBoardTheme;
    private Spinner spinnerTokenTheme;
    private Spinner spinnerDiceTheme;

    private SwitchMaterial switchAnimationsEnabled;
    private ChipGroup cgMovementSpeed;
    private SwitchMaterial switchDiceAnimation;
    private SwitchMaterial switchParticleEffects;

    private SwitchMaterial switchSound;
    private SeekBar sbSfxVolume;
    private SwitchMaterial switchBgm;
    private SeekBar sbBgmVolume;

    private SwitchMaterial switchVibration;

    private SwitchMaterial switchRuleEntrySix;
    private SwitchMaterial switchRuleMaxSixes;
    private SwitchMaterial switchRuleExtraCapture;
    private SwitchMaterial switchRuleExtraHome;

    private MaterialButton btnResetDefaults;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageHelper.applyLanguage(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        com.ludubhai.game.util.SafeAreaUtils.applySafeArea(this);

        preferences = new GamePreferences(this);
        soundManager = SoundManager.getInstance(this);
        bgmManager = BgmManager.getInstance(this);

        initViews();
        setupSpinners();
        loadSettings();
        setupListeners();
    }

    private void initViews() {
        findViewById(R.id.btn_settings_back).setOnClickListener(v -> finish());

        spinnerBoardTheme = findViewById(R.id.spinner_board_theme);
        spinnerTokenTheme = findViewById(R.id.spinner_token_theme);
        spinnerDiceTheme = findViewById(R.id.spinner_dice_theme);

        switchAnimationsEnabled = findViewById(R.id.switch_animations_enabled);
        cgMovementSpeed = findViewById(R.id.cg_movement_speed);
        switchDiceAnimation = findViewById(R.id.switch_dice_animation);
        switchParticleEffects = findViewById(R.id.switch_particle_effects);

        switchSound = findViewById(R.id.switch_sound);
        sbSfxVolume = findViewById(R.id.sb_sfx_volume);
        switchBgm = findViewById(R.id.switch_bgm);
        sbBgmVolume = findViewById(R.id.sb_bgm_volume);

        switchVibration = findViewById(R.id.switch_vibration);

        switchRuleEntrySix = findViewById(R.id.switch_rule_entry_six);
        switchRuleMaxSixes = findViewById(R.id.switch_rule_max_sixes);
        switchRuleExtraCapture = findViewById(R.id.switch_rule_extra_capture);
        switchRuleExtraHome = findViewById(R.id.switch_rule_extra_home);

        btnResetDefaults = findViewById(R.id.btn_reset_defaults);
    }

    private void setupSpinners() {
        BoardTheme[] boardThemes = BoardTheme.values();
        String[] boardNames = new String[boardThemes.length];
        for (int i = 0; i < boardThemes.length; i++) boardNames[i] = boardThemes[i].getDisplayName();
        ArrayAdapter<String> boardAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, boardNames);
        boardAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerBoardTheme.setAdapter(boardAdapter);

        TokenTheme[] tokenThemes = TokenTheme.values();
        String[] tokenNames = new String[tokenThemes.length];
        for (int i = 0; i < tokenThemes.length; i++) tokenNames[i] = tokenThemes[i].getDisplayName();
        ArrayAdapter<String> tokenAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, tokenNames);
        tokenAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerTokenTheme.setAdapter(tokenAdapter);

        DiceTheme[] diceThemes = DiceTheme.values();
        String[] diceNames = new String[diceThemes.length];
        for (int i = 0; i < diceThemes.length; i++) diceNames[i] = diceThemes[i].getDisplayName();
        ArrayAdapter<String> diceAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, diceNames);
        diceAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerDiceTheme.setAdapter(diceAdapter);
    }

    private void loadSettings() {
        BoardTheme currentBoard = BoardTheme.fromId(preferences.getBoardTheme());
        spinnerBoardTheme.setSelection(currentBoard.ordinal());

        TokenTheme currentToken = TokenTheme.fromId(preferences.getTokenTheme());
        spinnerTokenTheme.setSelection(currentToken.ordinal());

        DiceTheme currentDice = DiceTheme.fromId(preferences.getDiceTheme());
        spinnerDiceTheme.setSelection(currentDice.ordinal());

        switchAnimationsEnabled.setChecked(preferences.isAnimationsEnabled());

        String speed = preferences.getMovementSpeed();
        if ("SLOW".equalsIgnoreCase(speed)) cgMovementSpeed.check(R.id.chip_speed_slow);
        else if ("FAST".equalsIgnoreCase(speed)) cgMovementSpeed.check(R.id.chip_speed_fast);
        else cgMovementSpeed.check(R.id.chip_speed_normal);

        switchDiceAnimation.setChecked(preferences.isDiceAnimationEnabled());
        switchParticleEffects.setChecked(preferences.isParticleEffectsEnabled());

        switchSound.setChecked(preferences.isSoundEnabled());
        sbSfxVolume.setProgress(preferences.getSfxVolume());

        switchBgm.setChecked(preferences.isBgmEnabled());
        sbBgmVolume.setProgress(preferences.getBgmVolume());

        switchVibration.setChecked(preferences.isVibrationEnabled());

        switchRuleEntrySix.setChecked(preferences.isRuleEntrySix());
        switchRuleMaxSixes.setChecked(preferences.isRuleMaxSixes());
        switchRuleExtraCapture.setChecked(preferences.isRuleExtraTurnCapture());
        switchRuleExtraHome.setChecked(preferences.isRuleExtraTurnHome());
    }

    private void setupListeners() {
        spinnerBoardTheme.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                BoardTheme theme = BoardTheme.values()[position];
                if (theme.isLocked() && !preferences.isThemeUnlocked(theme.getId())) {
                    showThemeUnlockDialog(theme.getId(), theme.getDisplayName(), () -> {
                        GameThemeManager.getInstance(SettingsActivity.this).setBoardTheme(theme);
                    }, () -> {
                        BoardTheme current = BoardTheme.fromId(preferences.getBoardTheme());
                        spinnerBoardTheme.setSelection(current.ordinal());
                    });
                } else {
                    GameThemeManager.getInstance(SettingsActivity.this).setBoardTheme(theme);
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerTokenTheme.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                TokenTheme theme = TokenTheme.values()[position];
                if (theme.isLocked() && !preferences.isThemeUnlocked(theme.getId())) {
                    showThemeUnlockDialog(theme.getId(), theme.getDisplayName(), () -> {
                        GameThemeManager.getInstance(SettingsActivity.this).setTokenTheme(theme);
                    }, () -> {
                        TokenTheme current = TokenTheme.fromId(preferences.getTokenTheme());
                        spinnerTokenTheme.setSelection(current.ordinal());
                    });
                } else {
                    GameThemeManager.getInstance(SettingsActivity.this).setTokenTheme(theme);
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerDiceTheme.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                DiceTheme theme = DiceTheme.values()[position];
                GameThemeManager.getInstance(SettingsActivity.this).setDiceTheme(theme);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        switchAnimationsEnabled.setOnCheckedChangeListener((v, isChecked) -> preferences.setAnimationsEnabled(isChecked));

        cgMovementSpeed.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chip_speed_slow) preferences.setMovementSpeed("SLOW");
            else if (checkedId == R.id.chip_speed_fast) preferences.setMovementSpeed("FAST");
            else preferences.setMovementSpeed("NORMAL");
        });

        switchDiceAnimation.setOnCheckedChangeListener((v, isChecked) -> preferences.setDiceAnimationEnabled(isChecked));
        switchParticleEffects.setOnCheckedChangeListener((v, isChecked) -> preferences.setParticleEffectsEnabled(isChecked));

        switchSound.setOnCheckedChangeListener((v, isChecked) -> {
            preferences.setSoundEnabled(isChecked);
            if (isChecked) soundManager.playSound(SoundManager.Sound.BUTTON_CLICK);
        });

        sbSfxVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                preferences.setSfxVolume(progress);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        switchBgm.setOnCheckedChangeListener((v, isChecked) -> {
            preferences.setBgmEnabled(isChecked);
            bgmManager.updateVolume();
        });

        sbBgmVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                preferences.setBgmVolume(progress);
                bgmManager.updateVolume();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        switchVibration.setOnCheckedChangeListener((v, isChecked) -> preferences.setVibrationEnabled(isChecked));

        switchRuleEntrySix.setOnCheckedChangeListener((v, isChecked) -> preferences.setRuleEntrySix(isChecked));
        switchRuleMaxSixes.setOnCheckedChangeListener((v, isChecked) -> preferences.setRuleMaxSixes(isChecked));
        switchRuleExtraCapture.setOnCheckedChangeListener((v, isChecked) -> preferences.setRuleExtraTurnCapture(isChecked));
        switchRuleExtraHome.setOnCheckedChangeListener((v, isChecked) -> preferences.setRuleExtraTurnHome(isChecked));

        btnResetDefaults.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                .setTitle(R.string.title_reset_confirm)
                .setMessage(R.string.msg_reset_confirm)
                .setPositiveButton(R.string.btn_confirm, (dialog, which) -> {
                    preferences.resetToDefaults();
                    GameThemeManager.getInstance(this).reloadThemes();
                    loadSettings();
                    bgmManager.updateVolume();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
        });
    }

    private void showThemeUnlockDialog(String themeId, String themeName, Runnable onUnlocked, Runnable onCancelled) {
        new AlertDialog.Builder(this)
            .setTitle("Unlock Premium Theme? 🎬")
            .setMessage("Watch a short video ad to permanently unlock " + themeName + "!")
            .setPositiveButton("Watch Ad 🎬", (dialog, which) -> {
                if (!NetworkUtils.isOnline(SettingsActivity.this)) {
                    Toast.makeText(SettingsActivity.this, R.string.msg_offline_undo, Toast.LENGTH_LONG).show();
                    if (onCancelled != null) onCancelled.run();
                    return;
                }

                AdManager.getInstance().showRewardedAd(SettingsActivity.this, (event, message) -> {
                    if (event == AdManager.AdEvent.REWARD_EARNED) {
                        runOnUiThread(() -> {
                            preferences.unlockTheme(themeId);
                            if (onUnlocked != null) onUnlocked.run();
                            Toast.makeText(SettingsActivity.this, "Theme Unlocked! 🎉", Toast.LENGTH_SHORT).show();
                        });
                    } else if (event == AdManager.AdEvent.AD_FAILED_TO_LOAD || event == AdManager.AdEvent.AD_FAILED_TO_SHOW) {
                        runOnUiThread(() -> {
                            Toast.makeText(SettingsActivity.this, "Ad unavailable. Try again later.", Toast.LENGTH_SHORT).show();
                            if (onCancelled != null) onCancelled.run();
                        });
                    }
                });
            })
            .setNegativeButton(R.string.btn_cancel, (dialog, which) -> {
                if (onCancelled != null) onCancelled.run();
            })
            .setOnCancelListener(dialog -> {
                if (onCancelled != null) onCancelled.run();
            })
            .show();
    }
}
