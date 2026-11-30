package com.ludubhai.game.ui;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.ludubhai.game.R;
import com.ludubhai.game.util.GamePreferences;
import com.ludubhai.game.util.LanguageHelper;
import com.ludubhai.game.util.SoundManager;

public class SettingsActivity extends AppCompatActivity {

    private GamePreferences preferences;
    private SoundManager soundManager;

    private SwitchMaterial switchSound;
    private SwitchMaterial switchVibration;
    private SwitchMaterial switchRuleEntrySix;
    private SwitchMaterial switchRuleMaxSixes;
    private SwitchMaterial switchRuleExtraCapture;
    private SwitchMaterial switchRuleExtraHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageHelper.applyLanguage(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        preferences = new GamePreferences(this);
        soundManager = SoundManager.getInstance(this);

        initViews();
        loadSettings();
        setupListeners();
    }

    private void initViews() {
        findViewById(R.id.btn_settings_back).setOnClickListener(v -> finish());

        switchSound = findViewById(R.id.switch_sound);
        switchVibration = findViewById(R.id.switch_vibration);

        switchRuleEntrySix = findViewById(R.id.switch_rule_entry_six);
        switchRuleMaxSixes = findViewById(R.id.switch_rule_max_sixes);
        switchRuleExtraCapture = findViewById(R.id.switch_rule_extra_capture);
        switchRuleExtraHome = findViewById(R.id.switch_rule_extra_home);
    }

    private void loadSettings() {
        switchSound.setChecked(preferences.isSoundEnabled());
        switchVibration.setChecked(preferences.isVibrationEnabled());

        switchRuleEntrySix.setChecked(preferences.isRuleEntrySix());
        switchRuleMaxSixes.setChecked(preferences.isRuleMaxSixes());
        switchRuleExtraCapture.setChecked(preferences.isRuleExtraTurnCapture());
        switchRuleExtraHome.setChecked(preferences.isRuleExtraTurnHome());
    }

    private void setupListeners() {
        switchSound.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferences.setSoundEnabled(isChecked);
            if (isChecked) soundManager.playSound(SoundManager.Sound.BUTTON_CLICK);
        });

        switchVibration.setOnCheckedChangeListener((buttonView, isChecked) -> preferences.setVibrationEnabled(isChecked));

        switchRuleEntrySix.setOnCheckedChangeListener((buttonView, isChecked) -> preferences.setRuleEntrySix(isChecked));
        switchRuleMaxSixes.setOnCheckedChangeListener((buttonView, isChecked) -> preferences.setRuleMaxSixes(isChecked));
        switchRuleExtraCapture.setOnCheckedChangeListener((buttonView, isChecked) -> preferences.setRuleExtraTurnCapture(isChecked));
        switchRuleExtraHome.setOnCheckedChangeListener((buttonView, isChecked) -> preferences.setRuleExtraTurnHome(isChecked));
    }
}
