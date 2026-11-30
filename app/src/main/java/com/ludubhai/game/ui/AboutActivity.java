package com.ludubhai.game.ui;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.ludubhai.game.R;
import com.ludubhai.game.util.LanguageHelper;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageHelper.applyLanguage(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        findViewById(R.id.btn_about_back).setOnClickListener(v -> finish());
    }
}
