package com.ludubhai.game.ui;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.ludubhai.game.R;
import com.ludubhai.game.util.LanguageHelper;

public class RulesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageHelper.applyLanguage(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rules);
        com.ludubhai.game.util.SafeAreaUtils.applySafeArea(this);

        findViewById(R.id.btn_rules_back).setOnClickListener(v -> finish());
    }
}
