package com.ludubhai.game.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.ludubhai.game.R;
import com.ludubhai.game.ads.AdManager;
import com.ludubhai.game.model.GameMode;
import com.ludubhai.game.util.GamePreferences;
import com.ludubhai.game.util.LanguageHelper;
import com.ludubhai.game.util.SoundManager;

public class HomeActivity extends AppCompatActivity {

    private GamePreferences preferences;
    private SoundManager soundManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageHelper.applyLanguage(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        com.ludubhai.game.util.SafeAreaUtils.applySafeArea(this);

        preferences = new GamePreferences(this);
        soundManager = SoundManager.getInstance(this);

        TextView tvHomeVersion = findViewById(R.id.tv_home_version);
        if (tvHomeVersion != null) {
            tvHomeVersion.setText(SplashActivity.getAppVersion(this));
        }

        setupButtons();
        setupAdContainer();
        setupFooterCredits();
    }

    private void setupButtons() {
        MaterialButton btnLang = findViewById(R.id.btn_lang_switch);
        MaterialButton btnPassPlay = findViewById(R.id.btn_pass_play);
        MaterialButton btnVsComputer = findViewById(R.id.btn_vs_computer);
        MaterialButton btnSettings = findViewById(R.id.btn_settings);
        MaterialButton btnRules = findViewById(R.id.btn_rules);
        MaterialButton btnAbout = findViewById(R.id.btn_about);

        btnLang.setText(preferences.getLanguage().equals("bn") ? "English" : "বাংলা");
        btnLang.setOnClickListener(v -> {
            soundManager.playSound(SoundManager.Sound.BUTTON_CLICK);
            String newLang = preferences.getLanguage().equals("bn") ? "en" : "bn";
            preferences.setLanguage(newLang);
            LanguageHelper.setLocale(this, newLang);
            recreate();
        });

        btnPassPlay.setOnClickListener(v -> {
            soundManager.playSound(SoundManager.Sound.BUTTON_CLICK);
            Intent intent = new Intent(this, PlayerSelectionActivity.class);
            intent.putExtra("game_mode", GameMode.LOCAL_MULTIPLAYER.name());
            startActivity(intent);
        });

        btnVsComputer.setOnClickListener(v -> {
            soundManager.playSound(SoundManager.Sound.BUTTON_CLICK);
            Intent intent = new Intent(this, PlayerSelectionActivity.class);
            intent.putExtra("game_mode", GameMode.VS_COMPUTER.name());
            startActivity(intent);
        });

        btnSettings.setOnClickListener(v -> {
            soundManager.playSound(SoundManager.Sound.BUTTON_CLICK);
            startActivity(new Intent(this, SettingsActivity.class));
        });

        btnRules.setOnClickListener(v -> {
            soundManager.playSound(SoundManager.Sound.BUTTON_CLICK);
            startActivity(new Intent(this, RulesActivity.class));
        });

        btnAbout.setOnClickListener(v -> {
            soundManager.playSound(SoundManager.Sound.BUTTON_CLICK);
            startActivity(new Intent(this, AboutActivity.class));
        });
    }

    private void setupAdContainer() {
        ViewGroup adContainer = findViewById(R.id.ad_container);
        AdManager.getInstance().loadBannerAd(this, adContainer);
    }

    private void setupFooterCredits() {
        TextView tvFooter = findViewById(R.id.tv_footer_credits);
        if (tvFooter != null) {
            tvFooter.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.developer_url)));
                    startActivity(intent);
                } catch (Exception ignored) {}
            });
        }
    }
}
