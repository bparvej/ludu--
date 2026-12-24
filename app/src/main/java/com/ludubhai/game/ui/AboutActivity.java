package com.ludubhai.game.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.ludubhai.game.R;
import com.ludubhai.game.util.LanguageHelper;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageHelper.applyLanguage(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        com.ludubhai.game.util.SafeAreaUtils.applySafeArea(this);

        findViewById(R.id.btn_about_back).setOnClickListener(v -> finish());

        TextView tvAboutVersion = findViewById(R.id.tv_about_version);
        if (tvAboutVersion != null) {
            tvAboutVersion.setText(getString(R.string.about_version) + " (" + SplashActivity.getAppVersion(this) + ")");
        }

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
