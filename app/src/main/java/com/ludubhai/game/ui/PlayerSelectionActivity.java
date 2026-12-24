package com.ludubhai.game.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.ludubhai.game.R;
import com.ludubhai.game.model.AIDifficulty;
import com.ludubhai.game.model.GameMode;
import com.ludubhai.game.util.GamePreferences;
import com.ludubhai.game.util.LanguageHelper;
import com.ludubhai.game.util.SoundManager;

public class PlayerSelectionActivity extends AppCompatActivity {

    private GameMode gameMode;
    private int selectedPlayerCount = 2;
    private AIDifficulty selectedDifficulty = AIDifficulty.MEDIUM;

    private ChipGroup cgPlayerCount;
    private ChipGroup cgDifficulty;
    private View tvHeaderDifficulty;

    private TextInputLayout tilPlayer3, tilPlayer4;
    private TextInputEditText etPlayer1, etPlayer2, etPlayer3, etPlayer4;

    private GamePreferences preferences;
    private SoundManager soundManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageHelper.applyLanguage(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player_selection);
        com.ludubhai.game.util.SafeAreaUtils.applySafeArea(this);

        preferences = new GamePreferences(this);
        soundManager = SoundManager.getInstance(this);

        String modeStr = getIntent().getStringExtra("game_mode");
        gameMode = (modeStr != null && modeStr.equals(GameMode.VS_COMPUTER.name()))
                ? GameMode.VS_COMPUTER
                : GameMode.LOCAL_MULTIPLAYER;

        initViews();
        setupListeners();
        updatePlayerFieldsVisibility();
    }

    private void initViews() {
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        cgPlayerCount = findViewById(R.id.cg_player_count);
        cgDifficulty = findViewById(R.id.cg_difficulty);
        tvHeaderDifficulty = findViewById(R.id.tv_header_difficulty);

        tilPlayer3 = findViewById(R.id.til_player_3);
        tilPlayer4 = findViewById(R.id.til_player_4);

        etPlayer1 = findViewById(R.id.et_player_1);
        etPlayer2 = findViewById(R.id.et_player_2);
        etPlayer3 = findViewById(R.id.et_player_3);
        etPlayer4 = findViewById(R.id.et_player_4);

        etPlayer1.setText(preferences.getPlayerName(0, getString(R.string.player_1)));
        etPlayer2.setText(preferences.getPlayerName(1, getString(R.string.player_2)));
        etPlayer3.setText(preferences.getPlayerName(2, getString(R.string.player_3)));
        etPlayer4.setText(preferences.getPlayerName(3, getString(R.string.player_4)));

        if (gameMode == GameMode.VS_COMPUTER) {
            tvHeaderDifficulty.setVisibility(View.VISIBLE);
            cgDifficulty.setVisibility(View.VISIBLE);
        } else {
            tvHeaderDifficulty.setVisibility(View.GONE);
            cgDifficulty.setVisibility(View.GONE);
        }
    }

    private void setupListeners() {
        cgPlayerCount.setOnCheckedChangeListener((group, checkedId) -> {
            soundManager.playSound(SoundManager.Sound.BUTTON_CLICK);
            if (checkedId == R.id.chip_2_players) selectedPlayerCount = 2;
            else if (checkedId == R.id.chip_3_players) selectedPlayerCount = 3;
            else if (checkedId == R.id.chip_4_players) selectedPlayerCount = 4;
            updatePlayerFieldsVisibility();
        });

        cgDifficulty.setOnCheckedChangeListener((group, checkedId) -> {
            soundManager.playSound(SoundManager.Sound.BUTTON_CLICK);
            if (checkedId == R.id.chip_easy) selectedDifficulty = AIDifficulty.EASY;
            else if (checkedId == R.id.chip_medium) selectedDifficulty = AIDifficulty.MEDIUM;
            else if (checkedId == R.id.chip_hard) selectedDifficulty = AIDifficulty.HARD;
        });

        MaterialButton btnStart = findViewById(R.id.btn_start);
        btnStart.setOnClickListener(v -> {
            soundManager.playSound(SoundManager.Sound.BUTTON_CLICK);
            savePlayerNames();

            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra("game_mode", gameMode.name());
            intent.putExtra("player_count", selectedPlayerCount);
            intent.putExtra("ai_difficulty", selectedDifficulty.name());
            startActivity(intent);
            finish();
        });
    }

    private void updatePlayerFieldsVisibility() {
        if (selectedPlayerCount == 2) {
            // 2 Players: Red & Yellow
            ((TextInputLayout) findViewById(R.id.et_player_2).getParent().getParent()).setHint(getString(R.string.player_3));
            tilPlayer3.setVisibility(View.GONE);
            tilPlayer4.setVisibility(View.GONE);
        } else {
            ((TextInputLayout) findViewById(R.id.et_player_2).getParent().getParent()).setHint(getString(R.string.player_2));
            tilPlayer3.setVisibility(selectedPlayerCount >= 3 ? View.VISIBLE : View.GONE);
            tilPlayer4.setVisibility(selectedPlayerCount >= 4 ? View.VISIBLE : View.GONE);
        }
    }

    private void savePlayerNames() {
        preferences.setPlayerName(0, etPlayer1.getText().toString().trim());
        preferences.setPlayerName(1, etPlayer2.getText().toString().trim());
        preferences.setPlayerName(2, etPlayer3.getText().toString().trim());
        preferences.setPlayerName(3, etPlayer4.getText().toString().trim());
    }
}
